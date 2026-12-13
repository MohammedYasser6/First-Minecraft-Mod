package net.mohammed.firstmod.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.data.server.recipe.RecipeExporter;
import net.minecraft.data.server.recipe.ShapedRecipeJsonBuilder;
import net.minecraft.data.server.recipe.ShapelessRecipeJsonBuilder;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.Items;
import net.minecraft.recipe.book.RecipeCategory;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.recipe.Ingredient;
import net.mohammed.firstmod.block.ModBlocks;
import net.mohammed.firstmod.item.ModItems;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ModRecipeProvider extends FabricRecipeProvider {
    public ModRecipeProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    public void generate(RecipeExporter exporter) {
        // --- SMELTING & BLASTING ---
        List<ItemConvertible> BLUE_SAPPHIRE_SMELTABLES = List.of(ModItems.RAW_BLUE_SAPPHIRE, ModBlocks.BLUE_SAPPHIRE_ORE, ModBlocks.BLUE_SAPPHIRE_DEEPSLATE_ORE);

        offerSmelting(exporter, BLUE_SAPPHIRE_SMELTABLES, RecipeCategory.MISC, ModItems.BLUE_SAPPHIRE, 0.25f, 200, "blue_sapphire");
        offerBlasting(exporter, BLUE_SAPPHIRE_SMELTABLES, RecipeCategory.MISC, ModItems.BLUE_SAPPHIRE, 0.25f, 100, "blue_sapphire");

        // --- COMPACTING ---
        offerReversibleCompactingRecipes(exporter, RecipeCategory.MISC, ModItems.RAW_BLUE_SAPPHIRE, RecipeCategory.BUILDING_BLOCKS, ModBlocks.RAW_BLUE_SAPPHIRE_BLOCK);
        offerReversibleCompactingRecipes(exporter, RecipeCategory.MISC, ModItems.BLUE_SAPPHIRE, RecipeCategory.BUILDING_BLOCKS, ModBlocks.BLUE_SAPPHIRE_BLOCK);

        // --- CUSTOM ITEMS ---

        // Chisel
        ShapedRecipeJsonBuilder.create(RecipeCategory.TOOLS, ModItems.CHISEL)
                .pattern(" S ")
                .pattern(" I ")
                .pattern(" T ")
                .input('S', ModItems.BLUE_SAPPHIRE)
                .input('I', Items.IRON_INGOT)
                .input('T', Items.STICK)
                .criterion(hasItem(ModItems.BLUE_SAPPHIRE), conditionsFromItem(ModItems.BLUE_SAPPHIRE))
                .offerTo(exporter);

        // Corrupted Eye (opens the portal to the Corrupted Lands)
        ShapelessRecipeJsonBuilder.create(RecipeCategory.TOOLS, ModItems.CORRUPTED_EYE)
                .input(Items.ENDER_EYE)
                .input(ModItems.BLUE_SAPPHIRE)
                .input(Items.AMETHYST_SHARD)
                .criterion(hasItem(Items.ENDER_EYE), conditionsFromItem(Items.ENDER_EYE))
                .offerTo(exporter);

        // Corrupted Bricks
        ShapedRecipeJsonBuilder.create(RecipeCategory.BUILDING_BLOCKS, ModBlocks.CORRUPTED_BRICKS, 4)
                .pattern("SS")
                .pattern("SS")
                .input('S', ModBlocks.CORRUPTED_STONE)
                .criterion(hasItem(ModBlocks.CORRUPTED_STONE), conditionsFromItem(ModBlocks.CORRUPTED_STONE))
                .offerTo(exporter);

        // Magus Staff (the core drops from Rafeek)
        ShapedRecipeJsonBuilder.create(RecipeCategory.COMBAT, ModItems.MAGUS_STAFF)
                .pattern("ACA")
                .pattern("GBG")
                .pattern(" B ")
                .input('C', ModItems.CORRUPTED_CORE)
                .input('A', Items.AMETHYST_SHARD)
                .input('G', Items.GOLD_INGOT)
                .input('B', Items.BLAZE_ROD)
                .criterion(hasItem(ModItems.CORRUPTED_CORE), conditionsFromItem(ModItems.CORRUPTED_CORE))
                .offerTo(exporter);

        // Beef Sandwich
        ShapedRecipeJsonBuilder.create(RecipeCategory.FOOD, ModItems.BEEF_SANDWICH)
                .pattern(" B ")
                .pattern(" M ")
                .pattern(" B ")
                .input('B', Items.BREAD)
                .input('M', Items.COOKED_BEEF)
                .criterion(hasItem(Items.COOKED_BEEF), conditionsFromItem(Items.COOKED_BEEF))
                .offerTo(exporter);

        // --- BUILDING BLOCKS ---

        ShapelessRecipeJsonBuilder.create(RecipeCategory.REDSTONE, ModBlocks.BLUE_SAPPHIRE_BUTTON)
                .input(ModBlocks.BLUE_SAPPHIRE_BLOCK)
                .criterion(hasItem(ModBlocks.BLUE_SAPPHIRE_BLOCK), conditionsFromItem(ModBlocks.BLUE_SAPPHIRE_BLOCK))
                .offerTo(exporter);

        offerPressurePlateRecipe(exporter, ModBlocks.BLUE_SAPPHIRE_PRESSURE_PLATE, ModBlocks.BLUE_SAPPHIRE_BLOCK);
        createFenceRecipe(ModBlocks.BLUE_SAPPHIRE_FENCE, Ingredient.ofItems(ModBlocks.BLUE_SAPPHIRE_BLOCK))
                .criterion(hasItem(ModBlocks.BLUE_SAPPHIRE_BLOCK), conditionsFromItem(ModBlocks.BLUE_SAPPHIRE_BLOCK))
                .offerTo(exporter);
        createFenceGateRecipe(ModBlocks.BLUE_SAPPHIRE_FENCE_GATE, Ingredient.ofItems(ModBlocks.BLUE_SAPPHIRE_BLOCK))
                .criterion(hasItem(ModBlocks.BLUE_SAPPHIRE_BLOCK), conditionsFromItem(ModBlocks.BLUE_SAPPHIRE_BLOCK))
                .offerTo(exporter);
        offerWallRecipe(exporter, RecipeCategory.DECORATIONS, ModBlocks.BLUE_SAPPHIRE_WALL, ModBlocks.BLUE_SAPPHIRE_BLOCK);
        createDoorRecipe(ModBlocks.BLUE_SAPPHIRE_DOOR, Ingredient.ofItems(ModBlocks.BLUE_SAPPHIRE_BLOCK))
                .criterion(hasItem(ModBlocks.BLUE_SAPPHIRE_BLOCK), conditionsFromItem(ModBlocks.BLUE_SAPPHIRE_BLOCK))
                .offerTo(exporter);
        createTrapdoorRecipe(ModBlocks.BLUE_SAPPHIRE_TRAPDOOR, Ingredient.ofItems(ModBlocks.BLUE_SAPPHIRE_BLOCK))
                .criterion(hasItem(ModBlocks.BLUE_SAPPHIRE_BLOCK), conditionsFromItem(ModBlocks.BLUE_SAPPHIRE_BLOCK))
                .offerTo(exporter);
        createStairsRecipe(ModBlocks.BLUE_SAPPHIRE_STAIRS, Ingredient.ofItems(ModBlocks.BLUE_SAPPHIRE_BLOCK))
                .criterion(hasItem(ModBlocks.BLUE_SAPPHIRE_BLOCK), conditionsFromItem(ModBlocks.BLUE_SAPPHIRE_BLOCK))
                .offerTo(exporter);
        offerSlabRecipe(exporter, RecipeCategory.BUILDING_BLOCKS, ModBlocks.BLUE_SAPPHIRE_SLAB, ModBlocks.BLUE_SAPPHIRE_BLOCK);

        // Lamp
        ShapedRecipeJsonBuilder.create(RecipeCategory.REDSTONE, ModBlocks.BLUE_SAPPHIRE_LAMP)
                .pattern("SSS")
                .pattern("SRS")
                .pattern("SSS")
                .input('S', ModItems.BLUE_SAPPHIRE)
                .input('R', Items.REDSTONE)
                .criterion(hasItem(ModItems.BLUE_SAPPHIRE), conditionsFromItem(ModItems.BLUE_SAPPHIRE))
                .offerTo(exporter);

        // --- BLUE SAPPHIRE TOOLS ---

        // Pickaxe
        ShapedRecipeJsonBuilder.create(RecipeCategory.TOOLS, ModItems.BLUE_SAPPHIRE_PICKAXE)
                .pattern("SSS")
                .pattern(" T ")
                .pattern(" T ")
                .input('S', ModItems.BLUE_SAPPHIRE)
                .input('T', Items.STICK)
                .criterion(hasItem(ModItems.BLUE_SAPPHIRE), conditionsFromItem(ModItems.BLUE_SAPPHIRE))
                .offerTo(exporter);

        // Sword
        ShapedRecipeJsonBuilder.create(RecipeCategory.COMBAT, ModItems.BLUE_SAPPHIRE_SWORD)
                .pattern(" S ")
                .pattern(" S ")
                .pattern(" T ")
                .input('S', ModItems.BLUE_SAPPHIRE)
                .input('T', Items.STICK)
                .criterion(hasItem(ModItems.BLUE_SAPPHIRE), conditionsFromItem(ModItems.BLUE_SAPPHIRE))
                .offerTo(exporter);

        // Axe
        ShapedRecipeJsonBuilder.create(RecipeCategory.TOOLS, ModItems.BLUE_SAPPHIRE_AXE)
                .pattern("SS ")
                .pattern("ST ")
                .pattern(" T ")
                .input('S', ModItems.BLUE_SAPPHIRE)
                .input('T', Items.STICK)
                .criterion(hasItem(ModItems.BLUE_SAPPHIRE), conditionsFromItem(ModItems.BLUE_SAPPHIRE))
                .offerTo(exporter);

        // Shovel
        ShapedRecipeJsonBuilder.create(RecipeCategory.TOOLS, ModItems.BLUE_SAPPHIRE_SHOVEL)
                .pattern(" S ")
                .pattern(" T ")
                .pattern(" T ")
                .input('S', ModItems.BLUE_SAPPHIRE)
                .input('T', Items.STICK)
                .criterion(hasItem(ModItems.BLUE_SAPPHIRE), conditionsFromItem(ModItems.BLUE_SAPPHIRE))
                .offerTo(exporter);

        // Hoe
        ShapedRecipeJsonBuilder.create(RecipeCategory.TOOLS, ModItems.BLUE_SAPPHIRE_HOE)
                .pattern("SS ")
                .pattern(" T ")
                .pattern(" T ")
                .input('S', ModItems.BLUE_SAPPHIRE)
                .input('T', Items.STICK)
                .criterion(hasItem(ModItems.BLUE_SAPPHIRE), conditionsFromItem(ModItems.BLUE_SAPPHIRE))
                .offerTo(exporter);

        // Hammer
        ShapedRecipeJsonBuilder.create(RecipeCategory.TOOLS, ModItems.BLUE_SAPPHIRE_HAMMER)
                .pattern("SSS")
                .pattern("STS")
                .pattern(" T ")
                .input('S', ModItems.BLUE_SAPPHIRE)
                .input('T', Items.STICK)
                .criterion(hasItem(ModItems.BLUE_SAPPHIRE), conditionsFromItem(ModItems.BLUE_SAPPHIRE))
                .offerTo(exporter);

        // --- BLUE SAPPHIRE ARMOR ---

        // Helmet
        ShapedRecipeJsonBuilder.create(RecipeCategory.COMBAT, ModItems.BLUE_SAPPHIRE_HELMET)
                .pattern("SSS")
                .pattern("S S")
                .input('S', ModItems.BLUE_SAPPHIRE)
                .criterion(hasItem(ModItems.BLUE_SAPPHIRE), conditionsFromItem(ModItems.BLUE_SAPPHIRE))
                .offerTo(exporter);

        // Chestplate
        ShapedRecipeJsonBuilder.create(RecipeCategory.COMBAT, ModItems.BLUE_SAPPHIRE_CHESTPLATE)
                .pattern("S S")
                .pattern("SSS")
                .pattern("SSS")
                .input('S', ModItems.BLUE_SAPPHIRE)
                .criterion(hasItem(ModItems.BLUE_SAPPHIRE), conditionsFromItem(ModItems.BLUE_SAPPHIRE))
                .offerTo(exporter);

        // Leggings
        ShapedRecipeJsonBuilder.create(RecipeCategory.COMBAT, ModItems.BLUE_SAPPHIRE_LEGGINGS)
                .pattern("SSS")
                .pattern("S S")
                .pattern("S S")
                .input('S', ModItems.BLUE_SAPPHIRE)
                .criterion(hasItem(ModItems.BLUE_SAPPHIRE), conditionsFromItem(ModItems.BLUE_SAPPHIRE))
                .offerTo(exporter);

        // Boots
        ShapedRecipeJsonBuilder.create(RecipeCategory.COMBAT, ModItems.BLUE_SAPPHIRE_BOOTS)
                .pattern("S S")
                .pattern("S S")
                .input('S', ModItems.BLUE_SAPPHIRE)
                .criterion(hasItem(ModItems.BLUE_SAPPHIRE), conditionsFromItem(ModItems.BLUE_SAPPHIRE))
                .offerTo(exporter);
        ShapedRecipeJsonBuilder.create(RecipeCategory.COMBAT, ModItems.SUPER_BOW)
                .pattern(" SN")
                .pattern("S B")
                .pattern(" SN")
                .input('S', Items.STRING)
                .input('B', ModItems.BLUE_SAPPHIRE)
                .input('N', Items.STICK)
                .criterion(hasItem(ModItems.BLUE_SAPPHIRE), conditionsFromItem(ModItems.BLUE_SAPPHIRE))
                .offerTo(exporter);

    }
}