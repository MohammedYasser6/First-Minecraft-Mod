package net.mohammed.firstmod.item.custom;

import net.minecraft.entity.EyeOfEnderEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import net.mohammed.firstmod.util.ModTags;
import net.mohammed.firstmod.world.ModDimensions;
import net.mohammed.firstmod.world.portal.PortalFrame;

import java.util.List;
import java.util.Optional;

// Opens the portal. Thrown inside the Corrupted Lands, it flies towards the throne arena
public class CorruptedEyeItem extends Item {
    private static final int SEARCH_RADIUS = 100;

    public CorruptedEyeItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        World world = context.getWorld();
        // Portals only connect the Overworld and the Corrupted Lands
        boolean rightWorld = world.getRegistryKey() == World.OVERWORLD || world.getRegistryKey() == ModDimensions.CORRUPTED_LANDS;
        if (!rightWorld || !world.getBlockState(context.getBlockPos()).isIn(ModTags.Blocks.CORRUPTED_PORTAL_FRAME)) {
            return ActionResult.PASS;
        }
        BlockPos inside = context.getBlockPos().offset(context.getSide());
        Optional<PortalFrame> frame = PortalFrame.find(world, inside);
        if (frame.isEmpty()) {
            return ActionResult.PASS;
        }

        if (!world.isClient) {
            frame.get().fillWithPortal(world);
            world.playSound(null, inside, SoundEvents.BLOCK_END_PORTAL_SPAWN, SoundCategory.BLOCKS, 0.7F, 1.4F);
            context.getStack().decrementUnlessCreative(1, context.getPlayer());
        }
        return ActionResult.success(world.isClient);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        // Clicking a block never throws it, so a wrong portal frame doesn't waste an eye
        boolean clickedBlock = raycast(world, user, RaycastContext.FluidHandling.NONE).getType() == HitResult.Type.BLOCK;
        if (clickedBlock || world.getRegistryKey() != ModDimensions.CORRUPTED_LANDS) {
            return TypedActionResult.pass(stack);
        }

        if (world instanceof ServerWorld serverWorld) {
            BlockPos arena = serverWorld.locateStructure(ModTags.Structures.THRONE_ARENA, user.getBlockPos(), SEARCH_RADIUS, false);
            if (arena == null) {
                return TypedActionResult.fail(stack);
            }
            EyeOfEnderEntity eye = new EyeOfEnderEntity(world, user.getX(), user.getBodyY(0.5), user.getZ());
            eye.setItem(stack);
            eye.initTargetPos(arena);
            world.spawnEntity(eye);
            world.playSound(null, user.getBlockPos(), SoundEvents.ENTITY_ENDER_EYE_LAUNCH, SoundCategory.PLAYERS, 1.0F, 0.6F);
            stack.decrementUnlessCreative(1, user);
        }
        return TypedActionResult.success(stack, world.isClient);
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.translatable("item.firstmod.corrupted_eye.tooltip").formatted(Formatting.DARK_PURPLE));
        tooltip.add(Text.translatable("item.firstmod.corrupted_eye.tooltip2").formatted(Formatting.DARK_PURPLE));
    }
}
