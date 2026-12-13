package net.mohammed.firstmod.entity.custom;

import net.minecraft.block.Blocks;
import net.minecraft.entity.AnimationState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;

// Rafeek the Magus King.
// Phase 1: heavy stone armor, fights with his fists.
// Phase 2: the armor shatters and he draws his staff. He takes full damage from now on.
public class RafeekEntity extends HostileEntity {
    private static final TrackedData<Boolean> HAS_STAFF =
            DataTracker.registerData(RafeekEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    private static final TrackedData<Boolean> ARMORED =
            DataTracker.registerData(RafeekEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    private static final float STAFF_HEALTH = 0.66F;   // Draws the staff at 66% health
    private static final int DRAW_STAFF_TICKS = 40;    // Same length as the DRAW_STAFF animation
    private static final int ATTACK_HIT_DELAY = 10;    // The swing connects halfway through the animation

    // Messages to the client, so it knows which animation to play
    private static final byte STATUS_ATTACK = 100;
    private static final byte STATUS_DRAW_STAFF = 101;

    public final AnimationState attackAnimation = new AnimationState();
    public final AnimationState drawStaffAnimation = new AnimationState();

    private int attackTicks;
    private int drawStaffTicks;

    public RafeekEntity(EntityType<? extends RafeekEntity> entityType, World world) {
        super(entityType, world);
        this.setPersistent(); // A boss should never despawn
    }

    public static DefaultAttributeContainer.Builder createRafeekAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 400.0)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 14.0)
                .add(EntityAttributes.GENERIC_ATTACK_KNOCKBACK, 1.5)
                // Phase 1 armor, removed in removeArmor()
                .add(EntityAttributes.GENERIC_ARMOR, 16.0)
                .add(EntityAttributes.GENERIC_ARMOR_TOUGHNESS, 8.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.27)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 40.0)
                .add(EntityAttributes.GENERIC_STEP_HEIGHT, 1.0)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new HeavyAttackGoal(this));
        this.goalSelector.add(2, new WanderAroundFarGoal(this, 0.7));
        this.goalSelector.add(3, new LookAtEntityGoal(this, PlayerEntity.class, 16.0F));
        this.goalSelector.add(4, new LookAroundGoal(this));

        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    // --- STAFF ---

    public boolean hasStaff() {
        return this.dataTracker.get(HAS_STAFF);
    }

    private void drawStaff(ServerWorld world) {
        this.dataTracker.set(HAS_STAFF, true);
        this.drawStaffTicks = DRAW_STAFF_TICKS;
        this.attackTicks = 0;
        this.getNavigation().stop();
        world.sendEntityStatus(this, STATUS_DRAW_STAFF);
        this.playSound(SoundEvents.ENTITY_EVOKER_PREPARE_SUMMON, 3.0F, 0.6F);
    }

    // --- ARMOR ---

    public boolean isArmored() {
        return this.dataTracker.get(ARMORED);
    }

    private void removeArmor() {
        this.dataTracker.set(ARMORED, false);
        this.getAttributeInstance(EntityAttributes.GENERIC_ARMOR).setBaseValue(0.0);
        this.getAttributeInstance(EntityAttributes.GENERIC_ARMOR_TOUGHNESS).setBaseValue(0.0);
    }

    private void shatterArmor(ServerWorld world) {
        removeArmor();
        world.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, Blocks.BLACKSTONE.getDefaultState()),
                this.getX(), this.getBodyY(0.6), this.getZ(), 250, 1.0, 1.2, 1.0, 0.3);
        world.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, Blocks.AMETHYST_BLOCK.getDefaultState()),
                this.getX(), this.getBodyY(0.9), this.getZ(), 80, 1.2, 0.4, 1.0, 0.3);
        this.playSound(SoundEvents.ITEM_SHIELD_BREAK, 3.0F, 0.5F);
        this.playSound(SoundEvents.BLOCK_AMETHYST_CLUSTER_BREAK, 3.0F, 0.6F);
        this.playSound(SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, 3.0F, 1.2F);
    }

    // He stands still while drawing the staff
    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || this.drawStaffTicks > 0;
    }

    // --- FIGHTING ---

    private void startAttack() {
        this.attackTicks = ATTACK_HIT_DELAY;
        this.getWorld().sendEntityStatus(this, STATUS_ATTACK);
    }

    @Override
    public void tickMovement() {
        super.tickMovement();
        if (!(this.getWorld() instanceof ServerWorld world) || !this.isAlive()) {
            return;
        }

        if (!this.hasStaff() && this.getHealth() <= this.getMaxHealth() * STAFF_HEALTH) {
            drawStaff(world);
        }

        if (this.drawStaffTicks > 0) {
            this.drawStaffTicks--;
            world.spawnParticles(ParticleTypes.REVERSE_PORTAL, this.getX(), this.getBodyY(0.5), this.getZ(), 12, 0.8, 1.5, 0.8, 0.1);
            // The armor bursts off at the moment he raises the staff
            if (this.drawStaffTicks == DRAW_STAFF_TICKS / 2) {
                shatterArmor(world);
            }
        }

        // The damage lands when the swing connects, so players have time to dodge
        if (this.attackTicks > 0 && --this.attackTicks == 0) {
            LivingEntity target = this.getTarget();
            if (target != null && target.isAlive() && this.isInAttackRange(target)) {
                this.tryAttack(target);
            }
            this.playSound(SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, 2.0F, 0.5F);
        }
    }

    @Override
    public void handleStatus(byte status) {
        switch (status) {
            case STATUS_ATTACK -> this.attackAnimation.start(this.age);
            case STATUS_DRAW_STAFF -> {
                this.attackAnimation.stop();
                this.drawStaffAnimation.start(this.age);
            }
            default -> super.handleStatus(status);
        }
    }

    // --- SOUNDS ---

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENTITY_WITHER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_WITHER_DEATH;
    }

    // --- SAVING ---

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(HAS_STAFF, false);
        builder.add(ARMORED, true);
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putBoolean("HasStaff", this.hasStaff());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        this.dataTracker.set(HAS_STAFF, nbt.getBoolean("HasStaff"));
        if (this.hasStaff()) {
            removeArmor();
        }
    }

    // Like a normal melee attack, but it starts a slow swing instead of hitting instantly
    private static class HeavyAttackGoal extends MeleeAttackGoal {
        private final RafeekEntity rafeek;

        public HeavyAttackGoal(RafeekEntity rafeek) {
            super(rafeek, 1.0, true);
            this.rafeek = rafeek;
        }

        @Override
        protected void attack(LivingEntity target) {
            if (this.canAttack(target)) {
                this.resetCooldown();
                this.rafeek.startAttack();
            }
        }
    }
}
