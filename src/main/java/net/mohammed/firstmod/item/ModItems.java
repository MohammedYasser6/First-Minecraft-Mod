package net.mohammed.firstmod.item;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.*;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;
import net.mohammed.firstmod.FirstMod;
import net.mohammed.firstmod.entity.ModEntities;
import net.mohammed.firstmod.item.custom.ChiselItem;
import net.mohammed.firstmod.item.custom.CorruptedEyeItem;
import net.mohammed.firstmod.item.custom.HammerItem;
import net.mohammed.firstmod.item.custom.MagusStaffItem;
import net.mohammed.firstmod.item.custom.ModArmorItem;
import net.mohammed.firstmod.item.custom.SuperBowItem;
import net.mohammed.firstmod.painting.ModPaintings;

public class ModItems {
    // --- INGREDIENTS ---
    public static final Item BLUE_SAPPHIRE = registerItem("blue_sapphire", new Item(new Item.Settings()));
    public static final Item RAW_BLUE_SAPPHIRE = registerItem("raw_blue_sapphire", new Item(new Item.Settings()));

    // --- CUSTOM TOOLS ---
    public static final Item CHISEL = registerItem("chisel", new ChiselItem(new Item.Settings().maxDamage(32)));

    // --- HAMMER ---
    public static final Item BLUE_SAPPHIRE_HAMMER = registerItem("blue_sapphire_hammer",
            new HammerItem(ModToolMaterials.BLUE_SAPPHIRE, new Item.Settings()
                    .attributeModifiers(PickaxeItem.createAttributeModifiers(ModToolMaterials.BLUE_SAPPHIRE, 7, -3.4f))));

    // --- BLUE SAPPHIRE TOOLS & WEAPONS ---
    public static final Item BLUE_SAPPHIRE_SWORD = registerItem("blue_sapphire_sword",
            new SwordItem(ModToolMaterials.BLUE_SAPPHIRE, new Item.Settings()
                    .attributeModifiers(SwordItem.createAttributeModifiers(ModToolMaterials.BLUE_SAPPHIRE, 3, -2.4f))));

    public static final Item BLUE_SAPPHIRE_PICKAXE = registerItem("blue_sapphire_pickaxe",
            new PickaxeItem(ModToolMaterials.BLUE_SAPPHIRE, new Item.Settings()
                    .attributeModifiers(PickaxeItem.createAttributeModifiers(ModToolMaterials.BLUE_SAPPHIRE, 1, -2.8f))));

    public static final Item BLUE_SAPPHIRE_SHOVEL = registerItem("blue_sapphire_shovel",
            new ShovelItem(ModToolMaterials.BLUE_SAPPHIRE, new Item.Settings()
                    .attributeModifiers(ShovelItem.createAttributeModifiers(ModToolMaterials.BLUE_SAPPHIRE, 1.5f, -3.0f))));

    public static final Item BLUE_SAPPHIRE_AXE = registerItem("blue_sapphire_axe",
            new AxeItem(ModToolMaterials.BLUE_SAPPHIRE, new Item.Settings()
                    .attributeModifiers(AxeItem.createAttributeModifiers(ModToolMaterials.BLUE_SAPPHIRE, 6, -3.1f))));

    public static final Item BLUE_SAPPHIRE_HOE = registerItem("blue_sapphire_hoe",
            new HoeItem(ModToolMaterials.BLUE_SAPPHIRE, new Item.Settings()
                    .attributeModifiers(HoeItem.createAttributeModifiers(ModToolMaterials.BLUE_SAPPHIRE, 0, -3.0f))));


    // --- FOOD ---
    public static final Item BEEF_SANDWICH = registerItem("beef_sandwich", new Item(new Item.Settings().food(ModFoodComponents.BEEF_SANDWICH)));

    // --- ARMOR ---
    public static final Item BLUE_SAPPHIRE_HELMET = registerItem("blue_sapphire_helmet",
            new ModArmorItem(   ModArmorMaterials.BLUE_SAPPHIRE_ARMOUR_MATERIALS, ArmorItem.Type.HELMET, new Item.Settings()
                    .maxDamage(ArmorItem.Type.HELMET.getMaxDamage(33)))); // 33 is the durability multiplier (Diamond level)

    public static final Item BLUE_SAPPHIRE_CHESTPLATE = registerItem("blue_sapphire_chestplate",
            new ArmorItem(ModArmorMaterials.BLUE_SAPPHIRE_ARMOUR_MATERIALS, ArmorItem.Type.CHESTPLATE, new Item.Settings()
                    .maxDamage(ArmorItem.Type.CHESTPLATE.getMaxDamage(33))));

