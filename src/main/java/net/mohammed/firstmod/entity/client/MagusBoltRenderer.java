package net.mohammed.firstmod.entity.client;

import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import net.mohammed.firstmod.entity.custom.MagusBoltEntity;

// A small glowing crystal that points where it flies
public class MagusBoltRenderer extends EntityRenderer<MagusBoltEntity> {
    private static final float SCALE = 0.55F;

    private final ModelPart crystal;

    public MagusBoltRenderer(EntityRendererFactory.Context context) {
        super(context);
        this.crystal = context.getPart(MagusCrystalModel.LAYER).getChild("crystal");
    }

    @Override
    public void render(MagusBoltEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        Vec3d direction = entity.getVelocity();
        float flyYaw = (float) MathHelper.atan2(direction.x, direction.z);
        float flyPitch = (float) MathHelper.atan2(direction.y, direction.horizontalLength());

        matrices.push();
        matrices.translate(0, entity.getHeight() / 2, 0);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotation(flyYaw));
        matrices.multiply(RotationAxis.POSITIVE_X.rotation(MathHelper.HALF_PI - flyPitch));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotation((entity.age + tickDelta) * 0.4F));
        matrices.scale(SCALE, SCALE, SCALE);
        this.crystal.render(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(MagusCrystalModel.TEXTURE)),
                LightmapTextureManager.MAX_LIGHT_COORDINATE, OverlayTexture.DEFAULT_UV);
        matrices.pop();
        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
    }

    @Override
    public Identifier getTexture(MagusBoltEntity entity) {
        return MagusCrystalModel.TEXTURE;
    }
}
