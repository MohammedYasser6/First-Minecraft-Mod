package net.mohammed.firstmod.world.feature;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.inventory.LootableInventory;
import net.minecraft.loot.LootTable;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;
import net.mohammed.firstmod.FirstMod;
import net.mohammed.firstmod.block.ModBlocks;

// A dark tower with stairs around the outside and a chest with Corrupted Shards at the top
public class SpireFeature extends Feature<DefaultFeatureConfig> {
    public static final RegistryKey<LootTable> LOOT = RegistryKey.of(RegistryKeys.LOOT_TABLE,
            Identifier.of(FirstMod.MOD_ID, "chests/spire"));

    private static final int BASE_RADIUS = 4;
    private static final int TOP_RADIUS = 4;

    public SpireFeature() {
        super(DefaultFeatureConfig.CODEC);
    }

    @Override
    public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
        StructureWorldAccess world = context.getWorld();
        Random random = context.getRandom();
        BlockPos ground = context.getOrigin().down();
        if (!hasRoom(world, ground)) {
            return false;
        }

        int height = 22 + random.nextInt(9);
        for (int y = -6; y < height; y++) {
            buildLayer(world, random, ground.up(y), radiusAt(y, height), y <= 0);
        }
        buildStairs(world, ground, height);
        buildTop(world, random, ground.up(height));
        return true;
    }

    // Only on islands that are big enough, and never inside the arena (it has no soil)
    private static boolean hasRoom(StructureWorldAccess world, BlockPos ground) {
        if (!world.getBlockState(ground).isOf(ModBlocks.CORRUPTED_SOIL)) {
            return false;
        }
        for (int x = -BASE_RADIUS; x <= BASE_RADIUS; x += BASE_RADIUS) {
            for (int z = -BASE_RADIUS; z <= BASE_RADIUS; z += BASE_RADIUS) {
                int top = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, ground.getX() + x, ground.getZ() + z) - 1;
                if (Math.abs(top - ground.getY()) > 4) {
                    return false;
                }
            }
        }
        return true;
    }

    private static double radiusAt(int y, int height) {
        return BASE_RADIUS - 1.6 * Math.max(0, y) / height;
    }

    private void buildLayer(StructureWorldAccess world, Random random, BlockPos center, double radius, boolean onlyFillAir) {
        for (int x = -BASE_RADIUS; x <= BASE_RADIUS; x++) {
            for (int z = -BASE_RADIUS; z <= BASE_RADIUS; z++) {
                BlockPos pos = center.add(x, 0, z);
                if (Math.hypot(x, z) <= radius && (!onlyFillAir || world.isAir(pos))) {
                    this.setBlockState(world, pos, pickStone(random));
                }
            }
        }
    }

    // Two blocks wide, one block up for every step. The stairs follow the tower while it gets thinner
    private void buildStairs(StructureWorldAccess world, BlockPos ground, int height) {
        double angle = 0;
        // Starts below the ground, so the stairs also reach the floor when the island slopes down
        for (int y = -4; y <= height; y++) {
            double radius = radiusAt(y, height) + 1;
            double nextAngle = angle + 1.5 / radius;
            for (double a = angle; a <= nextAngle; a += 0.1) {
                for (double r = radius - 0.5; r <= radius + 1.5; r += 0.5) {
                    BlockPos step = ground.add((int) Math.round(Math.cos(a) * r), y, (int) Math.round(Math.sin(a) * r));
                    if (y > 0 || world.isAir(step)) {
                        this.setBlockState(world, step, ModBlocks.CORRUPTED_BRICKS.getDefaultState());
                    }
                    for (int i = 1; i <= 3 && y >= 0; i++) {
                        if (y + i <= height && !world.isAir(step.up(i))) {
                            this.setBlockState(world, step.up(i), Blocks.AIR.getDefaultState()); // Room to walk
                        }
                    }
                }
            }
            angle = nextAngle;
        }
    }

    private void buildTop(StructureWorldAccess world, Random random, BlockPos center) {
        for (int x = -TOP_RADIUS; x <= TOP_RADIUS; x++) {
            for (int z = -TOP_RADIUS; z <= TOP_RADIUS; z++) {
                double distance = Math.hypot(x, z);
                // Leaves the outer ring open where the stairs arrive
                if (distance <= 2.6) {
                    this.setBlockState(world, center.add(x, 0, z), ModBlocks.CORRUPTED_BRICKS.getDefaultState());
                }
            }
        }
        // Four crystal claws around the chest
        for (int x = -2; x <= 2; x += 4) {
            for (int z = -2; z <= 2; z += 4) {
                int clawHeight = 2 + random.nextInt(3);
                this.setBlockState(world, center.add(x, 0, z), ModBlocks.CORRUPTED_BRICKS.getDefaultState());
                for (int y = 1; y <= clawHeight; y++) {
                    this.setBlockState(world, center.add(x, y, z), ModBlocks.CORRUPTED_CRYSTAL.getDefaultState());
                }
            }
        }
        this.setBlockState(world, center.up(), Blocks.CHEST.getDefaultState().with(ChestBlock.FACING,
                Direction.Type.HORIZONTAL.random(random)));
        LootableInventory.setLootTable(world, random, center.up(), LOOT);
    }

    private static BlockState pickStone(Random random) {
        int roll = random.nextInt(10);
        if (roll == 0) {
            return ModBlocks.CRACKED_CORRUPTED_STONE.getDefaultState();
        }
        return roll < 4 ? ModBlocks.CORRUPTED_BRICKS.getDefaultState() : ModBlocks.CORRUPTED_STONE.getDefaultState();
    }
}
