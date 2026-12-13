package net.mohammed.firstmod.world;

import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import net.mohammed.firstmod.FirstMod;

// The dimension itself is made of JSON files in resources/data/firstmod:
//   dimension/corrupted_lands.json                   which generator and biome it uses
//   dimension_type/corrupted_lands.json              light, height, time of day
//   worldgen/noise_settings/corrupted_lands.json     shape of the floating islands
//   worldgen/biome/corrupted_lands.json              fog, sounds, mobs and what grows there
public class ModDimensions {
    public static final Identifier CORRUPTED_LANDS_ID = Identifier.of(FirstMod.MOD_ID, "corrupted_lands");
    public static final RegistryKey<World> CORRUPTED_LANDS = RegistryKey.of(RegistryKeys.WORLD, CORRUPTED_LANDS_ID);
}
