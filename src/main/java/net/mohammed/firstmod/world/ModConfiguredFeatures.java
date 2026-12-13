package net.mohammed.firstmod.world;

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

    public static void bootstrap(Registerable<ConfiguredFeature<?, ?>> context) {
        // Stone becomes the normal ore, deepslate becomes the deepslate ore
        List<OreFeatureConfig.Target> targets = List.of(
                OreFeatureConfig.createTarget(new TagMatchRuleTest(BlockTags.STONE_ORE_REPLACEABLES),
                        ModBlocks.BLUE_SAPPHIRE_ORE.getDefaultState()),
                OreFeatureConfig.createTarget(new TagMatchRuleTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES),
                        ModBlocks.BLUE_SAPPHIRE_DEEPSLATE_ORE.getDefaultState()));

        context.register(BLUE_SAPPHIRE_ORE_KEY,
                new ConfiguredFeature<>(Feature.ORE, new OreFeatureConfig(targets, VEIN_SIZE)));
    }
}
