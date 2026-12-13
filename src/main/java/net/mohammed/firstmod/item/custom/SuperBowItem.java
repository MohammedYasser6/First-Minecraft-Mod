package net.mohammed.firstmod.item.custom;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.item.BowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SuperBowItem extends BowItem {
    public SuperBowItem(Settings settings) {
        super(settings);
    }

    @Override
    public void usageTick(World world, LivingEntity user, ItemStack stack, int remainingUseTicks) {
        // Spectral Insight: Make nearby enemies glow while drawing the bow
        if (!world.isClient && remainingUseTicks % 10 == 0) {
            Box box = user.getBoundingBox().expand(20.0);
            List<LivingEntity> entities = world.getNonSpectatingEntities(LivingEntity.class, box);
            for (LivingEntity entity : entities) {
                if (entity != user) {
                    entity.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 40, 0, false, false));
                }
            }
        }
    }

    // The vanilla bow code handles firing, ammo and enchantments. We only change the stats.

    // Arrows fly 1.5x faster (full draw is 4.5 instead of 3.0)
    @Override
    protected void shoot(LivingEntity shooter, ProjectileEntity projectile, int index, float speed, float divergence, float yaw, @Nullable LivingEntity target) {
        super.shoot(shooter, projectile, index, speed * 1.5F, divergence, yaw, target);
    }

    // Adding 12.0 damage ensures it one-shots Zombies/Skeletons (20 HP)
    @Override
    protected ProjectileEntity createArrowEntity(World world, LivingEntity shooter, ItemStack weaponStack, ItemStack projectileStack, boolean critical) {
        ProjectileEntity projectile = super.createArrowEntity(world, shooter, weaponStack, projectileStack, critical);
        if (projectile instanceof PersistentProjectileEntity arrow) {
            arrow.setDamage(arrow.getDamage() + 12.0D);
        }
        return projectile;
    }
}
