package net.mohammed.firstmod.block;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.*;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;
import net.mohammed.firstmod.FirstMod;
import net.mohammed.firstmod.block.custom.BlueSapphireLampBlock;
import net.mohammed.firstmod.block.custom.CorruptedPortalBlock;
import net.mohammed.firstmod.block.custom.ShardPedestalBlock;
import net.mohammed.firstmod.block.custom.SummoningSealBlock;

public class ModBlocks {

    // --- BASE BLOCKS ---
    public static final Block BLUE_SAPPHIRE_BLOCK = registerBlock("blue_sapphire_block",
            new Block(AbstractBlock.Settings.create()
                    .strength(4f)
                    .requiresTool()
                    .sounds(BlockSoundGroup.AMETHYST_BLOCK)
                    .luminance(state -> 10) // Glows
                    .slipperiness(0.98f)    // Slippery
            ));

    public static final Block RAW_BLUE_SAPPHIRE_BLOCK = registerBlock("raw_blue_sapphire_block",
            new Block(AbstractBlock.Settings.create()
                    .strength(4f)
                    .requiresTool()
                    .sounds(BlockSoundGroup.STONE)
            ));

    public static final Block BLUE_SAPPHIRE_ORE = registerBlock("blue_sapphire_ore",
            new Block(AbstractBlock.Settings.create()
                    .strength(3f)
                    .requiresTool()
                    .sounds(BlockSoundGroup.STONE)
            ));

    public static final Block BLUE_SAPPHIRE_DEEPSLATE_ORE = registerBlock("blue_sapphire_deepslate_ore",
            new Block(AbstractBlock.Settings.create()
                    .strength(4.5f, 3f)
                    .requiresTool()
                    .sounds(BlockSoundGroup.DEEPSLATE)
            ));

    // --- NEW BUILDING BLOCKS ---

    public static final Block BLUE_SAPPHIRE_STAIRS = registerBlock("blue_sapphire_stairs",
            new StairsBlock(BLUE_SAPPHIRE_BLOCK.getDefaultState(),
                    AbstractBlock.Settings.copy(BLUE_SAPPHIRE_BLOCK)));

    public static final Block BLUE_SAPPHIRE_SLAB = registerBlock("blue_sapphire_slab",
            new SlabBlock(AbstractBlock.Settings.copy(BLUE_SAPPHIRE_BLOCK)));

    // --- NEW REDSTONE & INTERACTIVE BLOCKS ---

    public static final Block BLUE_SAPPHIRE_BUTTON = registerBlock("blue_sapphire_button",
            new ButtonBlock(BlockSetType.IRON, 10, AbstractBlock.Settings.copy(BLUE_SAPPHIRE_BLOCK)));

    public static final Block BLUE_SAPPHIRE_PRESSURE_PLATE = registerBlock("blue_sapphire_pressure_plate",
            new PressurePlateBlock(BlockSetType.IRON, AbstractBlock.Settings.copy(BLUE_SAPPHIRE_BLOCK)));

    // --- FENCES & WALLS ---

    public static final Block BLUE_SAPPHIRE_FENCE = registerBlock("blue_sapphire_fence",
            new FenceBlock(AbstractBlock.Settings.copy(BLUE_SAPPHIRE_BLOCK)));

    public static final Block BLUE_SAPPHIRE_FENCE_GATE = registerBlock("blue_sapphire_fence_gate",
            new FenceGateBlock(WoodType.ACACIA, AbstractBlock.Settings.copy(BLUE_SAPPHIRE_BLOCK)));

    public static final Block BLUE_SAPPHIRE_WALL = registerBlock("blue_sapphire_wall",
            new WallBlock(AbstractBlock.Settings.copy(BLUE_SAPPHIRE_BLOCK)));

    // --- DOORS & TRAPDOORS ---
    // Note: doors/trapdoors need nonOpaque() so you can see through parts of them if they aren't solid rectangles

    public static final Block BLUE_SAPPHIRE_DOOR = registerBlock("blue_sapphire_door",
            new DoorBlock(BlockSetType.IRON, AbstractBlock.Settings.copy(BLUE_SAPPHIRE_BLOCK).nonOpaque()));

    public static final Block BLUE_SAPPHIRE_TRAPDOOR = registerBlock("blue_sapphire_trapdoor",
            new TrapdoorBlock(BlockSetType.IRON, AbstractBlock.Settings.copy(BLUE_SAPPHIRE_BLOCK).nonOpaque()));

    // --- LAMP ---
    public static final Block BLUE_SAPPHIRE_LAMP = registerBlock("blue_sapphire_lamp",
            new BlueSapphireLampBlock(AbstractBlock.Settings.create()
                    .strength(1f).requiresTool().luminance(state -> state.get(BlueSapphireLampBlock.CLICKED) ? 15 : 0)));

    // --- CORRUPTED LANDS ---
    public static final Block CORRUPTED_STONE = registerBlock("corrupted_stone",
            new Block(AbstractBlock.Settings.create().strength(1.5f, 6f).requiresTool().sounds(BlockSoundGroup.DEEPSLATE)));

    public static final Block CORRUPTED_SOIL = registerBlock("corrupted_soil",
            new Block(AbstractBlock.Settings.create().strength(0.6f).sounds(BlockSoundGroup.SOUL_SOIL)));

    public static final Block CRACKED_CORRUPTED_STONE = registerBlock("cracked_corrupted_stone",
            new Block(AbstractBlock.Settings.create().strength(1.5f, 6f).requiresTool().sounds(BlockSoundGroup.DEEPSLATE)
                    .luminance(state -> 7).allowsSpawning(Blocks::never)));

