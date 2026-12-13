package net.mohammed.firstmod.entity.client;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import net.mohammed.firstmod.entity.custom.BoulderEntity;

// Three tilted blocks stuck together look like one rough rock
public class BoulderRenderer extends EntityRenderer<BoulderEntity> {
    private static final BlockState[] BLOCKS = {
            Blocks.BLACKSTONE.getDefaultState(), Blocks.DEEPSLATE.getDefaultState(), Blocks.COBBLED_DEEPSLATE.getDefaultState()
    };

    private final BlockRenderManager blockRenderer;

    public BoulderRenderer(EntityRendererFactory.Context context) {
        super(context);
        this.blockRenderer = context.getBlockRenderManager();
        this.shadowRadius = 0.6F;
    }

    @Override
    public void render(BoulderEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        matrices.push();
        matrices.translate(0, entity.getHeight() / 2, 0);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees((entity.age + tickDelta) * 18)); // Tumbles while flying
        for (BlockState block : BLOCKS) {
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(35));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(40));
            matrices.push();
            matrices.scale(1.05F, 1.05F, 1.05F);
            matrices.translate(-0.5F, -0.5F, -0.5F);
            this.blockRenderer.renderBlockAsEntity(block, matrices, vertexConsumers, light, OverlayTexture.DEFAULT_UV);
            matrices.pop();
        }
        matrices.pop();
        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
    }

    @Override
    public Identifier getTexture(BoulderEntity entity) {
        return PlayerScreenHandler.BLOCK_ATLAS_TEXTURE;
    }
}
