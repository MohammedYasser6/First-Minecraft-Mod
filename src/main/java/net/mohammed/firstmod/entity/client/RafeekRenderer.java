package net.mohammed.firstmod.entity.client;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.feature.EyesFeatureRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.mohammed.firstmod.FirstMod;
import net.mohammed.firstmod.entity.custom.RafeekEntity;

public class RafeekRenderer extends MobEntityRenderer<RafeekEntity, RafeekModel> {
    private static final Identifier TEXTURE = Identifier.of(FirstMod.MOD_ID, "textures/entity/rafeek/rafeek.png");
    // Only the pixels that shine in the dark: eyes, core, cracks and staff crystal
    private static final RenderLayer GLOW = RenderLayer.getEyes(
            Identifier.of(FirstMod.MOD_ID, "textures/entity/rafeek/rafeek_glow.png"));

    // The model is player sized, this makes him a giant.
    // If you change it, also change the hitbox in ModEntities.
    private static final float SCALE = 1.9F;

    public RafeekRenderer(EntityRendererFactory.Context context) {
        super(context, new RafeekModel(context.getPart(RafeekModel.LAYER)), 1.0F);
        addFeature(new EyesFeatureRenderer<>(this) {
            @Override
            public RenderLayer getEyesTexture() {
                return GLOW;
            }
        });
        addFeature(new RafeekShieldFeature(this));
    }

    @Override
    public Identifier getTexture(RafeekEntity entity) {
        return TEXTURE;
    }

    @Override
    protected void scale(RafeekEntity entity, MatrixStack matrices, float tickDelta) {
        matrices.scale(SCALE, SCALE, SCALE);
    }
}
