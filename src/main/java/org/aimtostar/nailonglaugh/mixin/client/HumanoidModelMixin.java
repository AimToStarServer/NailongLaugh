package org.aimtostar.nailonglaugh.mixin.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
/*? if >=26.1 {*/
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
/*?}*/
/*? if <26.1 {*/
/*import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.LivingEntity;*/
/*?}*/
import net.minecraft.util.Mth;
import org.aimtostar.nailonglaugh.client.LaughAnimation;
import org.aimtostar.nailonglaugh.client.LaughAnimationManager;
import org.joml.Matrix3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin {
    @Unique
    private static final float WAIST_Y = 12.0F;

    @Final
    @Shadow
    public ModelPart head;

    @Final
    @Shadow
    public ModelPart body;

    @Final
    @Shadow
    public ModelPart rightArm;

    @Final
    @Shadow
    public ModelPart leftArm;

    @Final
    @Shadow
    public ModelPart rightLeg;

    @Final
    @Shadow
    public ModelPart leftLeg;

    /*? if <26.1 {*/
    /*@Final
    @Shadow
    public ModelPart hat;

    @Unique
    private boolean nailonglaugh$legacyBendApplied;*/
    /*?}*/

    /*? if >=26.1 {*/
    @Inject(method = "setupAnim", at = @At("TAIL"))
    private void nailonglaugh$pose(final HumanoidRenderState state, final CallbackInfo ci) {
        if (!(state instanceof AvatarRenderState avatar)) {
            return;
        }
        final int entityId = avatar.id;
    /*?}*/
    /*? if <26.1 {*/
    /*@Inject(method = "setupAnim", at = @At("TAIL"))
    private void nailonglaugh$pose(
            final LivingEntity state,
            final float limbSwing,
            final float limbSwingAmount,
            final float ageInTicks,
            final float netHeadYaw,
            final float headPitch,
            final CallbackInfo ci) {
        if (!(state instanceof AbstractClientPlayer player)) {
            return;
        }
        final int entityId = player.getId();
        this.nailonglaugh$clearLegacyBend();*/
    /*?}*/
        LaughAnimation animation = LaughAnimationManager.INSTANCE.get(entityId);
        if (animation == null || !animation.isActive()) {
            return;
        }

        this.head.xRot = (float) Math.toRadians(animation.getHeadOffsetDegrees());

        if (animation.isArmPoseActive()) {
            this.nailonglaugh$poseArms(animation);
        }

        float lean = animation.getLeanRadians();
        if (lean != 0.0F) {
            this.nailonglaugh$bendWaist(lean);
        }
    }

    @Unique
    private void nailonglaugh$poseArms(final LaughAnimation animation) {
        float lie = animation.getLieProgress();

        this.rightArm.xRot = animation.getRightArmXRot();
        this.rightArm.yRot = 0.0F;
        this.rightArm.zRot = animation.getRightArmZRot();
        this.leftArm.xRot = animation.getLeftArmXRot();
        this.leftArm.yRot = 0.0F;
        this.leftArm.zRot = animation.getLeftArmZRot();
        this.body.xRot += animation.getBodyRot();

        if (lie > 0.0F) {
            this.rightLeg.xRot = Mth.lerp(lie, this.rightLeg.xRot, animation.getRightLegXRot());
            this.rightLeg.zRot = Mth.lerp(lie, this.rightLeg.zRot, animation.getRightLegZRot());
            this.leftLeg.xRot = Mth.lerp(lie, this.leftLeg.xRot, animation.getLeftLegXRot());
            this.leftLeg.zRot = Mth.lerp(lie, this.leftLeg.zRot, animation.getLeftLegZRot());
        }
    }

    @Unique
    private void nailonglaugh$bendWaist(final float angle) {
        this.nailonglaugh$bendPart(this.body, angle, 0.0F);
        this.nailonglaugh$bendPart(this.head, angle, LaughAnimation.HEAD_LEAN_COMPENSATION * angle);
        this.nailonglaugh$bendPart(this.rightArm, angle, 0.0F);
        this.nailonglaugh$bendPart(this.leftArm, angle, 0.0F);
        /*? if <26.1 {*/
        /*this.hat.copyFrom(this.head);*/
        /*?}*/
    }

    @Unique
    private void nailonglaugh$bendPart(final ModelPart part, final float angle, final float compensation) {
        /*? if >=26.1 {*/
        float sin = Mth.sin(angle);
        float cos = Mth.cos(angle);
        part.y += WAIST_Y * (1.0F - cos);
        part.z -= WAIST_Y * sin;
        /*?}*/
        /*? if <26.1 {*/
        /*float sin = Mth.sin(angle);
        float cos = Mth.cos(angle);
        float pivotY = part.y;
        part.y = WAIST_Y + (pivotY - WAIST_Y) * cos;
        part.z = (pivotY - WAIST_Y) * sin;
        this.nailonglaugh$legacyBendApplied = true;*/
        /*?}*/

        Matrix3f rotation = new Matrix3f().rotationZYX(part.zRot, part.yRot, part.xRot);
        if (compensation != 0.0F) {
            rotation.mul(new Matrix3f().rotationX(-compensation));
        }
        Matrix3f bent = new Matrix3f().rotationX(angle).mul(rotation);

        float yRot = (float) Math.asin(Mth.clamp(-bent.m02, -1.0F, 1.0F));
        float xRot = (float) Math.atan2(bent.m12, bent.m22);
        float zRot = (float) Math.atan2(bent.m01, bent.m00);
        part.setRotation(xRot, yRot, zRot);
    }

    /*? if <26.1 {*/
    /*@Unique
    private void nailonglaugh$clearLegacyBend() {
        if (!this.nailonglaugh$legacyBendApplied) {
            return;
        }
        this.head.z = 0.0F;
        this.body.z = 0.0F;
        this.head.zRot = 0.0F;
        this.body.zRot = 0.0F;
        this.hat.copyFrom(this.head);
        this.nailonglaugh$legacyBendApplied = false;
    }*/
    /*?}*/
}
