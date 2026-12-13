package net.mohammed.firstmod.entity.custom;

import net.minecraft.block.BlockState;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.mohammed.firstmod.effect.ModEffects;
import org.joml.Vector3f;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

// Attacks that keep going in the world by themselves after Rafeek started them
public class RafeekEffects {
    public static final DustParticleEffect PURPLE = new DustParticleEffect(new Vector3f(0.80F, 0.15F, 0.95F), 1.6F);
    public static final DustParticleEffect DARK_PURPLE = new DustParticleEffect(new Vector3f(0.35F, 0.05F, 0.50F), 2.2F);
    public static final DustParticleEffect RED = new DustParticleEffect(new Vector3f(0.85F, 0.08F, 0.20F), 1.6F);
    public static final DustParticleEffect ICE = new DustParticleEffect(new Vector3f(0.35F, 0.85F, 1.00F), 1.8F);

    public interface WorldEffect {
        // Returns true when the effect is finished
        boolean tick(RafeekEntity rafeek, ServerWorld world);
    }

    // A ring on the ground that grows outwards. Players who are in the air when it passes are safe
    public static class Ring implements WorldEffect {
        private static final float SPEED = 0.6F;

        private final Vec3d center;
        private final float maxRadius;
        private final boolean freezing;
        private final Set<UUID> alreadyPassed = new HashSet<>();
        private float radius = 1.0F;
        private int delay;

        public Ring(Vec3d center, float maxRadius, boolean freezing, int delay) {
            this.center = center;
            this.maxRadius = maxRadius;
            this.freezing = freezing;
            this.delay = delay;
        }

        @Override
        public boolean tick(RafeekEntity rafeek, ServerWorld world) {
            if (this.delay > 0) {
                this.delay--;
                return false;
            }

            this.radius += SPEED;
            int points = (int) (this.radius * 5);
            for (int i = 0; i < points; i++) {
                double angle = Math.PI * 2 * i / points;
                double x = this.center.x + Math.cos(angle) * this.radius;
                double z = this.center.z + Math.sin(angle) * this.radius;
                double y = findGround(world, x, this.center.y, z);
                show(world, this.freezing ? ICE : PURPLE, x, y + 0.2, z);
                if (i % 2 == 0) {
                    show(world, this.freezing ? ParticleTypes.SNOWFLAKE : DARK_PURPLE, x, y + 0.6, z);
                }
            }

            for (ServerPlayerEntity player : rafeek.getFighters()) {
                double distance = Math.hypot(player.getX() - this.center.x, player.getZ() - this.center.z);
                if (distance > this.radius || distance > this.maxRadius || !this.alreadyPassed.add(player.getUuid())) {
                    continue; // Not reached yet, too far away, or already handled
                }
                boolean jumpedOver = !player.isOnGround();
                if (distance < this.radius - SPEED * 3 || jumpedOver || Math.abs(player.getY() - this.center.y) > 4) {
                    continue;
                }
                hit(rafeek, player);
            }
            return this.radius >= this.maxRadius;
        }

        private void hit(RafeekEntity rafeek, ServerPlayerEntity player) {
            if (this.freezing) {
                player.addStatusEffect(new StatusEffectInstance(freezeEffect(), RafeekEntity.FREEZE_TICKS), rafeek);
                player.getWorld().playSound(null, player.getBlockPos(), SoundEvents.BLOCK_AMETHYST_BLOCK_RESONATE, SoundCategory.HOSTILE, 2.0F, 0.6F);
            } else if (player.damage(rafeek.getDamageSources().mobAttack(rafeek), RafeekEntity.QUAKE_DAMAGE)) {
                push(player, new Vec3d(0, 0.9, 0));
            }
        }
    }

    // A circle that warns players first, then gets hit by purple lightning
    public static class StormStrike implements WorldEffect {
        private static final float RADIUS = 2.2F;

        private final Vec3d pos;
        private int ticksLeft;

        public StormStrike(Vec3d pos, int warningTicks) {
            this.pos = pos;
            this.ticksLeft = warningTicks;
        }

        @Override
        public boolean tick(RafeekEntity rafeek, ServerWorld world) {
            if (this.ticksLeft-- > 0) {
                if (this.ticksLeft % 3 == 0) {
                    for (int i = 0; i < 18; i++) {
                        double angle = Math.PI * 2 * i / 18;
                        show(world, i % 3 == 0 ? RED : PURPLE, this.pos.x + Math.cos(angle) * RADIUS, this.pos.y + 0.15, this.pos.z + Math.sin(angle) * RADIUS);
                    }
                    show(world, DARK_PURPLE, this.pos.x, this.pos.y + 0.15, this.pos.z);
                }
                return false;
            }

            // A crooked purple lightning bolt, drawn from the ground up
            double x = this.pos.x;
            double z = this.pos.z;
            for (int i = 0; i < 36; i++) {
                show(world, i % 4 == 0 ? ParticleTypes.END_ROD : PURPLE, x, this.pos.y + i * 0.4, z);
                show(world, DARK_PURPLE, x, this.pos.y + i * 0.4 + 0.2, z);
                x += (world.random.nextDouble() - 0.5) * 0.5;
                z += (world.random.nextDouble() - 0.5) * 0.5;
            }
            show(world, ParticleTypes.EXPLOSION, this.pos.x, this.pos.y + 0.5, this.pos.z);
            world.playSound(null, this.pos.x, this.pos.y, this.pos.z, SoundEvents.ENTITY_LIGHTNING_BOLT_IMPACT, SoundCategory.HOSTILE, 2.0F, 0.8F + world.random.nextFloat() * 0.4F);

            for (ServerPlayerEntity player : rafeek.getFighters()) {
                boolean inCircle = Math.hypot(player.getX() - this.pos.x, player.getZ() - this.pos.z) <= RADIUS + 0.3;
                // Fair fight: a frozen player can't run away, so lightning skips them
                if (inCircle && Math.abs(player.getY() - this.pos.y) < 5 && !isFrozen(player)) {
                    player.damage(rafeek.getDamageSources().indirectMagic(rafeek, rafeek), RafeekEntity.STORM_DAMAGE);
                }
            }
            return true;
        }
    }

    public static RegistryEntry<StatusEffect> freezeEffect() {
        return Registries.STATUS_EFFECT.getEntry(ModEffects.SAPPHIRE_CRYSTAL);
    }

    public static boolean isFrozen(ServerPlayerEntity player) {
        return player.hasStatusEffect(freezeEffect());
    }

    public static void push(ServerPlayerEntity player, Vec3d velocity) {
        player.addVelocity(velocity);
        player.velocityModified = true; // Tells the player's game about the push
    }

    // Shows one particle, also for players further away
    public static void show(ServerWorld world, ParticleEffect particle, double x, double y, double z) {
        for (ServerPlayerEntity player : world.getPlayers()) {
            world.spawnParticles(player, particle, true, x, y, z, 1, 0, 0, 0, 0);
        }
    }

    // The height of the floor near startY, so effects follow hills and stairs
    public static double findGround(ServerWorld world, double x, double startY, double z) {
        BlockPos.Mutable pos = new BlockPos.Mutable(x, startY + 4, z);
        for (int i = 0; i < 10; i++) {
            BlockState state = world.getBlockState(pos);
            double top = state.getCollisionShape(world, pos).getMax(Direction.Axis.Y);
            if (top > 0 && world.getBlockState(pos.up()).getCollisionShape(world, pos.up()).isEmpty()) {
                return pos.getY() + top;
            }
            pos.move(0, -1, 0);
        }
        return startY;
    }
}
