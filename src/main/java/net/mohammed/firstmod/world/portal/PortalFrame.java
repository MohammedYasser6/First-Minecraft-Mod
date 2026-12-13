package net.mohammed.firstmod.world.portal;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.mohammed.firstmod.block.ModBlocks;
import net.mohammed.firstmod.block.custom.CorruptedPortalBlock;
import net.mohammed.firstmod.util.ModTags;

import java.util.Optional;

// Finds a rectangle made of frame blocks and fills it with the portal. Works like a Nether portal
public record PortalFrame(BlockPos corner, Direction.Axis axis, int width, int height) {
    private static final int MIN_WIDTH = 2;
    private static final int MIN_HEIGHT = 3;
    private static final int MAX_SIZE = 21;

    // "inside" is any empty block between the frame blocks
    public static Optional<PortalFrame> find(World world, BlockPos inside) {
        return find(world, inside, Direction.Axis.X).or(() -> find(world, inside, Direction.Axis.Z));
    }

    private static Optional<PortalFrame> find(World world, BlockPos inside, Direction.Axis axis) {
        if (!isEmpty(world, inside)) {
            return Optional.empty();
        }
        Direction right = rightOf(axis);

        // Walk down, then left, to the bottom left corner
        BlockPos corner = inside;
        for (int i = 0; i < MAX_SIZE && isEmpty(world, corner.down()); i++) {
            corner = corner.down();
        }
        for (int i = 0; i < MAX_SIZE && isEmpty(world, corner.offset(right, -1)); i++) {
            corner = corner.offset(right, -1);
        }

        int width = 0;
        while (width <= MAX_SIZE && isEmpty(world, corner.offset(right, width)) && isFrame(world, corner.offset(right, width).down())) {
            width++;
        }
        int height = 0;
        while (height <= MAX_SIZE && isOpenRow(world, corner.up(height), right, width)) {
            height++;
        }

        boolean rightSize = width >= MIN_WIDTH && width <= MAX_SIZE && height >= MIN_HEIGHT && height <= MAX_SIZE;
        if (!rightSize || !isTop(world, corner.up(height), right, width)) {
            return Optional.empty();
        }
        return Optional.of(new PortalFrame(corner, axis, width, height));
    }

    public void fillWithPortal(World world) {
        BlockState portal = ModBlocks.CORRUPTED_PORTAL.getDefaultState().with(CorruptedPortalBlock.AXIS, this.axis);
        for (int x = 0; x < this.width; x++) {
            for (int y = 0; y < this.height; y++) {
                // FORCE_STATE: don't check the frame until every portal block is placed
                world.setBlockState(this.corner.offset(rightOf(this.axis), x).up(y), portal, Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            }
        }
    }

    // Empty inside, with a frame block at both ends
    private static boolean isOpenRow(World world, BlockPos rowStart, Direction right, int width) {
        for (int i = 0; i < width; i++) {
            if (!isEmpty(world, rowStart.offset(right, i))) {
                return false;
            }
        }
        return isFrame(world, rowStart.offset(right, -1)) && isFrame(world, rowStart.offset(right, width));
    }

    private static boolean isTop(World world, BlockPos rowStart, Direction right, int width) {
        for (int i = 0; i < width; i++) {
            if (!isFrame(world, rowStart.offset(right, i))) {
                return false;
            }
        }
        return true;
    }

    private static Direction rightOf(Direction.Axis axis) {
        return axis == Direction.Axis.X ? Direction.EAST : Direction.SOUTH;
    }

    private static boolean isEmpty(World world, BlockPos pos) {
        return world.getBlockState(pos).isAir();
    }

    private static boolean isFrame(World world, BlockPos pos) {
        return world.getBlockState(pos).isIn(ModTags.Blocks.CORRUPTED_PORTAL_FRAME);
    }
}
