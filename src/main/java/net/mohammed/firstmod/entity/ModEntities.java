package net.mohammed.firstmod.entity;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.mohammed.firstmod.FirstMod;
import net.mohammed.firstmod.entity.custom.BoulderEntity;
import net.mohammed.firstmod.entity.custom.MagusBoltEntity;
import net.mohammed.firstmod.entity.custom.MagusCrystalEntity;
import net.mohammed.firstmod.entity.custom.RafeekEntity;

public class ModEntities {
    public static final EntityType<RafeekEntity> RAFEEK = Registry.register(Registries.ENTITY_TYPE,
            Identifier.of(FirstMod.MOD_ID, "rafeek"),
            EntityType.Builder.create(RafeekEntity::new, SpawnGroup.MONSTER)
                    .dimensions(1.8F, 4.0F) // A player is 0.6 x 1.8
                    .eyeHeight(3.25F)
                    .makeFireImmune()
                    .maxTrackingRange(10)
                    .build("rafeek"));

    public static final EntityType<MagusBoltEntity> MAGUS_BOLT = Registry.register(Registries.ENTITY_TYPE,
            Identifier.of(FirstMod.MOD_ID, "magus_bolt"),
            EntityType.Builder.<MagusBoltEntity>create(MagusBoltEntity::new, SpawnGroup.MISC)
                    .dimensions(0.6F, 0.6F)
                    .maxTrackingRange(6)
                    .trackingTickInterval(1) // It turns a lot, so send its position every tick
                    .build("magus_bolt"));

    public static final EntityType<BoulderEntity> BOULDER = Registry.register(Registries.ENTITY_TYPE,
            Identifier.of(FirstMod.MOD_ID, "boulder"),
            EntityType.Builder.<BoulderEntity>create(BoulderEntity::new, SpawnGroup.MISC)
                    .dimensions(1.1F, 1.1F)
                    .maxTrackingRange(6)
                    .trackingTickInterval(2)
                    .build("boulder"));

    public static final EntityType<MagusCrystalEntity> MAGUS_CRYSTAL = Registry.register(Registries.ENTITY_TYPE,
            Identifier.of(FirstMod.MOD_ID, "magus_crystal"),
            EntityType.Builder.<MagusCrystalEntity>create(MagusCrystalEntity::new, SpawnGroup.MISC)
                    .dimensions(1.4F, 2.2F)
                    .maxTrackingRange(6)
                    .makeFireImmune()
                    .build("magus_crystal"));

    public static void registerModEntities() {
        FirstMod.LOGGER.info("Registering Mod Entities for " + FirstMod.MOD_ID);
        FabricDefaultAttributeRegistry.register(RAFEEK, RafeekEntity.createRafeekAttributes());
    }
}
