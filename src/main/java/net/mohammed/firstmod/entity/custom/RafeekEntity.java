package net.mohammed.firstmod.entity.custom;

import net.minecraft.block.Blocks;
import net.minecraft.entity.AnimationState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.mohammed.firstmod.item.ModItems;
import net.mohammed.firstmod.painting.ModPaintings;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

// Rafeek the Magus King. RafeekState lists the steps of the fight, RafeekPower lists his special attacks.
public class RafeekEntity extends HostileEntity {

    // --- DIFFICULTY (change these to make the fight easier or harder) ---
    public static final double MAX_HEALTH = 600.0;
    public static final double MELEE_DAMAGE = 20.0;
    public static final float QUAKE_DAMAGE = 14.0F;
    public static final float BOULDER_DAMAGE = 18.0F;
    public static final float BOLT_DAMAGE = 7.0F;             // Magic, goes through armor
    public static final float STORM_DAMAGE = 12.0F;           // Magic, goes through armor
    public static final float RETURNED_BOLT_DAMAGE = 25.0F;   // When a player hits a bolt back at him
    public static final int FREEZE_TICKS = 40;
    private static final float MAX_DAMAGE_PER_HIT = 40.0F;
    private static final float EXTRA_PLAYER_TOUGHNESS = 0.5F; // +50% for every extra player
    private static final float STAFF_HEALTH = 0.66F;          // Phase 2 starts here
    private static final float SHIELD_HEALTH = 0.33F;         // Phase 3 starts here
    private static final int STUN_TICKS = 100;
    private static final int CRYSTAL_COUNT = 4;

    private static final double FIGHT_RANGE = 48.0;
    private static final int RESET_TICKS = 200;       // Heals after 10 seconds without any players
    private static final int DRAW_STAFF_TICKS = 40;   // Same length as the DRAW_STAFF animation
    private static final int ATTACK_HIT_DELAY = 10;   // The swing connects halfway through the animation
    private static final double HOVER_HEIGHT = 4.0;
    private static final double ARENA_RADIUS = 30.0;

    // Messages to the client, so it knows which animation to play
    private static final byte STATUS_ATTACK = 100;
    private static final byte STATUS_DRAW_STAFF = 101;
    private static final byte STATUS_POWER = 110; // + the number of the power