    public static final Item BLUE_SAPPHIRE_LEGGINGS = registerItem("blue_sapphire_leggings",
            new ArmorItem(ModArmorMaterials.BLUE_SAPPHIRE_ARMOUR_MATERIALS, ArmorItem.Type.LEGGINGS, new Item.Settings()
                    .maxDamage(ArmorItem.Type.LEGGINGS.getMaxDamage(33))));

    public static final Item BLUE_SAPPHIRE_BOOTS = registerItem("blue_sapphire_boots",
            new ArmorItem(ModArmorMaterials.BLUE_SAPPHIRE_ARMOUR_MATERIALS, ArmorItem.Type.BOOTS, new Item.Settings()
                    .maxDamage(ArmorItem.Type.BOOTS.getMaxDamage(33))));
    // Replace your old registration with this:
    public static final Item SUPER_BOW = registerItem("super_bow",
            new SuperBowItem(new Item.Settings().maxDamage(1000))); // Boosted durability for a "Super" bow


    // --- RAFEEK'S REWARDS ---
    public static final Item CORRUPTED_CORE = registerItem("corrupted_core",
            new Item(new Item.Settings().fireproof().rarity(Rarity.EPIC)));

    public static final Item MAGUS_STAFF = registerItem("magus_staff",
            new MagusStaffItem(new Item.Settings().maxDamage(600).fireproof().rarity(Rarity.EPIC)));

    // --- CORRUPTED LANDS ---
    public static final Item CORRUPTED_EYE = registerItem("corrupted_eye",
            new CorruptedEyeItem(new Item.Settings().rarity(Rarity.UNCOMMON)));

    public static final Item CORRUPTED_SHARD = registerItem("corrupted_shard",
            new Item(new Item.Settings().rarity(Rarity.RARE)));

    // --- SPAWN EGGS ---
    public static final Item RAFEEK_SPAWN_EGG = registerItem("rafeek_spawn_egg",
            new SpawnEggItem(ModEntities.RAFEEK, 0x1A181C, 0xC026E0, new Item.Settings())); // Black with purple spots

    // --- REGISTRATION HELPER ---
    private static Item registerItem(String name, Item item) {
        return Registry.register(Registries.ITEM, Identifier.of(FirstMod.MOD_ID, name), item);
    }

    public static void registerModItems() {
        FirstMod.LOGGER.info("Registering Mod Items for " + FirstMod.MOD_ID);

        // Add to Ingredients Tab
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(fabricItemGroupEntries -> {
            fabricItemGroupEntries.add(BLUE_SAPPHIRE);
            fabricItemGroupEntries.add(RAW_BLUE_SAPPHIRE);
            fabricItemGroupEntries.add(CORRUPTED_SHARD);
            fabricItemGroupEntries.add(CORRUPTED_CORE);
        });

        // Add to Tools Tab
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(fabricItemGroupEntries -> {
            fabricItemGroupEntries.add(CHISEL);
            fabricItemGroupEntries.add(CORRUPTED_EYE);
            fabricItemGroupEntries.add(BLUE_SAPPHIRE_HAMMER);
            fabricItemGroupEntries.add(BLUE_SAPPHIRE_PICKAXE);
            fabricItemGroupEntries.add(BLUE_SAPPHIRE_AXE);
            fabricItemGroupEntries.add(BLUE_SAPPHIRE_SHOVEL);
            fabricItemGroupEntries.add(BLUE_SAPPHIRE_HOE);
        });

        // Add to Combat Tab
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(fabricItemGroupEntries -> {
            fabricItemGroupEntries.add(BLUE_SAPPHIRE_SWORD);
            fabricItemGroupEntries.add(BLUE_SAPPHIRE_AXE);
            fabricItemGroupEntries.add(BLUE_SAPPHIRE_HAMMER);
            // Armor
            fabricItemGroupEntries.add(BLUE_SAPPHIRE_HELMET);
            fabricItemGroupEntries.add(BLUE_SAPPHIRE_CHESTPLATE);
            fabricItemGroupEntries.add(BLUE_SAPPHIRE_LEGGINGS);
            fabricItemGroupEntries.add(BLUE_SAPPHIRE_BOOTS);
            fabricItemGroupEntries.add(SUPER_BOW);
            fabricItemGroupEntries.add(MAGUS_STAFF);
        });

        // Add to Spawn Eggs Tab
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.SPAWN_EGGS).register(fabricItemGroupEntries -> {
            fabricItemGroupEntries.add(RAFEEK_SPAWN_EGG);
        });

        // Add to Functional Blocks Tab
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL).register(fabricItemGroupEntries -> {
            fabricItemGroupEntries.add(ModPaintings.createRafeekPainting());
        });

        // Add to Food Tab
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FOOD_AND_DRINK).register(fabricItemGroupEntries -> {
            fabricItemGroupEntries.add(BEEF_SANDWICH);
        });
    }
}