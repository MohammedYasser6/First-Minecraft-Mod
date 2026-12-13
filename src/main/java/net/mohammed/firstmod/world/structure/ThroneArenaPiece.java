package net.mohammed.firstmod.world.structure;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.decoration.painting.PaintingEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.structure.StructureContext;
import net.minecraft.structure.StructurePiece;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.mohammed.firstmod.block.ModBlocks;
import net.mohammed.firstmod.block.custom.SummoningSealBlock;
import net.mohammed.firstmod.painting.ModPaintings;

// Builds the whole arena. All positions are counted from the seal in the middle of the floor:
// x = east, y = up (0 is the floor itself), z = south. The throne stands in the north.
public class ThroneArenaPiece extends StructurePiece {
    private static final int ISLAND_RADIUS = 29;
    private static final double WALL_RADIUS = 24;
    private static final int ISLAND_DEPTH = 24;
    private static final int CLEAR_HEIGHT = 32; // Nothing hangs over the arena

    private final BlockPos center;

    // Only valid while one chunk is being built
    private StructureWorldAccess world;
    private BlockBox chunkBox;

    public ThroneArenaPiece(BlockPos center) {
        super(ModStructures.THRONE_ARENA_PIECE, 0, createBounds(center));
        this.center = center;
    }

    public ThroneArenaPiece(NbtCompound nbt) {
        super(ModStructures.THRONE_ARENA_PIECE, nbt);
        this.center = new BlockPos(nbt.getInt("CenterX"), nbt.getInt("CenterY"), nbt.getInt("CenterZ"));
    }

    private static BlockBox createBounds(BlockPos center) {
        return new BlockBox(center.getX() - ISLAND_RADIUS, center.getY() - ISLAND_DEPTH - 2, center.getZ() - ISLAND_RADIUS,
                center.getX() + ISLAND_RADIUS, center.getY() + CLEAR_HEIGHT, center.getZ() + ISLAND_RADIUS);
    }

    @Override
    protected void writeNbt(StructureContext context, NbtCompound nbt) {
        nbt.putInt("CenterX", this.center.getX());
        nbt.putInt("CenterY", this.center.getY());
        nbt.putInt("CenterZ", this.center.getZ());
    }

    // The game calls this once for every chunk the arena touches. "place" ignores blocks outside of that chunk
    @Override
    public void generate(StructureWorldAccess world, StructureAccessor accessor, ChunkGenerator generator, Random chunkRandom,
                         BlockBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
        this.world = world;
        this.chunkBox = chunkBox;
        // Every chunk must roll the same numbers, or walls and pillars would not fit together
        Random random = Random.create(this.center.asLong());

        buildIsland();
        buildGates();
        buildPillars(random);
        buildRimCrystals(random);
        buildThrone();
        for (BlockPos pedestal : SummoningSealBlock.getPedestals(BlockPos.ORIGIN)) {
            place(pedestal.getX(), pedestal.getY(), pedestal.getZ(), ModBlocks.SHARD_PEDESTAL.getDefaultState());
        }
        place(0, 0, 0, ModBlocks.SUMMONING_SEAL.getDefaultState());
        hangPainting();
    }

    private void buildIsland() {
        for (int x = -ISLAND_RADIUS; x <= ISLAND_RADIUS; x++) {
            for (int z = -ISLAND_RADIUS; z <= ISLAND_RADIUS; z++) {
                double distance = Math.hypot(x, z);
                if (distance > ISLAND_RADIUS || !isInChunk(x, z)) {
                    continue;
                }
                Random random = Random.create(this.center.asLong() + x * 341873128712L + z * 132897987541L);
                for (int y = 1; y <= CLEAR_HEIGHT; y++) {
                    place(x, y, z, Blocks.AIR.getDefaultState());
                }
                place(x, 0, z, pickFloor(x, z, distance, random));
                // Round like a bowl, with a rough underside
                double curve = Math.pow(1 - Math.pow(distance / (ISLAND_RADIUS + 0.5), 2), 0.7);
                int depth = (int) (curve * ISLAND_DEPTH) + random.nextInt(3);
                for (int y = 1; y <= depth; y++) {
                    boolean cracked = random.nextInt(14) == 0;
                    place(x, -y, z, (cracked ? ModBlocks.CRACKED_CORRUPTED_STONE : ModBlocks.CORRUPTED_STONE).getDefaultState());
                }
                buildWall(x, z, distance);
            }
        }
    }

    private static BlockState pickFloor(int x, int z, double distance, Random random) {
        if (distance > WALL_RADIUS + 0.7) {
            return ModBlocks.CORRUPTED_STONE.getDefaultState();
        }
        // Two glowing rings, and glowing lines from the seal to the pedestals
        boolean ring = Math.abs(distance - 5) < 0.5 || Math.abs(distance - 16) < 0.5;
        boolean line = Math.abs(x) == Math.abs(z) && distance > 5 && distance < 16;
        if (ring || line) {
            return ModBlocks.CRACKED_CORRUPTED_STONE.getDefaultState();
        }
        // Old and damaged: some bricks are missing
        boolean missing = random.nextInt(8) == 0;
        return (missing ? ModBlocks.CORRUPTED_STONE : ModBlocks.CORRUPTED_BRICKS).getDefaultState();
    }

    // Keeps fighters from being pushed into the void
    private void buildWall(int x, int z, double distance) {
        if (Math.abs(distance - WALL_RADIUS) > 0.7 || isGate(x, z)) {
            return;
        }
        double angle = Math.toDegrees(Math.atan2(z, x)) + 180;
        int height = (int) (angle / 5) % 2 == 0 ? 4 : 3;
        for (int y = 1; y <= height; y++) {
            place(x, y, z, ModBlocks.CORRUPTED_BRICKS.getDefaultState());
        }
    }

