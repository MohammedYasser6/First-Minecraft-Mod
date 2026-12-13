package net.mohammed.firstmod.world;

import net.minecraft.registry.Registerable;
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
    }
}
