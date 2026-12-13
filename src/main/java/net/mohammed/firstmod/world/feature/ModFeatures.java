package net.mohammed.firstmod.world.feature;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.mohammed.firstmod.FirstMod;

// Things that grow in the Corrupted Lands. How often they appear is set in ModPlacedFeatures
public class ModFeatures {
    public static final Feature<DefaultFeatureConfig> SPIRE = register("spire", new SpireFeature());
    public static final Feature<DefaultFeatureConfig> CRYSTAL_SPIKE = register("crystal_spike", new CrystalSpikeFeature());
    public static final Feature<DefaultFeatureConfig> DEAD_TREE = register("dead_tree", new DeadTreeFeature());

    private static Feature<DefaultFeatureConfig> register(String name, Feature<DefaultFeatureConfig> feature) {
        return Registry.register(Registries.FEATURE, Identifier.of(FirstMod.MOD_ID, name), feature);
    }

    public static void registerModFeatures() {
        FirstMod.LOGGER.info("Registering Features for " + FirstMod.MOD_ID);
    }
}
