package net.mohammed.firstmod.block.custom;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.mohammed.firstmod.item.ModItems;

// Holds one Corrupted Shard. When all four around the seal are filled, Rafeek wakes up
public class ShardPedestalBlock extends Block {
    public static final BooleanProperty FILLED = BooleanProperty.of("filled");

    private static final VoxelShape SHAPE = VoxelShapes.union(
            Block.createCuboidShape(1, 0, 1, 15, 3, 15),
            Block.createCuboidShape(4, 3, 4, 12, 12, 12),
            Block.createCuboidShape(2, 12, 2, 14, 16, 14));

    public ShardPedestalBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.getDefaultState().with(FILLED, false));
    }

    @Override
    protected ItemActionResult onUseWithItem(ItemStack stack, BlockState state, World world, BlockPos pos,
                                             PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (!stack.isOf(ModItems.CORRUPTED_SHARD) || state.get(FILLED)) {
            return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (world instanceof ServerWorld serverWorld) {
            BlockPos seal = SummoningSealBlock.findSeal(world, pos);
            if (seal != null && !SummoningSealBlock.canSummon(serverWorld, seal, player)) {
                return ItemActionResult.SUCCESS; // The player got a message, the shard is not used
            }
            world.setBlockState(pos, state.with(FILLED, true));
            stack.decrementUnlessCreative(1, player);
            world.playSound(null, pos, SoundEvents.BLOCK_END_PORTAL_FRAME_FILL, SoundCategory.BLOCKS, 1.5F, 0.7F);
            if (seal != null) {
                SummoningSealBlock.tryStart(serverWorld, seal);
            }
        }
        return ItemActionResult.success(world.isClient);
    }

    // An empty hand takes the shard back
    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!state.get(FILLED) || !player.getMainHandStack().isEmpty()) {
            return ActionResult.PASS;
        }
        if (!world.isClient) {
            BlockPos seal = SummoningSealBlock.findSeal(world, pos);
            if (seal != null && SummoningSealBlock.isActive(world, seal)) {
                return ActionResult.CONSUME; // Too late, he is already waking up
            }
            world.setBlockState(pos, state.with(FILLED, false));
            player.getInventory().offerOrDrop(new ItemStack(ModItems.CORRUPTED_SHARD));
            world.playSound(null, pos, SoundEvents.BLOCK_AMETHYST_BLOCK_HIT, SoundCategory.BLOCKS, 1.0F, 0.8F);
        }
        return ActionResult.success(world.isClient);
    }

    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPE;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FILLED);
    }
}