    private static final TrackedData<Integer> STATE =
            DataTracker.registerData(RafeekEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Boolean> ARMORED =
            DataTracker.registerData(RafeekEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    public final AnimationState attackAnimation = new AnimationState();
    public final AnimationState drawStaffAnimation = new AnimationState();
    public final AnimationState powerAnimation = new AnimationState();
    private RafeekPower animatedPower = RafeekPower.QUAKE;
    // 0 = normal, 1 = fully in the pose. Only used by the client, so poses change smoothly
    private float floatPose, lastFloatPose;
    private float kneelPose, lastKneelPose;

    private final ServerBossBar bossBar = new ServerBossBar(this.getDisplayName(), BossBar.Color.PURPLE, BossBar.Style.PROGRESS);
    private final List<RafeekEffects.WorldEffect> worldEffects = new ArrayList<>();
    private final List<MagusCrystalEntity> crystals = new ArrayList<>();

    private int attackTicks;
    private int stateTicks;
    private int powerCooldown = 60;
    private int blinkCooldown;
    private int cantSeeTargetTicks;
    private int noPlayersTicks;
    private double groundY; // Floor height when he starts to float
    @Nullable
    private BlockPos home; // The middle of his arena. Empty when he came from a spawn egg
    @Nullable
    private RafeekPower currentPower;
    @Nullable
    private RafeekPower lastPower;

    public RafeekEntity(EntityType<? extends RafeekEntity> entityType, World world) {
        super(entityType, world);
        this.setPersistent(); // A boss should never despawn
        this.experiencePoints = 500;
    }

    public static DefaultAttributeContainer.Builder createRafeekAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, MAX_HEALTH)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, MELEE_DAMAGE)
                .add(EntityAttributes.GENERIC_ATTACK_KNOCKBACK, 1.5)
                .add(EntityAttributes.GENERIC_ARMOR, 16.0)
                .add(EntityAttributes.GENERIC_ARMOR_TOUGHNESS, 8.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.28)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, FIGHT_RANGE)
                .add(EntityAttributes.GENERIC_STEP_HEIGHT, 1.0)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new PowerGoal(this));
        this.goalSelector.add(2, new HeavyAttackGoal(this));
        this.goalSelector.add(3, new WanderAroundFarGoal(this, 0.7) {
            @Override
            public boolean canStart() {
                return RafeekEntity.this.canWalk() && super.canStart();
            }
        });
        this.goalSelector.add(4, new LookAtEntityGoal(this, PlayerEntity.class, 16.0F));
        this.goalSelector.add(5, new LookAroundGoal(this));

        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, false));
    }

    // --- STATE OF THE FIGHT ---

    public RafeekState getState() {
        return RafeekState.byId(this.dataTracker.get(STATE));
    }

    public boolean hasStaff() {
        return this.getState() != RafeekState.ARMORED;
    }

    public boolean isArmored() {
        return this.dataTracker.get(ARMORED);
    }

    private boolean canWalk() {
        RafeekState state = this.getState();
        return state == RafeekState.ARMORED || state == RafeekState.MAGUS || state == RafeekState.FINAL;
    }

    // Everything that belongs to a state, also used when a saved boss is loaded
    private void setState(RafeekState state) {
        this.dataTracker.set(STATE, state.ordinal());
        this.stateTicks = 0;
        this.attackTicks = 0;
        this.currentPower = null;
        this.powerCooldown = 40;
        this.setNoGravity(state == RafeekState.SHIELDED);
        this.setArmor(state == RafeekState.ARMORED || state == RafeekState.DRAWING);
        this.setAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED, state == RafeekState.FINAL ? 0.36 : 0.28);
        this.bossBar.setColor(state == RafeekState.SHIELDED ? BossBar.Color.WHITE : BossBar.Color.PURPLE);
        this.bossBar.setDarkenSky(state.ordinal() >= RafeekState.SHIELDED.ordinal());
        this.getNavigation().stop();
    }

    private void setArmor(boolean armored) {
        this.dataTracker.set(ARMORED, armored);
        this.setAttribute(EntityAttributes.GENERIC_ARMOR, armored ? 16.0 : 0.0);
        this.setAttribute(EntityAttributes.GENERIC_ARMOR_TOUGHNESS, armored ? 8.0 : 0.0);
    }

    private void setAttribute(RegistryEntry<EntityAttribute> attribute, double value) {
        this.getAttributeInstance(attribute).setBaseValue(value);
    }

    private void tickState(ServerWorld world) {
        this.stateTicks++;
        float health = this.getHealth() / this.getMaxHealth();

        switch (this.getState()) {
            case ARMORED -> {
                if (health <= STAFF_HEALTH) {
                    setState(RafeekState.DRAWING);
                    world.sendEntityStatus(this, STATUS_DRAW_STAFF);
                    this.playSound(SoundEvents.ENTITY_EVOKER_PREPARE_SUMMON, 3.0F, 0.6F);
                }
            }
            case DRAWING -> {
                world.spawnParticles(ParticleTypes.REVERSE_PORTAL, this.getX(), this.getBodyY(0.5), this.getZ(), 12, 0.8, 1.5, 0.8, 0.1);
                if (this.stateTicks == DRAW_STAFF_TICKS / 2) {
                    shatterArmor(world); // At the moment he raises the staff
                }
                if (this.stateTicks >= DRAW_STAFF_TICKS) {
                    setState(RafeekState.MAGUS);
                }
            }
            case MAGUS -> {
                if (health <= SHIELD_HEALTH) {
                    this.groundY = RafeekEffects.findGround(world, this.getX(), this.getY(), this.getZ());
                    setState(RafeekState.SHIELDED);
                    spawnCrystals(world);
                    pushPlayersAway(7.0, 1.2);
                    this.playSound(SoundEvents.ENTITY_WITHER_SPAWN, 3.0F, 1.2F);
                }
            }
            case SHIELDED -> {
                this.crystals.removeIf(Entity::isRemoved);
                if (this.crystals.isEmpty()) {
                    setState(RafeekState.STUNNED);
                    world.spawnParticles(RafeekEffects.PURPLE, this.getX(), this.getBodyY(0.5), this.getZ(), 200, 1.5, 2.0, 1.5, 0);
                    this.playSound(SoundEvents.BLOCK_GLASS_BREAK, 3.0F, 0.4F);
                    this.playSound(SoundEvents.ENTITY_WITHER_HURT, 3.0F, 0.6F);
                }
            }
            case STUNNED -> {
                if (this.stateTicks % 5 == 0) {
                    world.spawnParticles(ParticleTypes.ENCHANTED_HIT, this.getX(), this.getBodyY(0.9), this.getZ(), 10, 0.7, 0.3, 0.7, 0.1);
                }
                if (this.stateTicks >= STUN_TICKS) {
                    setState(RafeekState.FINAL);
                    pushPlayersAway(8.0, 1.5);
                    world.spawnParticles(ParticleTypes.EXPLOSION, this.getX(), this.getBodyY(0.5), this.getZ(), 10, 2.0, 1.0, 2.0, 0);
                    this.playSound(SoundEvents.ENTITY_ENDER_DRAGON_GROWL, 3.0F, 0.6F);
                }
            }
            case FINAL -> world.spawnParticles(RafeekEffects.PURPLE, this.getX(), this.getBodyY(0.5), this.getZ(), 2, 0.8, 1.5, 0.8, 0);
        }
    }

    private void shatterArmor(ServerWorld world) {
        setArmor(false);
        pushPlayersAway(7.0, 1.2);
        world.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, Blocks.BLACKSTONE.getDefaultState()),
                this.getX(), this.getBodyY(0.6), this.getZ(), 250, 1.0, 1.2, 1.0, 0.3);
        world.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, Blocks.AMETHYST_BLOCK.getDefaultState()),
                this.getX(), this.getBodyY(0.9), this.getZ(), 80, 1.2, 0.4, 1.0, 0.3);
        this.playSound(SoundEvents.ITEM_SHIELD_BREAK, 3.0F, 0.5F);
        this.playSound(SoundEvents.BLOCK_AMETHYST_CLUSTER_BREAK, 3.0F, 0.6F);
        this.playSound(SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, 3.0F, 1.2F);
    }

    private void spawnCrystals(ServerWorld world) {
        this.crystals.clear();
        for (int i = 0; i < CRYSTAL_COUNT; i++) {
            double angle = Math.PI * 2 * (i + 0.5) / CRYSTAL_COUNT;
            // Try 8 blocks away first, then move closer if there is a wall or a cliff in the way
            for (int range = 8; range >= 2; range -= 2) {
                double x = this.getX() + Math.cos(angle) * range;
                double z = this.getZ() + Math.sin(angle) * range;
                double y = RafeekEffects.findGround(world, x, this.groundY, z);
                MagusCrystalEntity crystal = new MagusCrystalEntity(world, this, new Vec3d(x, y, z));
                boolean fits = Math.abs(y - this.groundY) <= 3 && world.isSpaceEmpty(crystal);
                if (fits || range == 2) {
                    world.spawnEntity(crystal);
                    this.crystals.add(crystal);
                    break;
                }
            }
        }
    }

    // --- PLAYERS ---

    // Players who take part in the fight
    public List<ServerPlayerEntity> getFighters() {
        if (!(this.getWorld() instanceof ServerWorld world)) {
            return List.of();
        }
        return world.getPlayers(player -> player.isAlive() && !player.isSpectator() && !player.isCreative()
                && player.squaredDistanceTo(this) <= FIGHT_RANGE * FIGHT_RANGE);
    }

    private void pushPlayersAway(double range, double strength) {
        for (ServerPlayerEntity player : getFighters()) {
            if (player.distanceTo(this) <= range) {
                Vec3d away = player.getPos().subtract(this.getPos()).multiply(1, 0, 1).normalize().multiply(strength);
                RafeekEffects.push(player, new Vec3d(away.x, 0.5, away.z));
            }
        }
    }

    // If everyone died or ran away, he heals and puts his armor back on
    private void tickReset() {
        boolean untouched = this.getState() == RafeekState.ARMORED && this.getHealth() >= this.getMaxHealth();
        this.noPlayersTicks = untouched || !getFighters().isEmpty() ? 0 : this.noPlayersTicks + 1;
        if (this.noPlayersTicks >= RESET_TICKS) {
            this.noPlayersTicks = 0;
            this.worldEffects.clear();
            this.setHealth(this.getMaxHealth());
            setState(RafeekState.ARMORED);
        }
    }

    // --- HIS ARENA ---

    public void setHome(BlockPos home) {
        this.home = home;
    }

    // True for every block that belongs to his arena
    public boolean protects(BlockPos pos) {
        return this.home != null && Math.abs(pos.getY() - this.home.getY()) <= 30
                && Math.hypot(pos.getX() - this.home.getX(), pos.getZ() - this.home.getZ()) <= ARENA_RADIUS;
    }

    // Brings him back when he falls off or gets lured away
    private void tickHome(ServerWorld world) {
        if (this.home == null) {
            return;
        }
        boolean fell = this.getY() < this.home.getY() - 6;
        boolean tooFar = Math.hypot(this.getX() - this.home.getX(), this.getZ() - this.home.getZ()) > ARENA_RADIUS + 4;
        if (fell || tooFar) {
            world.spawnParticles(ParticleTypes.REVERSE_PORTAL, this.getX(), this.getBodyY(0.5), this.getZ(), 120, 0.8, 1.6, 0.8, 0.1);
            this.getNavigation().stop();
            this.setVelocity(Vec3d.ZERO);
            this.requestTeleport(this.home.getX() + 0.5, this.home.getY(), this.home.getZ() + 0.5);
            this.playSound(SoundEvents.ENTITY_ENDERMAN_TELEPORT, 2.0F, 0.6F);
        }
    }

    // --- TICKING ---

    @Override
    public void tickMovement() {
        if (this.getWorld() instanceof ServerWorld && this.getState() == RafeekState.SHIELDED) {
            // Floats up slowly, then stays in the air
            double up = MathHelper.clamp((this.groundY + HOVER_HEIGHT - this.getY()) * 0.1, -0.2, 0.2);
            this.setVelocity(0, up, 0);
        }
        super.tickMovement();
        if (this.getWorld().isClient) {
            this.lastFloatPose = this.floatPose;
            this.lastKneelPose = this.kneelPose;
            this.floatPose = MathHelper.stepTowards(this.floatPose, this.getState() == RafeekState.SHIELDED ? 1 : 0, 0.1F);
            this.kneelPose = MathHelper.stepTowards(this.kneelPose, this.getState() == RafeekState.STUNNED ? 1 : 0, 0.12F);
        }
        if (!(this.getWorld() instanceof ServerWorld world) || !this.isAlive()) {
            return;
        }

        tickState(world);
        tickReset();
        tickHome(world);
        this.worldEffects.removeIf(effect -> effect.tick(this, world));
        this.bossBar.setPercent(this.getHealth() / this.getMaxHealth());

        if (this.powerCooldown > 0) {
            this.powerCooldown--;
        }
        if (this.blinkCooldown > 0) {
            this.blinkCooldown--;
        }
        LivingEntity target = this.getTarget();
        this.cantSeeTargetTicks = target == null || this.canSee(target) ? 0 : this.cantSeeTargetTicks + 1;

        // The damage lands when the swing connects, so players have time to dodge
        if (this.attackTicks > 0 && --this.attackTicks == 0) {
            if (target != null && target.isAlive() && this.isInAttackRange(target)) {
                this.tryAttack(target);
            }
            this.playSound(SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, 2.0F, 0.5F);
        }
    }

    // He can't move or think while drawing the staff or lying stunned
    @Override
    protected boolean isImmobile() {
        RafeekState state = this.getState();
        return super.isImmobile() || state == RafeekState.DRAWING || state == RafeekState.STUNNED;
    }

    @Override
    public void onDeath(DamageSource source) {
        this.worldEffects.clear();
        super.onDeath(source);
        this.bossBar.setPercent(0.0F);
    }

    @Override
    protected void dropLoot(DamageSource source, boolean causedByPlayer) {
        super.dropLoot(source, causedByPlayer);
        for (ItemStack reward : List.of(new ItemStack(ModItems.CORRUPTED_CORE), ModPaintings.createRafeekPainting())) {
            ItemEntity item = this.dropStack(reward);
            if (item != null) {
                item.setCovetedItem(); // Never disappears, like a Nether Star
            }
        }
    }

    // --- TAKING DAMAGE ---

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (this.getWorld().isClient || source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return super.damage(source, amount); // Commands like /kill always work
        }

        RafeekState state = this.getState();
        if (state == RafeekState.DRAWING || state == RafeekState.SHIELDED) {
            if (source.getAttacker() instanceof PlayerEntity) {
                this.playSound(SoundEvents.ITEM_SHIELD_BLOCK, 1.5F, 0.6F);
            }
            return false;
        }

        amount = Math.min(amount, MAX_DAMAGE_PER_HIT);
        if (state == RafeekState.STUNNED) {
            amount *= 2;
        }
        int extraPlayers = Math.max(0, getFighters().size() - 1);
        return super.damage(source, amount / (1 + extraPlayers * EXTRA_PLAYER_TOUGHNESS));
    }

    @Override
    public boolean handleFallDamage(float fallDistance, float damageMultiplier, DamageSource damageSource) {
        return false;
    }

    // --- NO EASY TRICKS ---

    @Override
    public boolean canHaveStatusEffect(StatusEffectInstance effect) {
        return !effect.getEffectType().equals(RafeekEffects.freezeEffect()) && super.canHaveStatusEffect(effect);
    }

    @Override
    protected boolean canStartRiding(Entity entity) {
        return false; // No trapping him in a boat
    }

    @Override
    public boolean canUsePortals(boolean allowVehicles) {
        return false;
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    // --- BOSS BAR ---

    @Override
    public void onStartedTrackingBy(ServerPlayerEntity player) {
        super.onStartedTrackingBy(player);
        this.bossBar.addPlayer(player);
    }

    @Override
    public void onStoppedTrackingBy(ServerPlayerEntity player) {
        super.onStoppedTrackingBy(player);
        this.bossBar.removePlayer(player);
    }

    @Override
    public void setCustomName(@Nullable Text name) {
        super.setCustomName(name);
        this.bossBar.setName(this.getDisplayName());
    }

    // --- ANIMATIONS ---

    public RafeekPower getAnimatedPower() {
        return this.animatedPower;
    }

    public float getFloatPose(float tickDelta) {
        return MathHelper.lerp(tickDelta, this.lastFloatPose, this.floatPose);
    }

    public float getKneelPose(float tickDelta) {
        return MathHelper.lerp(tickDelta, this.lastKneelPose, this.kneelPose);
    }

    private void startAttack() {
        this.attackTicks = ATTACK_HIT_DELAY;
        this.getWorld().sendEntityStatus(this, STATUS_ATTACK);
    }

    @Override
    public void handleStatus(byte status) {
        if (status >= STATUS_POWER && status < STATUS_POWER + RafeekPower.values().length) {
            this.attackAnimation.stop();
            this.animatedPower = RafeekPower.values()[status - STATUS_POWER];
            this.powerAnimation.start(this.age);
            return;
        }
        switch (status) {
            case STATUS_ATTACK -> this.attackAnimation.start(this.age);
            case STATUS_DRAW_STAFF -> {
                this.attackAnimation.stop();
                this.powerAnimation.stop();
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
        builder.add(STATE, RafeekState.ARMORED.ordinal());
        builder.add(ARMORED, true);
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putInt("FightState", this.getState().ordinal());
        if (this.home != null) {
            nbt.put("Home", NbtHelper.fromBlockPos(this.home));
        }
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        this.home = NbtHelper.toBlockPos(nbt, "Home").orElse(null);
        switch (RafeekState.byId(nbt.getInt("FightState"))) {
            case ARMORED -> setState(RafeekState.ARMORED);
            // His crystals are not saved, so phase 3 starts again: MAGUS switches to SHIELDED on low health
            case DRAWING, MAGUS, SHIELDED -> setState(RafeekState.MAGUS);
            case STUNNED, FINAL -> setState(RafeekState.FINAL);
        }
        this.bossBar.setName(this.getDisplayName());
    }

    // --- SPECIAL ATTACKS ---

    @Nullable
    private RafeekPower choosePower(LivingEntity target) {
        double distance = this.distanceTo(target);
        return switch (this.getState()) {
            case ARMORED -> {
                if (distance > 8 || target.getY() > this.getY() + 4) {
                    yield RafeekPower.BOULDER;
                }
                yield this.isOnGround() ? RafeekPower.QUAKE : null;
            }
            case SHIELDED -> this.lastPower == RafeekPower.BOLTS ? RafeekPower.STORM : RafeekPower.BOLTS;
            case MAGUS, FINAL -> {
                boolean hiding = distance > 16 || this.cantSeeTargetTicks > 40;
                if (hiding && this.blinkCooldown == 0) {
                    yield RafeekPower.BLINK;
                }
                List<RafeekPower> options = new ArrayList<>(List.of(RafeekPower.BOLTS, RafeekPower.STORM, RafeekPower.PRISON));
                if (this.getState() == RafeekState.FINAL && this.isOnGround()) {
                    options.add(RafeekPower.QUAKE);
                }
                options.remove(this.lastPower); // Never the same power twice in a row
                yield options.get(this.random.nextInt(options.size()));
            }
            default -> null;
        };
    }

    private int getPowerCooldown() {
        int base = switch (this.getState()) {
            case ARMORED -> 60;
            case MAGUS -> 40;
            default -> 22;
        };
        return base + this.random.nextInt(20);
    }

    private void tickPower(ServerWorld world, LivingEntity target, RafeekPower power, int time) {
        boolean lastStand = this.getState() == RafeekState.FINAL;
        boolean angry = lastStand || this.getState() == RafeekState.SHIELDED;

        switch (power) {
            case QUAKE -> {
                if (time == 10) {
                    Vec3d path = target.getPos().subtract(this.getPos()).multiply(0.07);
                    this.setVelocity(MathHelper.clamp(path.x, -0.5, 0.5), 0.85, MathHelper.clamp(path.z, -0.5, 0.5));
                    this.playSound(SoundEvents.ENTITY_RAVAGER_ROAR, 2.0F, 0.6F);
                }
            }
            case BOULDER -> {
                if (time == 8) {
                    this.playSound(SoundEvents.BLOCK_DEEPSLATE_BREAK, 3.0F, 0.5F);
                    world.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, Blocks.BLACKSTONE.getDefaultState()),
                            this.getX(), this.getY() + 0.3, this.getZ(), 60, 1.2, 0.2, 1.2, 0.1);
                }
                if (time == 22) {
                    BoulderEntity boulder = new BoulderEntity(world, this, this.getEyePos().add(0, 1.5, 0));
                    boulder.throwAt(target.getBoundingBox().getCenter(), 1.5F);
                    world.spawnEntity(boulder);
                    this.playSound(SoundEvents.ENTITY_IRON_GOLEM_ATTACK, 3.0F, 0.5F);
                }
            }
            case BOLTS -> {
                int shot = (time - 15) / 6;
                if (time >= 15 && (time - 15) % 6 == 0 && shot < (angry ? 5 : 4)) {
                    shootBolt(world, pickTarget(target, shot), angry ? 0.09F : 0.07F);
                }
            }
            case STORM -> {
                if (time == 2) {
                    this.playSound(SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, 2.0F, 0.6F);
                }
                if (time == 12 || time == 24 || time == 36) {
                    castStorm(world, angry ? 9 : 6, angry ? 24 : 28);
                }
                // Last stand: lightning and bolts at the same time
                if (lastStand && (time == 18 || time == 30 || time == 42)) {
                    shootBolt(world, pickTarget(target, time / 12), 0.08F);
                }
            }
            case PRISON -> {
                if (time == 20) {
                    this.worldEffects.add(new RafeekEffects.Ring(this.getPos(), 16, true, 0));
                    if (lastStand) {
                        this.worldEffects.add(new RafeekEffects.Ring(this.getPos(), 16, true, 16));
                    }
                    this.playSound(SoundEvents.BLOCK_AMETHYST_BLOCK_RESONATE, 4.0F, 0.5F);
                    this.playSound(SoundEvents.BLOCK_GLASS_BREAK, 2.0F, 0.5F);
                }
            }
            case BLINK -> {
                if (time == 1 || time == 11) {
                    world.spawnParticles(ParticleTypes.REVERSE_PORTAL, this.getX(), this.getBodyY(0.5), this.getZ(), 120, 0.8, 1.6, 0.8, 0.1);
                }
                if (time == 10) {
                    blinkTo(world, target);
                }
            }
        }
    }

    private void landQuake(ServerWorld world) {
        // Starts a moment after he lands, so players can react and jump
        this.worldEffects.add(new RafeekEffects.Ring(this.getPos(), 14, false, 4));
        if (this.getState() == RafeekState.FINAL) {
            this.worldEffects.add(new RafeekEffects.Ring(this.getPos(), 14, false, 20));
        }
        world.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, Blocks.DEEPSLATE.getDefaultState()),
                this.getX(), this.getY() + 0.2, this.getZ(), 150, 2.0, 0.2, 2.0, 0.3);
        this.playSound(SoundEvents.ENTITY_GENERIC_EXPLODE.value(), 3.0F, 0.6F);
    }

    // With more players, bolts are shared between all of them
    private LivingEntity pickTarget(LivingEntity target, int number) {
        List<ServerPlayerEntity> fighters = getFighters();
        return fighters.size() < 2 ? target : fighters.get(number % fighters.size());
    }

    private void shootBolt(ServerWorld world, LivingEntity target, float homing) {
        Vec3d start = this.getEyePos().add(this.getRotationVector(0, this.getHeadYaw()).multiply(1.6)).add(0, 0.6, 0);
        Vec3d spread = new Vec3d(this.random.nextGaussian(), this.random.nextGaussian() * 0.5 + 0.3, this.random.nextGaussian()).multiply(0.25);
        Vec3d direction = target.getBoundingBox().getCenter().subtract(start).normalize().add(spread);

        MagusBoltEntity bolt = new MagusBoltEntity(world, this, start, direction, BOLT_DAMAGE);
        bolt.follow(target, homing);
        world.spawnEntity(bolt);
        this.playSound(SoundEvents.ENTITY_EVOKER_CAST_SPELL, 2.0F, 1.2F);
    }

    // One circle under every player, plus random ones around them
    private void castStorm(ServerWorld world, int randomCircles, int warningTicks) {
        for (ServerPlayerEntity player : getFighters()) {
            for (int i = 0; i <= randomCircles; i++) {
                double x = player.getX() + (i == 0 ? 0 : (this.random.nextDouble() - 0.5) * 18);
                double z = player.getZ() + (i == 0 ? 0 : (this.random.nextDouble() - 0.5) * 18);
                double y = RafeekEffects.findGround(world, x, player.getY(), z);
                this.worldEffects.add(new RafeekEffects.StormStrike(new Vec3d(x, y, z), warningTicks));
            }
        }
    }

    private void blinkTo(ServerWorld world, LivingEntity target) {
        this.blinkCooldown = 100;
        for (int i = 0; i < 12; i++) {
            double angle = this.random.nextDouble() * Math.PI * 2;
            double x = target.getX() + Math.cos(angle) * 3.5;
            double z = target.getZ() + Math.sin(angle) * 3.5;
            if (this.teleport(x, RafeekEffects.findGround(world, x, target.getY(), z), z, false)) {
                this.playSound(SoundEvents.ENTITY_ENDERMAN_TELEPORT, 2.0F, 0.6F);
                return;
            }
        }
    }

    // Plays one special attack from start to end
    private static class PowerGoal extends Goal {
        private final RafeekEntity rafeek;
        private RafeekPower power;
        private int time;
        private boolean landed;

        public PowerGoal(RafeekEntity rafeek) {
            this.rafeek = rafeek;
            this.setControls(EnumSet.of(Control.MOVE, Control.LOOK));
        }

        @Override
        public boolean canStart() {
            LivingEntity target = this.rafeek.getTarget();
            if (target == null || !target.isAlive() || this.rafeek.powerCooldown > 0 || this.rafeek.attackTicks > 0) {
                return false;
            }
            this.power = this.rafeek.choosePower(target);
            return this.power != null;
        }

        @Override
        public void start() {
            this.time = 0;
            this.landed = false;
            this.rafeek.currentPower = this.power;
            this.rafeek.lastPower = this.power;
            this.rafeek.getNavigation().stop();
            this.rafeek.getWorld().sendEntityStatus(this.rafeek, (byte) (STATUS_POWER + this.power.ordinal()));
        }

        @Override
        public boolean shouldContinue() {
            LivingEntity target = this.rafeek.getTarget();
            return this.rafeek.currentPower == this.power && this.time < this.power.getDuration()
                    && target != null && target.isAlive();
        }

        @Override
        public void tick() {
            LivingEntity target = this.rafeek.getTarget();
            if (target == null || !(this.rafeek.getWorld() instanceof ServerWorld world)) {
                return;
            }
            this.time++;
            this.rafeek.getLookControl().lookAt(target, 30.0F, 60.0F);
            this.rafeek.tickPower(world, target, this.power, this.time);

            if (this.power == RafeekPower.QUAKE && !this.landed && this.time > 14 && this.rafeek.isOnGround()) {
                this.landed = true;
                this.rafeek.landQuake(world);
            }
        }

        @Override
        public void stop() {
            // If currentPower changed, a new phase started and already set its own cooldown
            if (this.rafeek.currentPower == this.power) {
                this.rafeek.currentPower = null;
                this.rafeek.powerCooldown = this.rafeek.getPowerCooldown();
            }
        }

        @Override
        public boolean shouldRunEveryTick() {
            return true;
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
        public boolean canStart() {
            return this.rafeek.canWalk() && super.canStart();
        }

        @Override
        public boolean shouldContinue() {
            return this.rafeek.canWalk() && super.shouldContinue();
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
