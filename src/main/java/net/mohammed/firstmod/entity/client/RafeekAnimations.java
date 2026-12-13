package net.mohammed.firstmod.entity.client;

import net.minecraft.client.render.entity.animation.Animation;
import net.minecraft.client.render.entity.animation.AnimationHelper;
import net.minecraft.client.render.entity.animation.Keyframe;
import net.minecraft.client.render.entity.animation.Transformation;
import net.mohammed.firstmod.entity.custom.RafeekPower;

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

    // Crouches down, leaps up at 0.5s and lands with both fists at about 1.5s
    public static final Animation QUAKE = Animation.Builder.create(1.9F)
            .addBoneAnimation("body", rotate(key(0, 0, 0, 0), key(0.4F, 35, 0, 0), key(0.6F, -15, 0, 0), key(1.3F, -10, 0, 0), key(1.5F, 35, 0, 0), key(1.65F, 32, 0, 0), key(1.9F, 0, 0, 0)))
            .addBoneAnimation("right_arm", rotate(key(0, 0, 0, 0), key(0.4F, 40, 0, 0), key(0.7F, -130, 0, 10), key(1.3F, -135, 0, 10), key(1.5F, -30, 0, 10), key(1.65F, -30, 0, 10), key(1.9F, 0, 0, 0)))
            .addBoneAnimation("staff", rotate(key(0, 0, 0, 0), key(0.4F, -40, 0, 0), key(0.7F, 130, 0, 0), key(1.3F, 135, 0, 0), key(1.5F, 40, 0, 0), key(1.65F, 40, 0, 0), key(1.9F, 0, 0, 0)))
            .addBoneAnimation("left_arm", rotate(key(0, 0, 0, 0), key(0.4F, 40, 0, 0), key(0.7F, -160, 0, -10), key(1.3F, -165, 0, -10), key(1.5F, -45, 0, -10), key(1.65F, -45, 0, -10), key(1.9F, 0, 0, 0)))
            .addBoneAnimation("right_leg", rotate(key(0, 0, 0, 0), key(0.4F, -25, 0, 0), key(0.7F, 35, 0, 0), key(1.3F, 20, 0, 0), key(1.5F, -20, 0, 0), key(1.9F, 0, 0, 0)))
            .addBoneAnimation("left_leg", rotate(key(0, 0, 0, 0), key(0.4F, 15, 0, 0), key(0.7F, -30, 0, 0), key(1.3F, -20, 0, 0), key(1.5F, 15, 0, 0), key(1.9F, 0, 0, 0)))
            .build();

    // Rips a rock out of the ground, lifts it over his head and throws it at 1.1s
    public static final Animation BOULDER = Animation.Builder.create(1.5F)
            .addBoneAnimation("body", rotate(key(0, 0, 0, 0), key(0.4F, 50, 0, 0), key(0.85F, -18, 0, 0), key(1.1F, 25, 0, 0), key(1.5F, 0, 0, 0)))
            .addBoneAnimation("right_arm", rotate(key(0, 0, 0, 0), key(0.4F, -50, 0, 0), key(0.85F, -175, 0, 10), key(1.1F, -70, 0, 0), key(1.5F, 0, 0, 0)))
            .addBoneAnimation("left_arm", rotate(key(0, 0, 0, 0), key(0.4F, -50, 0, 0), key(0.85F, -175, 0, -10), key(1.1F, -70, 0, 0), key(1.5F, 0, 0, 0)))
            .build();

    // Points the crystal at his target
    public static final Animation BOLTS = Animation.Builder.create(2.2F)
            .addBoneAnimation("right_arm", rotate(key(0, 0, 0, 0), key(0.6F, -45, 0, 0), key(1.8F, -45, 0, 0), key(2.2F, 0, 0, 0)))
            .addBoneAnimation("staff", rotate(key(0, 0, 0, 0), key(0.6F, 100, 0, 0), key(1.8F, 100, 0, 0), key(2.2F, 0, 0, 0)))
            .addBoneAnimation("left_arm", rotate(key(0, 0, 0, 0), key(0.6F, 25, 0, -20), key(1.8F, 25, 0, -20), key(2.2F, 0, 0, 0)))
            .addBoneAnimation("body", rotate(key(0, 0, 0, 0), key(0.6F, 8, 12, 0), key(1.8F, 8, 12, 0), key(2.2F, 0, 0, 0)))
            .build();

    // Holds the staff up to the sky with his other hand raised
    public static final Animation STORM = Animation.Builder.create(2.5F)
            .addBoneAnimation("right_arm", rotate(key(0, 0, 0, 0), key(0.5F, -115, 0, 0), key(2.1F, -115, 0, 0), key(2.5F, 0, 0, 0)))
            .addBoneAnimation("staff", rotate(key(0, 0, 0, 0), key(0.5F, 115, 0, 0), key(2.1F, 115, 0, 0), key(2.5F, 0, 0, 0)))
            .addBoneAnimation("left_arm", rotate(key(0, 0, 0, 0), key(0.5F, -150, 0, -25), key(2.1F, -150, 0, -25), key(2.5F, 0, 0, 0)))
            .addBoneAnimation("body", rotate(key(0, 0, 0, 0), key(0.5F, -12, 0, 0), key(2.1F, -12, 0, 0), key(2.5F, 0, 0, 0)))
            .build();

    // Lifts the staff and slams it into the ground at 1.0s
    public static final Animation PRISON = Animation.Builder.create(1.6F)
            .addBoneAnimation("right_arm", rotate(key(0, 0, 0, 0), key(0.7F, -95, 0, 0), key(1.0F, 5, 0, 0), key(1.3F, 5, 0, 0), key(1.6F, 0, 0, 0)))
            .addBoneAnimation("staff", rotate(key(0, 0, 0, 0), key(0.7F, 95, 0, 0), key(1.0F, -20, 0, 0), key(1.3F, -20, 0, 0), key(1.6F, 0, 0, 0)))
            .addBoneAnimation("left_arm", rotate(key(0, 0, 0, 0), key(0.7F, 10, 0, -40), key(1.0F, 20, 0, -70), key(1.3F, 20, 0, -70), key(1.6F, 0, 0, 0)))
            .addBoneAnimation("body", rotate(key(0, 0, 0, 0), key(0.7F, -10, 0, 0), key(1.0F, 15, 0, 0), key(1.3F, 15, 0, 0), key(1.6F, 0, 0, 0)))
            .build();

    // Folds together, then opens up again at the place he teleported to
    public static final Animation BLINK = Animation.Builder.create(0.8F)
            .addBoneAnimation("body", rotate(key(0, 0, 0, 0), key(0.45F, 35, 0, 0), key(0.65F, -10, 0, 0), key(0.8F, 0, 0, 0)))
            .addBoneAnimation("left_arm", rotate(key(0, 0, 0, 0), key(0.45F, -80, 0, 35), key(0.65F, 10, 0, -45), key(0.8F, 0, 0, 0)))
            .build();

    public static Animation forPower(RafeekPower power) {
        return switch (power) {
            case QUAKE -> QUAKE;
            case BOULDER -> BOULDER;
            case BOLTS -> BOLTS;
            case STORM -> STORM;
            case PRISON -> PRISON;
            case BLINK -> BLINK;
        };
    }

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
