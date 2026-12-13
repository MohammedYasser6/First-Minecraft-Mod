package net.mohammed.firstmod.world.feature;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;
import net.mohammed.firstmod.block.ModBlocks;

// A few giant crystals that grow out of the ground in different directions
public class CrystalSpikeFeature extends Feature<DefaultFeatureConfig> {
    public CrystalSpikeFeature() {
        super(DefaultFeatureConfig.CODEC);
    }

    @Override
    public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
        StructureWorldAccess world = context.getWorld();
        Random random = context.getRandom();
        BlockPos ground = context.getOrigin().down();
        if (!world.getBlockState(ground).isOf(ModBlocks.CORRUPTED_SOIL)) {
            return false;
        }

        int count = 2 + random.nextInt(3);
        for (int i = 0; i < count; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double lean = 0.15 + random.nextDouble() * 0.55;
            Vec3d direction = new Vec3d(Math.cos(angle) * lean, 1, Math.sin(angle) * lean).normalize();
            growCrystal(world, ground, direction, 5 + random.nextInt(7), 1.0 + random.nextDouble() * 0.8);
        }
        return true;
    }

    private void growCrystal(StructureWorldAccess world, BlockPos ground, Vec3d direction, int length, double width) {
        for (double step = -2; step <= length; step += 0.5) {
            double radius = width * (1 - Math.max(0, step) / (length + 1));
            Vec3d center = Vec3d.ofCenter(ground).add(direction.multiply(step));
            int range = (int) Math.ceil(radius);
            for (BlockPos pos : BlockPos.iterate(BlockPos.ofFloored(center).add(-range, 0, -range), BlockPos.ofFloored(center).add(range, 0, range))) {
                double distance = Math.hypot(pos.getX() + 0.5 - center.x, pos.getZ() + 0.5 - center.z);
                boolean canReplace = world.isAir(pos) || world.getBlockState(pos).isOf(ModBlocks.CORRUPTED_SOIL);
                if (distance <= Math.max(radius, 0.5) && canReplace) {
                    this.setBlockState(world, pos, ModBlocks.CORRUPTED_CRYSTAL.getDefaultState());
                }
            }
        }
    }
}
