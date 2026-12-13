package net.mohammed.firstmod.entity.custom;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.ExplosiveProjectileEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.mohammed.firstmod.entity.ModEntities;
import org.jetbrains.annotations.Nullable;

// A purple magic bolt. Rafeek's bolts follow their target, and players can hit them back at him
public class MagusBoltEntity extends ExplosiveProjectileEntity {
    private static final int MAX_AGE = 120;

    private float damage = 10.0F;
    private float homing; // 0 = flies straight, higher = sharper turns
    @Nullable
    private LivingEntity target;

    public MagusBoltEntity(EntityType<? extends MagusBoltEntity> type, World world) {
        super(type, world);
        this.accelerationPower = 0.05;
    }

    public MagusBoltEntity(World world, LivingEntity owner, Vec3d pos, Vec3d direction, float damage) {
        this(ModEntities.MAGUS_BOLT, world);
        this.setOwner(owner);
        this.setPosition(pos);
        this.setVelocity(direction.normalize().multiply(0.5));
        this.damage = damage;
    }

    public void follow(LivingEntity target, float homing) {
        this.target = target;
        this.homing = homing;
    }

    @Override
    public void tick() {
        if (!this.getWorld().isClient) {
            if (this.age > MAX_AGE) {
                this.discard();
                return;
            }
            if (this.target != null && this.target.isAlive()) {
                Vec3d velocity = this.getVelocity();
                Vec3d wanted = this.target.getBoundingBox().getCenter().subtract(this.getPos()).normalize();
                this.setVelocity(velocity.normalize().lerp(wanted, this.homing).normalize().multiply(velocity.length()));
                this.velocityDirty = true;
            }
        }
        super.tick();
    }

    // Called when a player hits the bolt: it now flies back at Rafeek and hurts much more
    @Override
    protected void onDeflected(@Nullable Entity deflector, boolean fromAttack) {
        Entity shooter = this.getWorld().isClient ? null : this.target;
        super.onDeflected(deflector, fromAttack);
        if (fromAttack && shooter != null) {
            this.damage = RafeekEntity.RETURNED_BOLT_DAMAGE;
            this.age = 0;
            this.target = this.getWorld()
                    .getEntitiesByClass(RafeekEntity.class, this.getBoundingBox().expand(48), LivingEntity::isAlive)
                    .stream().findFirst().orElse(null);
            this.homing = 0.15F;
        }
    }

    @Override
    protected boolean canHit(Entity entity) {
        if (entity == this.getOwner() || entity instanceof MagusBoltEntity) {
            return false;
        }
        // His own bolts fly through his crystals
        return super.canHit(entity) && !(entity instanceof MagusCrystalEntity && this.getOwner() instanceof RafeekEntity);
    }

    @Override
    protected void onEntityHit(EntityHitResult hit) {
        super.onEntityHit(hit);
        if (!this.getWorld().isClient) {
            hit.getEntity().damage(this.getDamageSources().indirectMagic(this, this.getOwner()), this.damage);
        }
    }

    @Override
    protected void onCollision(HitResult hit) {
        super.onCollision(hit);
        if (this.getWorld() instanceof ServerWorld world) {
            world.spawnParticles(RafeekEffects.PURPLE, this.getX(), this.getY(), this.getZ(), 20, 0.3, 0.3, 0.3, 0);
            world.spawnParticles(ParticleTypes.REVERSE_PORTAL, this.getX(), this.getY(), this.getZ(), 20, 0.1, 0.1, 0.1, 0.15);
            world.playSound(null, this.getBlockPos(), SoundEvents.BLOCK_AMETHYST_CLUSTER_BREAK, SoundCategory.HOSTILE, 1.5F, 0.8F);
            this.discard();
        }
    }

    @Override
    protected boolean isBurning() {
        return false;
    }

    @Override
    protected ParticleEffect getParticleType() {
        return RafeekEffects.PURPLE;
    }

    @Override
    public boolean shouldSave() {
        return false;
    }
}
