package net.mohammed.firstmod.world.portal;

import net.fabricmc.fabric.api.object.builder.v1.world.poi.PointOfInterestHelper;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;
import net.minecraft.world.TeleportTarget;
import net.minecraft.world.World;
import net.minecraft.world.poi.PointOfInterest;
import net.minecraft.world.poi.PointOfInterestStorage;
import net.minecraft.world.poi.PointOfInterestType;
import net.mohammed.firstmod.FirstMod;
import net.mohammed.firstmod.block.ModBlocks;
import net.mohammed.firstmod.block.custom.CorruptedPortalBlock;
import net.mohammed.firstmod.world.ModDimensions;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;

// Decides where a portal leads: to an existing portal on the other side, or to a new one
public class PortalTravel {
    private static final int SEARCH_RADIUS = 96;      // How far an existing portal may be
    // How far a new portal may move to find flat ground. Small in the Overworld, because it generates slowly
    private static final int OVERWORLD_RADIUS = 16;
    private static final int CORRUPTED_LANDS_RADIUS = 48;
    private static final int FALLBACK_Y = 80;

    // Lets the game remember where portals are, also in chunks that are not loaded
    private static final PointOfInterestType PORTAL_POI = PointOfInterestHelper.register(
            Identifier.of(FirstMod.MOD_ID, "corrupted_portal"), 0, 1, ModBlocks.CORRUPTED_PORTAL);

    public static void registerPortals() {
        FirstMod.LOGGER.info("Registering Portals for " + FirstMod.MOD_ID);
    }

    @Nullable
    public static TeleportTarget createTarget(ServerWorld from, Entity entity) {
        boolean goingHome = from.getRegistryKey() == ModDimensions.CORRUPTED_LANDS;
        ServerWorld to = from.getServer().getWorld(goingHome ? World.OVERWORLD : ModDimensions.CORRUPTED_LANDS);
        if (to == null) {
            return null;
        }

        BlockPos wanted = to.getWorldBorder().clamp(entity.getX(), entity.getY(), entity.getZ());
        BlockPos portal = findPortal(to, wanted);
        if (portal == null) {
            portal = buildPortal(to, wanted);
        }
        return new TeleportTarget(to, Vec3d.ofBottomCenter(portal), Vec3d.ZERO, entity.getYaw(), entity.getPitch(),
                TeleportTarget.SEND_TRAVEL_THROUGH_PORTAL_PACKET.then(TeleportTarget.ADD_PORTAL_CHUNK_TICKET));
    }

    @Nullable
    private static BlockPos findPortal(ServerWorld world, BlockPos near) {
        PointOfInterestStorage storage = world.getPointOfInterestStorage();
        storage.preloadChunks(world, near, SEARCH_RADIUS);
        return storage.getInSquare(type -> type.value() == PORTAL_POI, near, SEARCH_RADIUS, PointOfInterestStorage.OccupationStatus.ANY)
                .map(PointOfInterest::getPos)
                .filter(pos -> world.getBlockState(pos).isOf(ModBlocks.CORRUPTED_PORTAL))
                // Closest one first, and the lowest block so players stand on the floor
                .min(Comparator.<BlockPos>comparingDouble(pos -> MathHelper.square(pos.getX() - near.getX()) + MathHelper.square(pos.getZ() - near.getZ()))
                        .thenComparingInt(BlockPos::getY))
                .orElse(null);
    }

    // Returns the block where players arrive
    private static BlockPos buildPortal(ServerWorld world, BlockPos near) {
        BlockPos ground = findGround(world, near);
        BlockState bricks = ModBlocks.CORRUPTED_BRICKS.getDefaultState();
        BlockState portal = ModBlocks.CORRUPTED_PORTAL.getDefaultState().with(CorruptedPortalBlock.AXIS, Direction.Axis.X);

        // Make room, and a floor to step onto
        for (int x = -2; x <= 3; x++) {
            for (int z = -2; z <= 2; z++) {
                for (int y = 1; y <= 5; y++) {
                    world.setBlockState(ground.add(x, y, z), Blocks.AIR.getDefaultState());
                }
                BlockPos floor = ground.add(x, 0, z);
                if (!world.getBlockState(floor).isSolidBlock(world, floor)) {
                    world.setBlockState(floor, bricks);
                }
            }
        }
        // The frame is made of bricks, so nobody can farm Blue Sapphire with portals
        for (int x = -1; x <= 2; x++) {
            for (int y = 0; y <= 4; y++) {
                if (x == -1 || x == 2 || y == 0 || y == 4) {
                    world.setBlockState(ground.add(x, y, 0), bricks);
                }
            }
        }
        for (int x = 0; x <= 1; x++) {
            for (int y = 1; y <= 3; y++) {
                world.setBlockState(ground.add(x, y, 0), portal, Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            }
        }
        return ground.up();
    }

    // The closest flat and solid place. Searches in growing squares around the wanted position
    private static BlockPos findGround(ServerWorld world, BlockPos near) {
        int maxRadius = world.getRegistryKey() == ModDimensions.CORRUPTED_LANDS ? CORRUPTED_LANDS_RADIUS : OVERWORLD_RADIUS;
        for (int radius = 0; radius <= maxRadius; radius += 4) {
            for (int x = -radius; x <= radius; x += 4) {
                for (int z = -radius; z <= radius; z += 4) {
                    if (Math.max(Math.abs(x), Math.abs(z)) != radius) {
                        continue; // Already checked in a smaller square
                    }
                    BlockPos ground = getSurface(world, near.getX() + x, near.getZ() + z);
                    if (isGoodGround(world, ground)) {
                        return ground;
                    }
                }
            }
        }
        // Nothing flat: build a small platform on the water or the hill, or in the air over the void
        BlockPos surface = getSurface(world, near.getX(), near.getZ());
        return surface.getY() > world.getBottomY() ? surface : surface.withY(FALLBACK_Y);
    }

    private static BlockPos getSurface(ServerWorld world, int x, int z) {
        world.getChunk(x >> 4, z >> 4); // Generates the chunk if nobody was there before
        return new BlockPos(x, world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z) - 1, z);
    }

    private static boolean isGoodGround(ServerWorld world, BlockPos ground) {
        for (int x = -1; x <= 2; x++) {
            for (int z = -1; z <= 1; z++) {
                BlockPos pos = getSurface(world, ground.getX() + x, ground.getZ() + z);
                BlockState state = world.getBlockState(pos);
                // Not on trees and not inside the arena
                if (pos.getY() <= world.getBottomY() || Math.abs(pos.getY() - ground.getY()) > 1
                        || !state.isSolidBlock(world, pos) || state.isIn(BlockTags.LOGS) || state.isOf(ModBlocks.CORRUPTED_BRICKS)) {
                    return false;
                }
            }
        }
        return true;
    }
}
