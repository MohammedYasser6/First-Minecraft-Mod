package net.mohammed.firstmod.entity.client;

import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.mohammed.firstmod.FirstMod;
import net.mohammed.firstmod.entity.custom.RafeekEntity;

// The purple energy around him in phase 3, like the Wither's shield. It fades in while he floats up
public class RafeekShieldFeature extends FeatureRenderer<RafeekEntity, RafeekModel> {
    private static final Identifier TEXTURE = Identifier.of(FirstMod.MOD_ID, "textures/entity/rafeek/rafeek_shield.png");
    private static final float SIZE = 1.12F;

    public RafeekShieldFeature(FeatureRendererContext<RafeekEntity, RafeekModel> context) {
        super(context);
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, RafeekEntity entity,
                       float limbAngle, float limbDistance, float tickDelta, float animationProgress, float headYaw, float headPitch) {
        float strength = entity.getFloatPose(tickDelta);
        if (strength <= 0) {
            return;
        }

        float scroll = animationProgress * 0.01F % 1.0F;
        // This layer adds its color to the picture, so a darker color is also more see-through
        int color = 0xFF000000 | (int) (170 * strength) << 16 | (int) (170 * strength) << 8 | (int) (170 * strength);

        matrices.push();
        matrices.translate(0, 0.5F, 0); // Grow from his chest, not from his feet
        matrices.scale(SIZE, SIZE, SIZE);
        matrices.translate(0, -0.5F, 0);
        this.getContextModel().render(matrices, vertexConsumers.getBuffer(RenderLayer.getEnergySwirl(TEXTURE, scroll, scroll)),
                light, OverlayTexture.DEFAULT_UV, color);
        matrices.pop();
    }
}
