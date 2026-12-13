package net.mohammed.firstmod.entity.custom;

import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.mohammed.firstmod.entity.ModEntities;

// The rock Rafeek throws in phase 1. It hurts everyone close to where it lands, but never breaks blocks
public class BoulderEntity extends ThrownItemEntity {
    private static final double SPLASH_RANGE = 2.5;

    public BoulderEntity(EntityType<? extends BoulderEntity> type, World world) {
        super(type, world);
    }

    public BoulderEntity(World world, LivingEntity owner, Vec3d pos) {
        this(ModEntities.BOULDER, world);
        this.setOwner(owner);
        this.setPosition(pos);
    }

    public void throwAt(Vec3d target, float speed) {
        Vec3d path = target.subtract(this.getPos());
        double flightTime = path.length() / speed;
        double drop = 0.5 * this.getGravity() * flightTime * flightTime; // Aim higher for far targets
        this.setVelocity(path.x, path.y + drop, path.z, speed, 0.5F);
    }

    @Override
    protected Item getDefaultItem() {
        return Items.BLACKSTONE;
    }

    @Override
    protected boolean canHit(Entity entity) {
        return super.canHit(entity) && entity != this.getOwner();
    }

    @Override
    protected void onCollision(HitResult hit) {
        super.onCollision(hit);
        if (!(this.getWorld() instanceof ServerWorld world)) {
            return;
        }

        world.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, Blocks.BLACKSTONE.getDefaultState()),
                this.getX(), this.getY(), this.getZ(), 120, 0.8, 0.8, 0.8, 0.2);
        world.playSound(null, this.getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.HOSTILE, 1.5F, 1.2F);

        if (this.getOwner() instanceof RafeekEntity rafeek) {
            for (ServerPlayerEntity player : rafeek.getFighters()) {
                if (player.getBoundingBox().getCenter().distanceTo(this.getPos()) <= SPLASH_RANGE
                        && player.damage(this.getDamageSources().mobProjectile(this, rafeek), RafeekEntity.BOULDER_DAMAGE)) {
                    Vec3d away = player.getPos().subtract(this.getPos()).normalize();
                    RafeekEffects.push(player, new Vec3d(away.x * 0.8, 0.4, away.z * 0.8));
                }
            }
        }
        this.discard();
    }

    @Override
    public boolean shouldSave() {
        return false;
    }
}
