package net.mohammed.firstmod.world.feature;

import net.minecraft.block.BlockState;
import net.minecraft.block.PillarBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;
import net.mohammed.firstmod.block.ModBlocks;

// A black tree without leaves. Every branch goes out to the side and then up
public class DeadTreeFeature extends Feature<DefaultFeatureConfig> {
    public DeadTreeFeature() {
        super(DefaultFeatureConfig.CODEC);
    }

    @Override
    public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
        StructureWorldAccess world = context.getWorld();
        Random random = context.getRandom();
        BlockPos origin = context.getOrigin();
        if (!world.getBlockState(origin.down()).isOf(ModBlocks.CORRUPTED_SOIL)) {
            return false;
        }

        int height = 5 + random.nextInt(5);
        for (int y = 0; y < height; y++) {
            placeLog(world, origin.up(y), Direction.Axis.Y);
        }
        for (Direction side : Direction.Type.HORIZONTAL) {
            if (random.nextInt(4) == 0) {
                continue; // Some sides stay empty
            }
            BlockPos branch = origin.up(height / 2 + random.nextInt(height - height / 2));
            int length = 1 + random.nextInt(3);
            for (int i = 1; i <= length; i++) {
                branch = branch.offset(side);
                placeLog(world, branch, side.getAxis());
            }
            int tip = 1 + random.nextInt(2);
            for (int i = 1; i <= tip; i++) {
                placeLog(world, branch.up(i), Direction.Axis.Y);
            }
        }
        return true;
    }

    private void placeLog(StructureWorldAccess world, BlockPos pos, Direction.Axis axis) {
        if (world.isAir(pos)) {
            BlockState log = ModBlocks.CORRUPTED_LOG.getDefaultState().with(PillarBlock.AXIS, axis);
            this.setBlockState(world, pos, log);
        }
    }
}
