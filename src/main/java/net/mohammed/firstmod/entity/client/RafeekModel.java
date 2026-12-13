package net.mohammed.firstmod.entity.client;

import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.mohammed.firstmod.FirstMod;
import net.mohammed.firstmod.entity.custom.RafeekEntity;

import java.util.List;

public class RafeekModel extends SinglePartEntityModel<RafeekEntity> {
    public static final EntityModelLayer LAYER =
            new EntityModelLayer(Identifier.of(FirstMod.MOD_ID, "rafeek"), "main");

    private static final float DEGREES = MathHelper.RADIANS_PER_DEGREE;

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart core;
    private final ModelPart cape;
    private final ModelPart rightCoat;
    private final ModelPart leftCoat;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;
    private final ModelPart staff;
    private final ModelPart staffCrystal;
    private final ModelPart staffShards;
    private final List<ModelPart> armor; // Everything that breaks off in phase 2

    public RafeekModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = body.getChild("head");
        this.core = body.getChild("core");
        this.cape = body.getChild("cape");
        this.rightCoat = body.getChild("right_coat");
        this.leftCoat = body.getChild("left_coat");
        this.rightArm = body.getChild("right_arm");
        this.leftArm = body.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
        this.staff = rightArm.getChild("staff");
        this.staffCrystal = staff.getChild("staff_crystal");
        this.staffShards = staff.getChild("staff_shards");
        this.armor = List.of(
                body.getChild("armor_chest"),
                rightArm.getChild("armor_right_arm"),
                leftArm.getChild("armor_left_arm"),
                rightLeg.getChild("armor_right_leg"),
                leftLeg.getChild("armor_left_leg"));
    }

    @Override
    public ModelPart getPart() {
        return root;
    }

    @Override
    public void setAngles(RafeekEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        root.traverse().forEach(ModelPart::resetTransform);
        staff.visible = entity.hasStaff();
        armor.forEach(piece -> piece.visible = entity.isArmored());

        // --- LOOKING ---
        head.yaw = headYaw * DEGREES;
        head.pitch = headPitch * DEGREES;

        // --- WALKING (slow, heavy steps) ---
        float stride = Math.min(limbDistance, 1.0F);
        float step = MathHelper.cos(limbAngle * 0.45F) * stride;
        rightLeg.pitch = step * 0.9F;
        leftLeg.pitch = -step * 0.9F;
        rightCoat.pitch += Math.min(0.0F, rightLeg.pitch) * 0.6F;
        leftCoat.pitch += Math.min(0.0F, leftLeg.pitch) * 0.6F;
        leftArm.pitch += step * 0.7F;
        cape.pitch += stride * 0.35F;

        // --- IDLE (breathing, pulsing core) ---
        float breath = MathHelper.sin(animationProgress * 0.06F);
        rightArm.roll += 0.03F + breath * 0.03F;
        leftArm.roll -= 0.03F + breath * 0.03F;
        cape.pitch += 0.03F + breath * 0.03F;
        float pulse = 1.0F + MathHelper.sin(animationProgress * 0.12F) * 0.06F;
        core.xScale = core.yScale = pulse;

        // --- STAFF ---
        if (entity.hasStaff()) {
            // Hold the arm forward and turn the staff back by the same amount, so it stays upright
            rightArm.pitch = -35.0F * DEGREES;
            staff.pitch = 35.0F * DEGREES;
            staffCrystal.yaw = animationProgress * 0.05F;
            staffCrystal.pivotY += MathHelper.sin(animationProgress * 0.1F) * 0.4F;
            staffShards.yaw = -animationProgress * 0.12F;
        } else {
            rightArm.pitch -= step * 0.7F;
        }

        // --- FLOATING BEHIND HIS SHIELD ---
        float tickDelta = animationProgress - entity.age;
        float floating = entity.getFloatPose(tickDelta);
        rightLeg.pitch += 0.45F * floating;
        leftLeg.pitch += 0.20F * floating;
        leftArm.roll -= 0.9F * floating;
        rightArm.roll += 0.35F * floating;
        cape.pitch += (0.35F + MathHelper.sin(animationProgress * 0.15F) * 0.12F) * floating;

        // --- STUNNED (down on his knees) ---
        float kneeling = entity.getKneelPose(tickDelta);
        root.pivotY += 8.0F * kneeling;
        rightLeg.pitch += 1.35F * kneeling;
        leftLeg.pitch += 1.35F * kneeling;
        rightCoat.pitch += 0.9F * kneeling;
        leftCoat.pitch += 0.9F * kneeling;
        cape.pitch += 0.5F * kneeling;
        body.pitch += 0.45F * kneeling;
        head.pitch = MathHelper.lerp(kneeling, head.pitch, 0.6F + breath * 0.05F);
        leftArm.pitch -= 0.5F * kneeling;

        // --- ACTIONS (added on top of the pose above) ---
        updateAnimation(entity.attackAnimation,
                entity.hasStaff() ? RafeekAnimations.STAFF_STRIKE : RafeekAnimations.FIST_SLAM, animationProgress);
        updateAnimation(entity.drawStaffAnimation, RafeekAnimations.DRAW_STAFF, animationProgress);
        updateAnimation(entity.powerAnimation, RafeekAnimations.forPower(entity.getAnimatedPower()), animationProgress);
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData root = modelData.getRoot();

        ModelPartData body = root.addChild("body", ModelPartBuilder.create()
                .uv(32, 0).cuboid(-6.0F, -12.0F, -3.0F, 12.0F, 12.0F, 6.0F)
                .uv(24, 59).cuboid(-6.5F, -12.3F, -3.5F, 13.0F, 3.0F, 7.0F)
                .uv(104, 30).cuboid(-6.3F, -10.0F, -3.8F, 3.0F, 11.0F, 1.0F)
                .uv(112, 30).cuboid(3.3F, -10.0F, -3.8F, 3.0F, 11.0F, 1.0F)
                .uv(100, 97).cuboid(-1.5F, -0.8F, -3.4F, 3.0F, 4.0F, 1.0F),
                ModelTransform.pivot(0.0F, 12.0F, 0.0F));
        body.addChild("core", ModelPartBuilder.create()
                .uv(12, 97).cuboid(-2.0F, -2.0F, -1.0F, 4.0F, 4.0F, 2.0F),
                ModelTransform.of(0.0F, -6.4F, -3.0F, 0.0F, 0.0F, 0.785F));
        body.addChild("core_frame", ModelPartBuilder.create()
                .uv(4, 109).cuboid(-0.5F, -3.9F, -0.6F, 1.0F, 1.0F, 1.0F)
                .uv(8, 109).cuboid(-0.5F, 2.9F, -0.6F, 1.0F, 1.0F, 1.0F)
                .uv(12, 109).cuboid(-3.9F, -0.5F, -0.6F, 1.0F, 1.0F, 1.0F)
                .uv(16, 109).cuboid(2.9F, -0.5F, -0.6F, 1.0F, 1.0F, 1.0F),
                ModelTransform.pivot(0.0F, -6.4F, -3.0F));
        body.addChild("armor_chest", ModelPartBuilder.create()
                .uv(56, 70).cuboid(-7.0F, -13.0F, -4.3F, 5.0F, 5.0F, 4.0F)
                .uv(74, 70).cuboid(2.0F, -13.0F, -4.3F, 5.0F, 5.0F, 4.0F)
                .uv(20, 109).cuboid(-2.0F, -11.4F, -4.1F, 4.0F, 1.0F, 1.0F)
                .uv(80, 89).cuboid(-6.5F, -13.4F, 1.0F, 13.0F, 4.0F, 3.0F)
                .uv(24, 104).cuboid(-6.6F, -3.4F, -4.3F, 3.0F, 3.0F, 1.0F)
                .uv(32, 104).cuboid(3.6F, -3.4F, -4.3F, 3.0F, 3.0F, 1.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        body.addChild("cape", ModelPartBuilder.create()
                .uv(4, 0).cuboid(-6.5F, 0.0F, 0.0F, 13.0F, 21.0F, 1.0F),
                ModelTransform.of(0.0F, -10.5F, 3.2F, 0.087F, 0.0F, 0.0F));
        body.addChild("right_coat", ModelPartBuilder.create()
                .uv(20, 30).cuboid(-1.0F, 0.0F, -3.0F, 1.0F, 9.0F, 6.0F)
                .uv(64, 59).cuboid(-0.6F, 0.0F, -3.6F, 4.0F, 9.0F, 1.0F)
                .uv(74, 59).cuboid(-0.6F, 0.0F, 2.6F, 4.0F, 9.0F, 1.0F)
                .uv(112, 89).cuboid(-1.6F, 5.5F, -2.0F, 2.0F, 3.0F, 4.0F),
                ModelTransform.of(-6.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.087F));
        body.addChild("left_coat", ModelPartBuilder.create()
                .uv(34, 30).cuboid(0.0F, 0.0F, -3.0F, 1.0F, 9.0F, 6.0F)
                .uv(84, 59).cuboid(-3.4F, 0.0F, -3.6F, 4.0F, 9.0F, 1.0F)
                .uv(94, 59).cuboid(-3.4F, 0.0F, 2.6F, 4.0F, 9.0F, 1.0F)
                .uv(0, 97).cuboid(-0.4F, 5.5F, -2.0F, 2.0F, 3.0F, 4.0F),
                ModelTransform.of(6.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.087F));
        body.addChild("head", ModelPartBuilder.create()
                .uv(48, 30).cuboid(-3.0F, -7.0F, -3.4F, 6.0F, 8.0F, 6.0F)
                .uv(72, 30).cuboid(-3.9F, -6.8F, -4.0F, 1.0F, 7.0F, 7.0F)
                .uv(88, 30).cuboid(2.9F, -6.8F, -4.0F, 1.0F, 7.0F, 7.0F)
                .uv(96, 80).cuboid(-3.0F, -7.8F, -4.2F, 6.0F, 1.0F, 7.0F)
                .uv(92, 70).cuboid(-3.0F, -7.2F, 2.5F, 6.0F, 8.0F, 1.0F)
                .uv(24, 97).cuboid(-2.0F, -8.5F, -3.6F, 4.0F, 1.0F, 5.0F)
                .uv(42, 97).cuboid(-2.0F, -6.4F, 3.3F, 4.0F, 5.0F, 1.0F),
                ModelTransform.pivot(0.0F, -12.0F, 0.0F));
        ModelPartData rightArm = body.addChild("right_arm", ModelPartBuilder.create()
                .uv(68, 0).cuboid(-2.5F, -2.0F, -2.5F, 5.0F, 12.0F, 5.0F)
                .uv(0, 80).cuboid(-3.0F, -2.6F, -3.0F, 6.0F, 3.0F, 6.0F)
                .uv(0, 47).cuboid(-3.0F, 6.0F, -3.0F, 6.0F, 6.0F, 6.0F),
                ModelTransform.of(-8.5F, -10.0F, 0.0F, 0.0F, 0.0F, 0.052F));
        ModelPartData armorRightArm = rightArm.addChild("armor_right_arm", ModelPartBuilder.create()
                .uv(24, 47).cuboid(-4.0F, -3.6F, -3.6F, 7.0F, 5.0F, 7.0F)
                .uv(0, 89).cuboid(-3.2F, -5.2F, -3.0F, 5.0F, 2.0F, 6.0F)
                .uv(24, 80).cuboid(-4.9F, -2.2F, -2.5F, 2.0F, 4.0F, 5.0F)
                .uv(22, 89).cuboid(-3.6F, 1.0F, -3.2F, 3.0F, 2.0F, 6.0F)
                .uv(0, 70).cuboid(-3.6F, 5.2F, -3.5F, 7.0F, 3.0F, 7.0F)
                .uv(38, 80).cuboid(-4.2F, 6.0F, -2.0F, 1.0F, 5.0F, 4.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        armorRightArm.addChild("right_spike_big", ModelPartBuilder.create()
                .uv(108, 97).cuboid(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F)
                .uv(80, 104).cuboid(-0.5F, -5.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                ModelTransform.of(-1.5F, -4.8F, 0.5F, -0.14F, 0.0F, -0.349F));
        armorRightArm.addChild("right_spike_small", ModelPartBuilder.create()
                .uv(116, 97).cuboid(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F, new Dilation(0.15F)),
                ModelTransform.of(-3.0F, -3.2F, 1.4F, -0.175F, 0.0F, -0.838F));
        ModelPartData leftArm = body.addChild("left_arm", ModelPartBuilder.create()
                .uv(88, 0).cuboid(-2.5F, -2.0F, -2.5F, 5.0F, 12.0F, 5.0F)
                .uv(48, 80).cuboid(-3.0F, -2.6F, -3.0F, 6.0F, 3.0F, 6.0F)
                .uv(52, 47).cuboid(-3.0F, 6.0F, -3.0F, 6.0F, 6.0F, 6.0F),
                ModelTransform.of(8.5F, -10.0F, 0.0F, 0.0F, 0.0F, -0.052F));
        ModelPartData armorLeftArm = leftArm.addChild("armor_left_arm", ModelPartBuilder.create()
                .uv(76, 47).cuboid(-3.0F, -3.6F, -3.6F, 7.0F, 5.0F, 7.0F)
                .uv(40, 89).cuboid(-1.8F, -5.2F, -3.0F, 5.0F, 2.0F, 6.0F)
                .uv(72, 80).cuboid(2.9F, -2.2F, -2.5F, 2.0F, 4.0F, 5.0F)
                .uv(62, 89).cuboid(0.6F, 1.0F, -3.2F, 3.0F, 2.0F, 6.0F)
                .uv(28, 70).cuboid(-3.4F, 5.2F, -3.5F, 7.0F, 3.0F, 7.0F)
                .uv(86, 80).cuboid(3.2F, 6.0F, -2.0F, 1.0F, 5.0F, 4.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        armorLeftArm.addChild("left_spike_big", ModelPartBuilder.create()
                .uv(120, 97).cuboid(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F)
                .uv(84, 104).cuboid(-0.5F, -5.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                ModelTransform.of(1.5F, -4.8F, 0.5F, -0.14F, 0.0F, 0.349F));
        armorLeftArm.addChild("left_spike_small", ModelPartBuilder.create()
                .uv(0, 104).cuboid(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F, new Dilation(0.15F)),
                ModelTransform.of(3.0F, -3.2F, 1.4F, -0.175F, 0.0F, 0.838F));
        ModelPartData rightLeg = root.addChild("right_leg", ModelPartBuilder.create()
                .uv(108, 0).cuboid(-2.5F, 0.0F, -2.5F, 5.0F, 12.0F, 5.0F)
                .uv(104, 47).cuboid(-3.0F, 7.0F, -3.0F, 6.0F, 5.0F, 6.0F, new Dilation(-0.05F)),
                ModelTransform.pivot(-3.0F, 12.0F, 0.0F));
        rightLeg.addChild("armor_right_leg", ModelPartBuilder.create()
                .uv(52, 97).cuboid(-2.5F, 4.5F, -3.8F, 5.0F, 4.0F, 2.0F)
                .uv(40, 104).cuboid(-3.0F, 9.5F, -3.9F, 6.0F, 2.0F, 2.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData leftLeg = root.addChild("left_leg", ModelPartBuilder.create()
                .uv(0, 30).cuboid(-2.5F, 0.0F, -2.5F, 5.0F, 12.0F, 5.0F)
                .uv(0, 59).cuboid(-3.0F, 7.0F, -3.0F, 6.0F, 5.0F, 6.0F, new Dilation(-0.05F)),
                ModelTransform.pivot(3.0F, 12.0F, 0.0F));
        leftLeg.addChild("armor_left_leg", ModelPartBuilder.create()
                .uv(66, 97).cuboid(-2.5F, 4.5F, -3.8F, 5.0F, 4.0F, 2.0F)
                .uv(56, 104).cuboid(-3.0F, 9.5F, -3.9F, 6.0F, 2.0F, 2.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData staff = rightArm.addChild("staff", ModelPartBuilder.create()
                .uv(0, 0).cuboid(-0.5F, -19.0F, -0.5F, 1.0F, 29.0F, 1.0F, new Dilation(0.15F))
                .uv(72, 104).cuboid(-1.0F, 9.0F, -1.0F, 2.0F, 2.0F, 2.0F)
                .uv(88, 104).cuboid(-1.0F, -7.0F, -1.0F, 2.0F, 1.0F, 2.0F)
                .uv(96, 104).cuboid(-1.0F, -14.0F, -1.0F, 2.0F, 1.0F, 2.0F)
                .uv(4, 104).cuboid(-1.5F, -20.0F, -1.5F, 3.0F, 2.0F, 3.0F)
                .uv(30, 109).cuboid(-4.0F, -21.0F, -0.5F, 8.0F, 1.0F, 1.0F, new Dilation(0.2F))
                .uv(104, 104).cuboid(-0.5F, -22.0F, -0.5F, 1.0F, 2.0F, 1.0F, new Dilation(0.3F)),
                ModelTransform.pivot(0.0F, 10.0F, 0.0F));
        ModelPartData staffClawRight = staff.addChild("staff_claw_right", ModelPartBuilder.create()
                .uv(80, 97).cuboid(-0.5F, -5.0F, -0.5F, 1.0F, 5.0F, 1.0F, new Dilation(0.35F))
                .uv(108, 104).cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 1.0F, 2.0F),
                ModelTransform.of(-3.6F, -20.6F, 0.0F, 0.0F, 0.0F, -0.384F));
        staffClawRight.addChild("staff_tip_right", ModelPartBuilder.create()
                .uv(16, 104).cuboid(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F, new Dilation(0.15F))
                .uv(116, 104).cuboid(-0.5F, -6.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                ModelTransform.of(0.0F, -4.8F, 0.0F, 0.0F, 0.0F, 0.838F));
        ModelPartData staffClawLeft = staff.addChild("staff_claw_left", ModelPartBuilder.create()
                .uv(84, 97).cuboid(-0.5F, -5.0F, -0.5F, 1.0F, 5.0F, 1.0F, new Dilation(0.35F))
                .uv(120, 104).cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 1.0F, 2.0F),
                ModelTransform.of(3.6F, -20.6F, 0.0F, 0.0F, 0.0F, 0.384F));
        staffClawLeft.addChild("staff_tip_left", ModelPartBuilder.create()
                .uv(20, 104).cuboid(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F, new Dilation(0.15F))
                .uv(0, 109).cuboid(-0.5F, -6.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                ModelTransform.of(0.0F, -4.8F, 0.0F, 0.0F, 0.0F, -0.838F));
        staff.addChild("staff_crystal", ModelPartBuilder.create()
                .uv(88, 97).cuboid(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F),
                ModelTransform.of(0.0F, -25.0F, 0.0F, 0.785F, 0.0F, 0.785F));
        staff.addChild("staff_shards", ModelPartBuilder.create()
                .uv(48, 109).cuboid(-3.1F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new Dilation(-0.15F))
                .uv(52, 109).cuboid(2.1F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new Dilation(-0.15F))
                .uv(56, 109).cuboid(-0.5F, 1.2F, -3.1F, 1.0F, 1.0F, 1.0F, new Dilation(-0.15F))
                .uv(60, 109).cuboid(-0.5F, -2.2F, 2.1F, 1.0F, 1.0F, 1.0F, new Dilation(-0.15F)),
                ModelTransform.pivot(0.0F, -25.0F, 0.0F));

        // The image itself is 256x256 for extra detail
        return TexturedModelData.of(modelData, 128, 128);
    }
}
