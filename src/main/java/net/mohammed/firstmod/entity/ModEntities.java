package net.mohammed.firstmod.entity;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.mohammed.firstmod.FirstMod;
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

    public static void registerModEntities() {
        FirstMod.LOGGER.info("Registering Mod Entities for " + FirstMod.MOD_ID);
        FabricDefaultAttributeRegistry.register(RAFEEK, RafeekEntity.createRafeekAttributes());
    }
}
