package net.mohammed.firstmod.world;

import net.minecraft.registry.Registerable;
import net.minecraft.world.Heightmap;
import net.minecraft.world.gen.placementmodifier.HeightmapPlacementModifier;
import net.minecraft.world.gen.placementmodifier.PlacementModifier;
import net.minecraft.world.gen.placementmodifier.RarityFilterPlacementModifier;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.world.gen.YOffset;
import net.minecraft.world.gen.feature.PlacedFeature;
import net.minecraft.world.gen.placementmodifier.BiomePlacementModifier;
import net.minecraft.world.gen.placementmodifier.CountPlacementModifier;
import net.minecraft.world.gen.placementmodifier.HeightRangePlacementModifier;
import net.minecraft.world.gen.placementmodifier.SquarePlacementModifier;
import net.mohammed.firstmod.FirstMod;

import java.util.List;

// WHERE it generates: how often and at what height
public class ModPlacedFeatures {
    private static final int VEINS_PER_CHUNK = 5;
    private static final int MIN_Y = -48;
    private static final int MAX_Y = 48;

    public static final RegistryKey<PlacedFeature> BLUE_SAPPHIRE_ORE_PLACED_KEY =
            RegistryKey.of(RegistryKeys.PLACED_FEATURE, Identifier.of(FirstMod.MOD_ID, "blue_sapphire_ore_placed"));

    public static final RegistryKey<PlacedFeature> SPIRE_PLACED_KEY = key("spire");
    public static final RegistryKey<PlacedFeature> CRYSTAL_SPIKE_PLACED_KEY = key("crystal_spike");
    public static final RegistryKey<PlacedFeature> DEAD_TREE_PLACED_KEY = key("dead_tree");
    public static final RegistryKey<PlacedFeature> LAVA_FALL_PLACED_KEY = key("lava_fall");

    private static RegistryKey<PlacedFeature> key(String name) {
        return RegistryKey.of(RegistryKeys.PLACED_FEATURE, Identifier.of(FirstMod.MOD_ID, name));
    }

    public static void bootstrap(Registerable<PlacedFeature> context) {
        var configuredFeatures = context.getRegistryLookup(RegistryKeys.CONFIGURED_FEATURE);

        context.register(BLUE_SAPPHIRE_ORE_PLACED_KEY, new PlacedFeature(
                configuredFeatures.getOrThrow(ModConfiguredFeatures.BLUE_SAPPHIRE_ORE_KEY),
                List.of(
                        CountPlacementModifier.of(VEINS_PER_CHUNK),
                        SquarePlacementModifier.of(), // Random X/Z inside the chunk
                        // Trapezoid = most common in the middle (Y 0), rarer towards both ends
                        HeightRangePlacementModifier.trapezoid(YOffset.fixed(MIN_Y), YOffset.fixed(MAX_Y)),
                        BiomePlacementModifier.of())));

        // --- CORRUPTED LANDS (added to the biome in worldgen/biome/corrupted_lands.json) ---
        // A rarity of 5 means: one try in every 5 chunks. Spires also need a big and flat island
        context.register(SPIRE_PLACED_KEY, new PlacedFeature(
                configuredFeatures.getOrThrow(ModConfiguredFeatures.SPIRE_KEY), onSurface(RarityFilterPlacementModifier.of(5))));
        context.register(CRYSTAL_SPIKE_PLACED_KEY, new PlacedFeature(
                configuredFeatures.getOrThrow(ModConfiguredFeatures.CRYSTAL_SPIKE_KEY), onSurface(RarityFilterPlacementModifier.of(5))));
        context.register(DEAD_TREE_PLACED_KEY, new PlacedFeature(
                configuredFeatures.getOrThrow(ModConfiguredFeatures.DEAD_TREE_KEY), onSurface(RarityFilterPlacementModifier.of(2))));
        context.register(LAVA_FALL_PLACED_KEY, new PlacedFeature(
                configuredFeatures.getOrThrow(ModConfiguredFeatures.LAVA_FALL_KEY), List.of(
                        CountPlacementModifier.of(80), // Most tries fail: the place must be exactly on a cliff
                        SquarePlacementModifier.of(),
                        HeightRangePlacementModifier.uniform(YOffset.fixed(50), YOffset.fixed(105)),
                        BiomePlacementModifier.of())));
    }

    private static List<PlacementModifier> onSurface(PlacementModifier howOften) {
        return List.of(howOften, SquarePlacementModifier.of(),
                HeightmapPlacementModifier.of(Heightmap.Type.WORLD_SURFACE_WG), BiomePlacementModifier.of());
    }
}
