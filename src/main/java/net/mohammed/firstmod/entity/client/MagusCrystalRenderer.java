package net.mohammed.firstmod.entity.client;

import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.mohammed.firstmod.entity.custom.MagusCrystalEntity;

public class MagusCrystalRenderer extends EntityRenderer<MagusCrystalEntity> {
    private final ModelPart crystal;
    private final ModelPart base;

    public MagusCrystalRenderer(EntityRendererFactory.Context context) {
        super(context);
        ModelPart root = context.getPart(MagusCrystalModel.LAYER);
        this.crystal = root.getChild("crystal");
        this.base = root.getChild("base");
        this.shadowRadius = 0.6F;
    }

    @Override
    public void render(MagusCrystalEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        float time = entity.age + tickDelta;
        this.crystal.yaw = time * 0.08F;
        this.crystal.pivotY = -19.0F + MathHelper.sin(time * 0.1F) * 1.5F;

        matrices.push();
        matrices.scale(-1.1F, -1.1F, 1.1F); // Models are stored upside down
        VertexConsumer vertices = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(MagusCrystalModel.TEXTURE));
        this.base.render(matrices, vertices, light, OverlayTexture.DEFAULT_UV);
        this.crystal.render(matrices, vertices, LightmapTextureManager.MAX_LIGHT_COORDINATE, OverlayTexture.DEFAULT_UV);
        matrices.pop();
        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
    }

    @Override
    public Identifier getTexture(MagusCrystalEntity entity) {
        return MagusCrystalModel.TEXTURE;
    }
}
