package net.mohammed.firstmod.world;

import net.minecraft.block.Block;
import net.minecraft.fluid.Fluids;
import net.minecraft.registry.entry.RegistryEntryList;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.SpringFeatureConfig;
import net.mohammed.firstmod.world.feature.ModFeatures;
import net.minecraft.registry.Registerable;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.structure.rule.TagMatchRuleTest;
import net.minecraft.util.Identifier;
import net.minecraft.world.gen.feature.ConfiguredFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.OreFeatureConfig;
import net.mohammed.firstmod.FirstMod;
import net.mohammed.firstmod.block.ModBlocks;

import java.util.List;

// WHAT generates: the shape and blocks of a vein
public class ModConfiguredFeatures {
    private static final int VEIN_SIZE = 6; // Iron is 9, Diamond is 4-12

    public static final RegistryKey<ConfiguredFeature<?, ?>> BLUE_SAPPHIRE_ORE_KEY =
            RegistryKey.of(RegistryKeys.CONFIGURED_FEATURE, Identifier.of(FirstMod.MOD_ID, "blue_sapphire_ore"));

    public static final RegistryKey<ConfiguredFeature<?, ?>> SPIRE_KEY = key("spire");
    public static final RegistryKey<ConfiguredFeature<?, ?>> CRYSTAL_SPIKE_KEY = key("crystal_spike");
    public static final RegistryKey<ConfiguredFeature<?, ?>> DEAD_TREE_KEY = key("dead_tree");
    public static final RegistryKey<ConfiguredFeature<?, ?>> LAVA_FALL_KEY = key("lava_fall");

    private static RegistryKey<ConfiguredFeature<?, ?>> key(String name) {
        return RegistryKey.of(RegistryKeys.CONFIGURED_FEATURE, Identifier.of(FirstMod.MOD_ID, name));
    }

    public static void bootstrap(Registerable<ConfiguredFeature<?, ?>> context) {
        // Stone becomes the normal ore, deepslate becomes the deepslate ore
        List<OreFeatureConfig.Target> targets = List.of(
                OreFeatureConfig.createTarget(new TagMatchRuleTest(BlockTags.STONE_ORE_REPLACEABLES),
                        ModBlocks.BLUE_SAPPHIRE_ORE.getDefaultState()),
                OreFeatureConfig.createTarget(new TagMatchRuleTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES),
                        ModBlocks.BLUE_SAPPHIRE_DEEPSLATE_ORE.getDefaultState()));

        context.register(BLUE_SAPPHIRE_ORE_KEY,
                new ConfiguredFeature<>(Feature.ORE, new OreFeatureConfig(targets, VEIN_SIZE)));

        // --- CORRUPTED LANDS ---
        context.register(SPIRE_KEY, new ConfiguredFeature<>(ModFeatures.SPIRE, DefaultFeatureConfig.INSTANCE));
        context.register(CRYSTAL_SPIKE_KEY, new ConfiguredFeature<>(ModFeatures.CRYSTAL_SPIKE, DefaultFeatureConfig.INSTANCE));
        context.register(DEAD_TREE_KEY, new ConfiguredFeature<>(ModFeatures.DEAD_TREE, DefaultFeatureConfig.INSTANCE));
        // Lava that flows out of a rock wall: stone on 4 sides, open on 1 side
        context.register(LAVA_FALL_KEY, new ConfiguredFeature<>(Feature.SPRING_FEATURE, new SpringFeatureConfig(
                Fluids.LAVA.getDefaultState(), true, 4, 1,
                RegistryEntryList.of(Block::getRegistryEntry, ModBlocks.CORRUPTED_STONE, ModBlocks.CORRUPTED_SOIL))));
    }
}
