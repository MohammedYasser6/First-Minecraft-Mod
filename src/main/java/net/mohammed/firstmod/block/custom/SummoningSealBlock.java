package net.mohammed.firstmod.block.custom;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.BlockView;
import net.minecraft.world.Difficulty;
import net.mohammed.firstmod.block.ModBlocks;
import net.mohammed.firstmod.entity.ModEntities;
import net.mohammed.firstmod.entity.custom.RafeekEffects;
import net.mohammed.firstmod.entity.custom.RafeekEntity;
import org.jetbrains.annotations.Nullable;

import java.util.List;

// The middle of the arena. It runs the summoning: one lightning bolt for every shard, then Rafeek rises
public class SummoningSealBlock extends Block {
    public static final int PEDESTAL_DISTANCE = 9;
    private static final int LAST_STAGE = 8;
    private static final int TICKS_PER_STAGE = 12;

    public static final IntProperty STAGE = IntProperty.of("stage", 0, LAST_STAGE); // 0 = asleep

    public SummoningSealBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.getDefaultState().with(STAGE, 0));
    }

    // The four pedestals stand diagonally around the seal, one block higher
    public static List<BlockPos> getPedestals(BlockPos seal) {
        int d = PEDESTAL_DISTANCE;
        return List.of(seal.add(d, 1, d), seal.add(-d, 1, d), seal.add(-d, 1, -d), seal.add(d, 1, -d));
    }

    @Nullable
    public static BlockPos findSeal(BlockView world, BlockPos pedestal) {
        int d = PEDESTAL_DISTANCE;
        for (int x = -d; x <= d; x += 2 * d) {
            for (int z = -d; z <= d; z += 2 * d) {
                BlockPos pos = pedestal.add(x, -1, z);
                if (world.getBlockState(pos).isOf(ModBlocks.SUMMONING_SEAL)) {
                    return pos;
                }
            }
        }
        return null;
    }

    public static boolean isActive(BlockView world, BlockPos seal) {
        return world.getBlockState(seal).get(STAGE) > 0;
    }

    public static boolean canSummon(ServerWorld world, BlockPos seal, PlayerEntity player) {
        String problem = null;
        if (world.getDifficulty() == Difficulty.PEACEFUL) {
            problem = "message.firstmod.summon_peaceful";
        } else if (isActive(world, seal) || !world.getEntitiesByClass(RafeekEntity.class, new Box(seal).expand(64), RafeekEntity::isAlive).isEmpty()) {
            problem = "message.firstmod.summon_awake";
        }
        if (problem != null) {
            player.sendMessage(Text.translatable(problem).formatted(Formatting.LIGHT_PURPLE), true);
        }
        return problem == null;
    }

    public static void tryStart(ServerWorld world, BlockPos seal) {
        for (BlockPos pedestal : getPedestals(seal)) {
            BlockState state = world.getBlockState(pedestal);
            if (!state.isOf(ModBlocks.SHARD_PEDESTAL) || !state.get(ShardPedestalBlock.FILLED)) {
                return;
            }
        }
        world.playSound(null, seal, SoundEvents.BLOCK_END_PORTAL_SPAWN, SoundCategory.HOSTILE, 4.0F, 0.6F);
        setStage(world, seal, 1);
    }

    private static void setStage(ServerWorld world, BlockPos seal, int stage) {
        world.setBlockState(seal, ModBlocks.SUMMONING_SEAL.getDefaultState().with(STAGE, stage));
        if (stage > 0) {
            world.scheduleBlockTick(seal, ModBlocks.SUMMONING_SEAL, TICKS_PER_STAGE);
        }
    }

    @Override
    protected void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
        int stage = state.get(STAGE);
        if (stage == 0) {
            return;
        }
        Vec3d center = Vec3d.ofCenter(pos);
        List<BlockPos> pedestals = getPedestals(pos);

        if (stage <= pedestals.size()) {
            BlockPos pedestal = pedestals.get(stage - 1);
            if (world.getBlockState(pedestal).isOf(ModBlocks.SHARD_PEDESTAL)) {
                world.setBlockState(pedestal, ModBlocks.SHARD_PEDESTAL.getDefaultState());
            }
            strike(world, Vec3d.ofBottomCenter(pedestal.up()));
        }
        // A purple whirl that grows taller every stage
        for (int i = 0; i < stage * 20; i++) {
            double height = i / 20.0;
            double angle = i * 0.7;
            double radius = 2.5 - height * 0.15;
            RafeekEffects.show(world, i % 3 == 0 ? RafeekEffects.RED : RafeekEffects.PURPLE,
                    center.x + Math.cos(angle) * radius, pos.getY() + 1 + height, center.z + Math.sin(angle) * radius);
        }

        if (stage < LAST_STAGE) {
            setStage(world, pos, stage + 1);
        } else {
            setStage(world, pos, 0);
            strike(world, Vec3d.ofBottomCenter(pos.up()));
            spawnRafeek(world, pos);
        }
    }

    private static void strike(ServerWorld world, Vec3d pos) {
        LightningEntity lightning = EntityType.LIGHTNING_BOLT.create(world);
        if (lightning != null) {
            lightning.setCosmetic(true); // No fire and no damage
            lightning.refreshPositionAfterTeleport(pos);
            world.spawnEntity(lightning);
        }
    }

    private static void spawnRafeek(ServerWorld world, BlockPos seal) {
        RafeekEntity rafeek = ModEntities.RAFEEK.create(world);
        if (rafeek == null) {
            return;
        }
        rafeek.refreshPositionAndAngles(seal.getX() + 0.5, seal.getY() + 1, seal.getZ() + 0.5, 0, 0);
        rafeek.setHome(seal.up());
        world.spawnEntity(rafeek);
        world.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, rafeek.getX(), rafeek.getBodyY(0.5), rafeek.getZ(), 1, 0, 0, 0, 0);
        world.playSound(null, seal, SoundEvents.ENTITY_WITHER_SPAWN, SoundCategory.HOSTILE, 5.0F, 0.7F);
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(STAGE);
    }
}
