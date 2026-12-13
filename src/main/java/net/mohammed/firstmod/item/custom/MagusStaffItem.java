package net.mohammed.firstmod.item.custom;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.mohammed.firstmod.entity.custom.MagusBoltEntity;

import java.util.List;

// Rafeek's staff in the hands of a player. Right click shoots a Magus Bolt
public class MagusStaffItem extends Item {
    private static final float BOLT_DAMAGE = 12.0F;
    private static final int COOLDOWN_TICKS = 15;

    public MagusStaffItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient) {
            Vec3d direction = user.getRotationVector();
            Vec3d start = user.getEyePos().add(direction.multiply(0.8)).subtract(0, 0.3, 0);
            world.spawnEntity(new MagusBoltEntity(world, user, start, direction, BOLT_DAMAGE));
            stack.damage(1, user, LivingEntity.getSlotForHand(hand));
        }
        world.playSound(null, user.getBlockPos(), SoundEvents.ENTITY_EVOKER_CAST_SPELL, SoundCategory.PLAYERS, 0.8F, 1.5F);
        user.getItemCooldownManager().set(this, COOLDOWN_TICKS);
        user.incrementStat(Stats.USED.getOrCreateStat(this));
        return TypedActionResult.success(stack, world.isClient);
    }

    @Override
    public boolean canRepair(ItemStack stack, ItemStack ingredient) {
        return ingredient.isOf(Items.AMETHYST_SHARD);
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.translatable("item.firstmod.magus_staff.tooltip").formatted(Formatting.DARK_PURPLE));
    }
}