    // The arena is built with these: no monsters spawn on them, and explosions can't break them
    public static final Block CORRUPTED_BRICKS = registerBlock("corrupted_bricks",
            new Block(AbstractBlock.Settings.create().strength(3f, 1200f).requiresTool().sounds(BlockSoundGroup.DEEPSLATE_BRICKS)
                    .allowsSpawning(Blocks::never)));

    public static final Block CORRUPTED_CRYSTAL = registerBlock("corrupted_crystal",
            new Block(AbstractBlock.Settings.create().strength(1.5f).requiresTool().sounds(BlockSoundGroup.AMETHYST_BLOCK)
                    .luminance(state -> 11).allowsSpawning(Blocks::never)));

    public static final Block CORRUPTED_LOG = registerBlock("corrupted_log",
            new PillarBlock(AbstractBlock.Settings.create().strength(2f).sounds(BlockSoundGroup.NETHER_STEM)));

    // -1 = can't be broken in survival
    public static final Block SHARD_PEDESTAL = registerBlock("shard_pedestal",
            new ShardPedestalBlock(AbstractBlock.Settings.create().strength(-1f, 3600000f).dropsNothing().nonOpaque()
                    .sounds(BlockSoundGroup.DEEPSLATE_BRICKS).luminance(state -> state.get(ShardPedestalBlock.FILLED) ? 12 : 3)));

    public static final Block SUMMONING_SEAL = registerBlock("summoning_seal",
            new SummoningSealBlock(AbstractBlock.Settings.create().strength(-1f, 3600000f).dropsNothing()
                    .sounds(BlockSoundGroup.DEEPSLATE_BRICKS).allowsSpawning(Blocks::never)
                    .luminance(state -> state.get(SummoningSealBlock.STAGE) > 0 ? 15 : 8)));

    // Has no item: it only appears inside a portal frame
    public static final Block CORRUPTED_PORTAL = Registry.register(Registries.BLOCK, Identifier.of(FirstMod.MOD_ID, "corrupted_portal"),
            new CorruptedPortalBlock(AbstractBlock.Settings.create().strength(-1f).noCollision().dropsNothing()
                    .sounds(BlockSoundGroup.GLASS).luminance(state -> 11).pistonBehavior(PistonBehavior.BLOCK)));

    // --- REGISTRATION ---

    private static Block registerBlock(String name, Block block) {
        registerBlocksItem(name, block);
        return Registry.register(Registries.BLOCK, Identifier.of(FirstMod.MOD_ID, name), block);
    }

    private static void registerBlocksItem(String name, Block block) {
        Registry.register(Registries.ITEM, Identifier.of(FirstMod.MOD_ID, name),
                new BlockItem(block, new Item.Settings()));
    }

    public static void registerModBlocks() {
        FirstMod.LOGGER.info("Registering Mod Blocks for my first mod " + FirstMod.MOD_ID);
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.BUILDING_BLOCKS).register(fabricItemGroupEntries -> {
            fabricItemGroupEntries.add(ModBlocks.BLUE_SAPPHIRE_BLOCK);
            fabricItemGroupEntries.add(ModBlocks.RAW_BLUE_SAPPHIRE_BLOCK);
            fabricItemGroupEntries.add(ModBlocks.BLUE_SAPPHIRE_DEEPSLATE_ORE);
            fabricItemGroupEntries.add(ModBlocks.BLUE_SAPPHIRE_ORE);

            // Add new items to creative tab
            fabricItemGroupEntries.add(ModBlocks.BLUE_SAPPHIRE_STAIRS);
            fabricItemGroupEntries.add(ModBlocks.BLUE_SAPPHIRE_SLAB);
            fabricItemGroupEntries.add(ModBlocks.BLUE_SAPPHIRE_BUTTON);
            fabricItemGroupEntries.add(ModBlocks.BLUE_SAPPHIRE_PRESSURE_PLATE);
            fabricItemGroupEntries.add(ModBlocks.BLUE_SAPPHIRE_FENCE);
            fabricItemGroupEntries.add(ModBlocks.BLUE_SAPPHIRE_FENCE_GATE);
            fabricItemGroupEntries.add(ModBlocks.BLUE_SAPPHIRE_WALL);
            fabricItemGroupEntries.add(ModBlocks.BLUE_SAPPHIRE_DOOR);
            fabricItemGroupEntries.add(ModBlocks.BLUE_SAPPHIRE_TRAPDOOR);

            fabricItemGroupEntries.add(ModBlocks.BLUE_SAPPHIRE_LAMP);
        });
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.NATURAL).register(fabricItemGroupEntries -> {
            fabricItemGroupEntries.add(ModBlocks.CORRUPTED_SOIL);
            fabricItemGroupEntries.add(ModBlocks.CORRUPTED_STONE);
            fabricItemGroupEntries.add(ModBlocks.CRACKED_CORRUPTED_STONE);
            fabricItemGroupEntries.add(ModBlocks.CORRUPTED_BRICKS);
            fabricItemGroupEntries.add(ModBlocks.CORRUPTED_CRYSTAL);
            fabricItemGroupEntries.add(ModBlocks.CORRUPTED_LOG);
            fabricItemGroupEntries.add(ModBlocks.SHARD_PEDESTAL);
            fabricItemGroupEntries.add(ModBlocks.SUMMONING_SEAL);
        });
    }
}