package net.mohammed.firstmod;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.mohammed.firstmod.block.ModBlocks;
import net.mohammed.firstmod.client.CorruptedLandsSky;
import net.mohammed.firstmod.entity.ModEntities;
import net.mohammed.firstmod.entity.client.BoulderRenderer;
import net.mohammed.firstmod.entity.client.MagusBoltRenderer;
import net.mohammed.firstmod.entity.client.MagusCrystalModel;
import net.mohammed.firstmod.entity.client.MagusCrystalRenderer;
import net.mohammed.firstmod.entity.client.RafeekModel;
import net.mohammed.firstmod.entity.client.RafeekRenderer;
import net.mohammed.firstmod.effect.ModEffects;
import net.mohammed.firstmod.util.ModModelPredicates;

public class FirstModClient implements ClientModInitializer {

    // Make sure your image exists at this path!
    private static final Identifier SAPPHIRE_OVERLAY = Identifier.of("firstmod", "textures/misc/sapphire_overlay.png");

    @Override
    public void onInitializeClient() {
        // Only register the bow animation here.
        // We removed the HudRenderCallback because the Mixin handles it now.
        ModModelPredicates.registerModelPredicates();

        // Boss model and renderer
        EntityModelLayerRegistry.registerModelLayer(RafeekModel.LAYER, RafeekModel::getTexturedModelData);
        EntityRendererRegistry.register(ModEntities.RAFEEK, RafeekRenderer::new);

        // Things he uses in the fight
        EntityModelLayerRegistry.registerModelLayer(MagusCrystalModel.LAYER, MagusCrystalModel::getTexturedModelData);
        EntityRendererRegistry.register(ModEntities.MAGUS_CRYSTAL, MagusCrystalRenderer::new);
        EntityRendererRegistry.register(ModEntities.MAGUS_BOLT, MagusBoltRenderer::new);
        EntityRendererRegistry.register(ModEntities.BOULDER, BoulderRenderer::new);

        // The windows in the door and trapdoor are see-through
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutout(), ModBlocks.BLUE_SAPPHIRE_DOOR, ModBlocks.BLUE_SAPPHIRE_TRAPDOOR);

        // The Corrupted Lands
        CorruptedLandsSky.register();
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.CORRUPTED_PORTAL, RenderLayer.getTranslucent());
    }

    // Must be 'public static' so the Mixin can call it
    public static void renderSapphireOverlay(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();

        // Check if player has the effect
        if (client.player != null && client.player.hasStatusEffect(Registries.STATUS_EFFECT.getEntry(ModEffects.SAPPHIRE_CRYSTAL))) {

            int width = client.getWindow().getScaledWidth();
            int height = client.getWindow().getScaledHeight();

            // --- RENDER SETUP ---
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            context.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

            // --- DRAW IMAGE ---
            context.drawTexture(
                    SAPPHIRE_OVERLAY,
                    0, 0,          // x, y
                    0, 0,          // u, v
                    width, height, // draw size
                    width, height  // texture size
            );

            // --- CLEANUP ---
            RenderSystem.disableBlend();
            context.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }
}