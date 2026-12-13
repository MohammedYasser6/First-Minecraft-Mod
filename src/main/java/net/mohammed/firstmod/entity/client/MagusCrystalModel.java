package net.mohammed.firstmod.entity.client;

import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.util.Identifier;
import net.mohammed.firstmod.FirstMod;

// A floating crystal with a stone base. Magus Bolts only use the crystal part
public class MagusCrystalModel {
    public static final EntityModelLayer LAYER =
            new EntityModelLayer(Identifier.of(FirstMod.MOD_ID, "magus_crystal"), "main");
    public static final Identifier TEXTURE =
            Identifier.of(FirstMod.MOD_ID, "textures/entity/magus_crystal.png");

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData root = modelData.getRoot();

        root.addChild("crystal", ModelPartBuilder.create()
                .uv(0, 18).cuboid(-3.0F, -8.0F, -3.0F, 6.0F, 16.0F, 6.0F)
                .uv(24, 18).cuboid(-2.0F, -11.0F, -2.0F, 4.0F, 22.0F, 4.0F)
                .uv(40, 18).cuboid(-1.0F, -13.0F, -1.0F, 2.0F, 26.0F, 2.0F),
                ModelTransform.NONE);

        ModelPartData base = root.addChild("base", ModelPartBuilder.create()
                .uv(0, 0).cuboid(-6.0F, -3.0F, -6.0F, 12.0F, 3.0F, 12.0F),
                ModelTransform.NONE);
        for (int i = 0; i < 4; i++) {
            // Four stone claws around the crystal
            base.addChild("claw_" + i, ModelPartBuilder.create()
                    .uv(48, 0).cuboid(-1.5F, -9.0F, -7.0F, 3.0F, 7.0F, 2.0F),
                    ModelTransform.rotation(0.0F, (float) Math.PI / 2 * i, 0.0F));
        }
        return TexturedModelData.of(modelData, 64, 64);
    }
}