    // Openings in the east, south and west. The throne is in the north
    private static boolean isGate(int x, int z) {
        return Math.abs(x) <= 2 && z > 0 || Math.abs(z) <= 2;
    }

    private void buildGates() {
        int radius = (int) WALL_RADIUS;
        for (int side = -3; side <= 3; side += 6) {
            buildGatePost(side, radius);
            buildGatePost(radius, side);
            buildGatePost(-radius, side);
        }
    }

    private void buildGatePost(int x, int z) {
        for (int y = 1; y <= 6; y++) {
            place(x, y, z, ModBlocks.CORRUPTED_BRICKS.getDefaultState());
        }
        place(x, 7, z, ModBlocks.CORRUPTED_CRYSTAL.getDefaultState());
    }

    // Eight broken pillars, all with a different height
    private void buildPillars(Random random) {
        for (int i = 0; i < 8; i++) {
            double angle = Math.toRadians(22.5 + 45 * i);
            int pillarX = (int) Math.round(Math.cos(angle) * 20);
            int pillarZ = (int) Math.round(Math.sin(angle) * 20);
            int height = 4 + random.nextInt(8);
            for (int x = -1; x <= 1; x++) {
                for (int z = -1; z <= 1; z++) {
                    boolean corner = x != 0 && z != 0;
                    boolean middle = x == 0 && z == 0;
                    int top = middle ? height : height - random.nextInt(4);
                    for (int y = 1; y <= top; y++) {
                        boolean base = y == 1 || !corner;
                        if (base) {
                            place(pillarX + x, y, pillarZ + z, (y % 4 == 3
                                    ? ModBlocks.CRACKED_CORRUPTED_STONE : ModBlocks.CORRUPTED_BRICKS).getDefaultState());
                        }
                    }
                    if (middle) {
                        place(pillarX, top + 1, pillarZ, ModBlocks.CORRUPTED_CRYSTAL.getDefaultState()); // Lights up the arena
                    }
                }
            }
        }
    }

    private void buildRimCrystals(Random random) {
        for (int i = 0; i < 12; i++) {
            double angle = Math.toRadians(15 + 30 * i);
            int x = (int) Math.round(Math.cos(angle) * 26.5);
            int z = (int) Math.round(Math.sin(angle) * 26.5);
            int height = 4 + random.nextInt(6);
            for (int y = 0; y <= height; y++) {
                place(x, y, z, ModBlocks.CORRUPTED_CRYSTAL.getDefaultState());
                if (y < height / 2) {
                    for (Direction side : Direction.Type.HORIZONTAL) {
                        place(x + side.getOffsetX(), y, z + side.getOffsetZ(), ModBlocks.CORRUPTED_CRYSTAL.getDefaultState());
                    }
                }
            }
        }
    }

    private void buildThrone() {
        BlockState bricks = ModBlocks.CORRUPTED_BRICKS.getDefaultState();
        BlockState crystal = ModBlocks.CORRUPTED_CRYSTAL.getDefaultState();

        fill(-4, 1, -22, 4, 1, -15, bricks); // Wide step
        fill(-3, 2, -22, 3, 2, -17, bricks); // Small step
        // The wall behind the throne, highest in the middle
        for (int x = -4; x <= 4; x++) {
            fill(x, 1, -22, x, 14 - Math.abs(x), -22, bricks);
        }
        fill(0, 15, -22, 0, 17, -22, crystal);
        for (int side = -1; side <= 1; side += 2) {
            fill(side * 4, 11, -22, side * 4, 12, -22, crystal);
            fill(side * 2, 12, -22, side * 2, 14, -22, crystal);
            fill(side * 2, 3, -20, side * 2, 4, -18, bricks);                          // Arm rests
            place(side * 2, 5, -18, crystal);
            fill(side * 4, 2, -16, side * 4, 4, -16, bricks);                          // Torch posts
            place(side * 4, 5, -16, crystal);
        }
        fill(-1, 3, -20, 1, 3, -18, bricks);                                            // Seat
        fill(-1, 4, -20, 1, 6, -20, ModBlocks.CRACKED_CORRUPTED_STONE.getDefaultState()); // Back
    }

    private void hangPainting() {
        // On the wall above the throne, looking south into the arena
        BlockPos pos = this.center.add(0, 9, -21);
        if (!this.chunkBox.contains(pos)) {
            return;
        }
        this.world.getRegistryManager().get(RegistryKeys.PAINTING_VARIANT).getEntry(ModPaintings.RAFEEK).ifPresent(variant ->
                this.world.spawnEntity(new PaintingEntity(this.world.toServerWorld(), pos, Direction.SOUTH, variant)));
    }

    private void fill(int x1, int y1, int z1, int x2, int y2, int z2, BlockState state) {
        for (BlockPos pos : BlockPos.iterate(x1, y1, z1, x2, y2, z2)) {
            place(pos.getX(), pos.getY(), pos.getZ(), state);
        }
    }

    private boolean isInChunk(int x, int z) {
        return this.chunkBox.contains(this.center.add(x, 0, z));
    }

    private void place(int x, int y, int z, BlockState state) {
        BlockPos pos = this.center.add(x, y, z);
        if (this.chunkBox.contains(pos) && this.world.getBlockState(pos) != state) {
            this.world.setBlockState(pos, state, 2);
        }
    }
}
