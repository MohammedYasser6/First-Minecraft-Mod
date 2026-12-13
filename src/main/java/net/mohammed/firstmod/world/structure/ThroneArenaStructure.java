package net.mohammed.firstmod.world.structure;

import com.mojang.serialization.MapCodec;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.gen.structure.Structure;
import net.minecraft.world.gen.structure.StructureType;

import java.util.Optional;

// The arena floats at a fixed height, so it never needs to look for ground
public class ThroneArenaStructure extends Structure {
    public static final MapCodec<ThroneArenaStructure> CODEC = createCodec(ThroneArenaStructure::new);
    private static final int FLOOR_Y = 90;

    public ThroneArenaStructure(Config config) {
        super(config);
    }

    @Override
    protected Optional<StructurePosition> getStructurePosition(Context context) {
        BlockPos center = context.chunkPos().getCenterAtY(FLOOR_Y);
        return Optional.of(new StructurePosition(center, collector -> collector.addPiece(new ThroneArenaPiece(center))));
    }

    @Override
    public StructureType<?> getType() {
        return ModStructures.THRONE_ARENA;
    }
}
