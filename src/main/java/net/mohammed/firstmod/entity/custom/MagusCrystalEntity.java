package net.mohammed.firstmod.entity.custom;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.mohammed.firstmod.entity.ModEntities;
import net.mohammed.firstmod.item.custom.HammerItem;
import org.jetbrains.annotations.Nullable;

// Powers Rafeek's shield in phase 3. A hammer breaks it in one hit, everything else needs four
public class MagusCrystalEntity extends Entity {
    private static final int HITS_NEEDED = 4;
    private static final int HIT_COOLDOWN = 8;

    @Nullable
    private RafeekEntity rafeek;
    private int hitsLeft = HITS_NEEDED;
    private int hitCooldown;

    public MagusCrystalEntity(EntityType<? extends MagusCrystalEntity> type, World world) {
        super(type, world);
    }

    public MagusCrystalEntity(World world, RafeekEntity rafeek, Vec3d pos) {
        this(ModEntities.MAGUS_CRYSTAL, world);
        this.rafeek = rafeek;
        this.setPosition(pos);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.getWorld() instanceof ServerWorld world)) {
            return;
        }
        // Crystals only exist together with their king
        if (this.rafeek == null || !this.rafeek.isAlive() || this.rafeek.getState() != RafeekState.SHIELDED) {
            this.discard();
            return;
        }
        if (this.hitCooldown > 0) {
            this.hitCooldown--;
        }
        // A beam of energy that shows players what keeps the shield up
        if (this.age % 4 == 0) {
            Vec3d from = this.getBoundingBox().getCenter();
            Vec3d to = this.rafeek.getBoundingBox().getCenter();
            for (int i = 1; i <= 12; i++) {
                Vec3d point = from.lerp(to, i / 12.0);
                RafeekEffects.show(world, RafeekEffects.PURPLE, point.x, point.y, point.z);
            }
        }
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (this.isRemoved() || !(this.getWorld() instanceof ServerWorld world)) {
            return false;
        }
        if (source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            this.discard();
            return true;
        }
        if (!(source.getAttacker() instanceof PlayerEntity player) || this.hitCooldown > 0) {
            return false;
        }

        boolean hammer = source.isDirect() && player.getMainHandStack().getItem() instanceof HammerItem;
        this.hitsLeft -= hammer ? HITS_NEEDED : 1;
        this.hitCooldown = HIT_COOLDOWN;

        Vec3d center = this.getBoundingBox().getCenter();
        boolean broken = this.hitsLeft <= 0;
        world.spawnParticles(RafeekEffects.PURPLE, center.x, center.y, center.z, broken ? 80 : 15, 0.6, 0.8, 0.6, 0);
        if (broken) {
            world.spawnParticles(ParticleTypes.EXPLOSION, center.x, center.y, center.z, 2, 0.3, 0.3, 0.3, 0);
            this.playSound(SoundEvents.ENTITY_GENERIC_EXPLODE.value(), 2.0F, 1.5F);
        }
        this.playSound(broken ? SoundEvents.BLOCK_GLASS_BREAK : SoundEvents.BLOCK_AMETHYST_BLOCK_HIT, 2.0F, broken ? 0.6F : 1.0F);
        if (broken) {
            this.discard();
        }
        return true;
    }

    // Lets players aim at it
    @Override
    public boolean canHit() {
        return !this.isRemoved();
    }

    // Not saved: Rafeek makes new crystals when the world loads
    @Override
    public boolean shouldSave() {
        return false;
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
    }
}
