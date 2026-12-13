package net.mohammed.firstmod.world.structure;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.structure.StructurePieceType;
import net.minecraft.util.Identifier;
import net.minecraft.world.gen.structure.StructureType;
import net.mohammed.firstmod.FirstMod;

public class ModStructures {
    public static final StructureType<ThroneArenaStructure> THRONE_ARENA = Registry.register(Registries.STRUCTURE_TYPE,
            Identifier.of(FirstMod.MOD_ID, "throne_arena"), () -> ThroneArenaStructure.CODEC);

    public static final StructurePieceType THRONE_ARENA_PIECE = Registry.register(Registries.STRUCTURE_PIECE,
            Identifier.of(FirstMod.MOD_ID, "throne_arena"), (StructurePieceType.Simple) ThroneArenaPiece::new);

    public static void registerModStructures() {
        FirstMod.LOGGER.info("Registering Structures for " + FirstMod.MOD_ID);
    }
}
