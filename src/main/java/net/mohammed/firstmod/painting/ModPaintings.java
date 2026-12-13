package net.mohammed.firstmod.painting;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.decoration.painting.PaintingVariant;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registerable;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.mohammed.firstmod.FirstMod;

public class ModPaintings {
    // Not in the "placeable" tag on purpose: normal paintings should never turn into this one by chance
    public static final RegistryKey<PaintingVariant> RAFEEK =
            RegistryKey.of(RegistryKeys.PAINTING_VARIANT, Identifier.of(FirstMod.MOD_ID, "rafeek"));

    public static void bootstrap(Registerable<PaintingVariant> context) {
        // 3x3 blocks, texture is textures/painting/rafeek.png
        context.register(RAFEEK, new PaintingVariant(3, 3, RAFEEK.getValue()));
    }

    // A painting item that always places the Rafeek painting
    public static ItemStack createRafeekPainting() {
        NbtCompound nbt = new NbtCompound();
        nbt.putString("id", "minecraft:painting");
        nbt.putString("variant", RAFEEK.getValue().toString());

        ItemStack stack = new ItemStack(Items.PAINTING);
        stack.set(DataComponentTypes.ENTITY_DATA, NbtComponent.of(nbt));
        return stack;
    }
}
