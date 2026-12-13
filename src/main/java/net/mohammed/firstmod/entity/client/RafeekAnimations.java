package net.mohammed.firstmod.entity.client;

import net.minecraft.client.render.entity.animation.Animation;
import net.minecraft.client.render.entity.animation.AnimationHelper;
import net.minecraft.client.render.entity.animation.Keyframe;
import net.minecraft.client.render.entity.animation.Transformation;

// Times are in seconds, angles in degrees. A negative pitch swings an arm forwards and up.
public class RafeekAnimations {

    // Both fists go up, then smash down. The hit lands at 0.5s (see RafeekEntity.ATTACK_HIT_DELAY)
    public static final Animation FIST_SLAM = Animation.Builder.create(1.0F)
            .addBoneAnimation("right_arm", rotate(key(0, 0, 0, 0), key(0.35F, -165, 0, 12), key(0.5F, -50, 0, 18), key(0.65F, -45, 0, 18), key(1, 0, 0, 0)))
            .addBoneAnimation("left_arm", rotate(key(0, 0, 0, 0), key(0.35F, -165, 0, -12), key(0.5F, -50, 0, -18), key(0.65F, -45, 0, -18), key(1, 0, 0, 0)))
            .addBoneAnimation("body", rotate(key(0, 0, 0, 0), key(0.35F, -12, 0, 0), key(0.5F, 25, 0, 0), key(0.65F, 22, 0, 0), key(1, 0, 0, 0)))
            .build();

    // Swings the staff overhead, then brings the crystal down on the target
    public static final Animation STAFF_STRIKE = Animation.Builder.create(1.0F)
            .addBoneAnimation("right_arm", rotate(key(0, 0, 0, 0), key(0.35F, -110, 0, 0), key(0.5F, -25, 0, 0), key(0.65F, -20, 0, 0), key(1, 0, 0, 0)))
            .addBoneAnimation("staff", rotate(key(0, 0, 0, 0), key(0.35F, 45, 0, 0), key(0.5F, 85, 0, 0), key(0.65F, 80, 0, 0), key(1, 0, 0, 0)))
            .addBoneAnimation("body", rotate(key(0, 0, 0, 0), key(0.35F, -10, 15, 0), key(0.5F, 18, -15, 0), key(0.65F, 16, -12, 0), key(1, 0, 0, 0)))
            .build();

    // The staff grows out of his hand while he raises it to the sky
    public static final Animation DRAW_STAFF = Animation.Builder.create(2.0F)
            .addBoneAnimation("staff", new Transformation(Transformation.Targets.SCALE,
                    scale(0, 0), scale(0.5F, 0), scale(1.1F, 1.15F), scale(1.3F, 1), scale(2, 1)))
            .addBoneAnimation("right_arm", rotate(key(0, 0, 0, 0), key(0.5F, 0, 0, -10), key(1.1F, -115, 0, 0), key(1.6F, -115, 0, 0), key(2, 0, 0, 0)))
            .addBoneAnimation("staff", rotate(key(0, 0, 0, 0), key(0.5F, 0, 0, 10), key(1.1F, 115, 0, 0), key(1.6F, 115, 0, 0), key(2, 0, 0, 0)))
            .addBoneAnimation("left_arm", rotate(key(0, 0, 0, 0), key(0.5F, -30, 0, 25), key(1.1F, 15, 0, -50), key(1.6F, 15, 0, -50), key(2, 0, 0, 0)))
            .addBoneAnimation("body", rotate(key(0, 0, 0, 0), key(0.5F, 20, 0, 0), key(1.1F, -12, 0, 0), key(1.6F, -12, 0, 0), key(2, 0, 0, 0)))
            .build();

    private static Transformation rotate(Keyframe... keyframes) {
        return new Transformation(Transformation.Targets.ROTATE, keyframes);
    }

    private static Keyframe key(float time, float pitch, float yaw, float roll) {
        return new Keyframe(time, AnimationHelper.createRotationalVector(pitch, yaw, roll), Transformation.Interpolations.LINEAR);
    }

    private static Keyframe scale(float time, float size) {
        return new Keyframe(time, AnimationHelper.createScalingVector(size, size, size), Transformation.Interpolations.LINEAR);
    }
}
