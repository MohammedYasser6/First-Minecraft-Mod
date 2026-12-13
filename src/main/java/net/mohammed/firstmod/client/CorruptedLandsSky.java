package net.mohammed.firstmod.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.DimensionRenderingRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.DimensionEffects;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.mohammed.firstmod.FirstMod;
import net.mohammed.firstmod.world.ModDimensions;
import org.joml.Matrix4f;

// The purple storm sky: a big cube with clouds around the player, plus lightning far away
public class CorruptedLandsSky {
    private static final Identifier SKY = Identifier.of(FirstMod.MOD_ID, "textures/environment/corrupted_sky.png");
    private static final Identifier LIGHTNING = Identifier.of(FirstMod.MOD_ID, "textures/environment/corrupted_lightning.png");

    private static final float SIZE = 100.0F;
    private static final int STRIKE_EVERY = 70;      // Ticks between two chances for lightning
    private static final float STRIKE_CHANCE = 0.7F;
    private static final float STRIKE_LENGTH = 12.0F; // Ticks
    private static final int BOLT_PICTURES = 4;

    // Where a point of a picture lies on the cube. right and down go from -1 to 1.
    // The order is the same as in the texture: 3 pictures on the first row, 3 on the second
    private interface Face {
        Vec3d point(float right, float down);
    }

    private static final Face[] FACES = {
            (right, down) -> new Vec3d(right, -down, -1),  // North
            (right, down) -> new Vec3d(1, -down, right),   // East
            (right, down) -> new Vec3d(-right, -down, 1),  // South
            (right, down) -> new Vec3d(-1, -down, -right), // West
            (right, down) -> new Vec3d(right, 1, -down),   // Up
            (right, down) -> new Vec3d(right, -1, -down)   // Down
    };

    public static void register() {
        DimensionRenderingRegistry.registerDimensionEffects(ModDimensions.CORRUPTED_LANDS_ID, new Effects());
        DimensionRenderingRegistry.registerSkyRenderer(ModDimensions.CORRUPTED_LANDS, CorruptedLandsSky::render);
        DimensionRenderingRegistry.registerCloudRenderer(ModDimensions.CORRUPTED_LANDS, context -> {}); // No white clouds
    }

    private static void render(WorldRenderContext context) {
        float time = context.world().getTime() % 1_000_000 + context.tickCounter().getTickDelta(false);
        // Every strike has its own number, which always gives the same place and picture
        Random strike = Random.create((long) (time / STRIKE_EVERY) * 7919L + 13);
        float age = time % STRIKE_EVERY - strike.nextInt(STRIKE_EVERY - (int) STRIKE_LENGTH);
        boolean active = strike.nextFloat() < STRIKE_CHANCE && age >= 0 && age < STRIKE_LENGTH;
        // Fades out while it flickers
        float power = active ? (1 - age / STRIKE_LENGTH) * (0.65F + 0.35F * MathHelper.cos(age * 2.2F)) : 0;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);

        drawCube(context.positionMatrix(), 0.8F + 0.2F * power);
        if (active) {
            RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA,
                    GlStateManager.DstFactor.ONE);
            drawCube(context.positionMatrix(), 0.45F * power); // The flash makes the whole sky brighter
            drawBolt(context.positionMatrix(), strike, power);
        }

        RenderSystem.defaultBlendFunc();
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
    }

    private static void drawCube(Matrix4f matrix, float brightness) {
        RenderSystem.setShaderTexture(0, SKY);
        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        for (int i = 0; i < FACES.length; i++) {
            for (int corner = 0; corner < 4; corner++) {
                float right = corner == 1 || corner == 2 ? 1 : -1;
                float down = corner >= 2 ? 1 : -1;
                Vec3d pos = FACES[i].point(right, down).multiply(SIZE);
                // 0.998: stay just inside the picture, so no line shows between two faces
                float u = (i % 3 + 0.5F + right * 0.5F * 0.998F) / 3.0F;
                float v = (i / 3 + 0.5F + down * 0.5F * 0.998F) / 2.0F;
                buffer.vertex(matrix, (float) pos.x, (float) pos.y, (float) pos.z).texture(u, v).color(brightness, brightness, brightness, 1.0F);
            }
        }
        BufferRenderer.drawWithGlobalProgram(buffer.end());
    }

    private static void drawBolt(Matrix4f matrix, Random strike, float power) {
        float angle = strike.nextFloat() * MathHelper.TAU;
        int picture = strike.nextInt(BOLT_PICTURES);
        float top = 45 + strike.nextFloat() * 25;
        float width = 16 + strike.nextFloat() * 8;

        RenderSystem.setShaderTexture(0, LIGHTNING);
        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        float sin = MathHelper.sin(angle);
        float cos = MathHelper.cos(angle);
        for (int corner = 0; corner < 4; corner++) {
            int right = corner == 1 || corner == 2 ? 1 : 0;
            int down = corner >= 2 ? 1 : 0;
            float side = (right - 0.5F) * 2 * width;
            buffer.vertex(matrix, cos * 90 - sin * side, down == 1 ? -15 : top, sin * 90 + cos * side)
                    .texture((picture + right) / (float) BOLT_PICTURES, down).color(1.0F, 1.0F, 1.0F, power);
        }
        BufferRenderer.drawWithGlobalProgram(buffer.end());
    }

    private static class Effects extends DimensionEffects {
        public Effects() {
            super(Float.NaN, false, SkyType.NONE, false, false); // NaN = no clouds
        }

        @Override
        public Vec3d adjustFogColor(Vec3d color, float sunHeight) {
            return color; // The biome fog color, never darker at night
        }

        @Override
        public boolean useThickFog(int cameraX, int cameraY) {
            return false;
        }
    }
}
