package org.aimtostar.nailonglaugh.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;

/*? if >=26.1 {*/
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
/*?}*/
/*? if <26.1 {*/
/*import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;*/
/*?}*/
import org.aimtostar.nailonglaugh.client.LaughAnimation;
import org.aimtostar.nailonglaugh.client.LaughAnimationManager;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/*? if >=26.1 {*/
@Mixin(AvatarRenderer.class)
/*?}*/
/*? if <26.1 {*/
/*@Mixin(PlayerRenderer.class)*/
/*?}*/
public abstract class AvatarRendererMixin {
    /*? if >=26.1 {*/
    @Inject(method = "scale", at = @At("TAIL"))
    private void nailonglaugh$transformAnimatedPlayer(
            final AvatarRenderState state,
            final PoseStack poseStack,
            final CallbackInfo ci) {
        final int entityId = state.id;
    /*?}*/
    /*? if <26.1 {*/
    /*@Inject(method = "scale", at = @At("TAIL"))
    private void nailonglaugh$transformAnimatedPlayer(
            final AbstractClientPlayer state,
            final PoseStack poseStack,
            final float partialTick,
            final CallbackInfo ci) {
        final int entityId = state.getId();*/
    /*?}*/
        LaughAnimation animation = LaughAnimationManager.INSTANCE.get(entityId);
        if (animation == null || !animation.isActive()) {
            return;
        }

        float scaleY = animation.getSquashScaleY();
        float scaleXZ = animation.getSquashScaleXZ();
        if (scaleY != 1.0F || scaleXZ != 1.0F) {
            poseStack.scale(scaleXZ, scaleY, scaleXZ);
        }

        float rock = animation.getRockAngle();
        if (rock != 0.0F) {
            nailonglaugh$rotate(poseStack, new Quaternionf().rotationX(rock));
        }

        float lie = animation.getLieProgress();
        if (lie <= 0.0F) {
            return;
        }

        float angle = (float) (Math.PI / 2.0) * lie;
        poseStack.translate(-0.95F * lie, -0.14F * lie, 0.0F);
        nailonglaugh$rotate(poseStack, new Quaternionf().rotationY(angle));
        nailonglaugh$rotate(poseStack, new Quaternionf().rotationX(-angle));
    }

    @Unique
    private static void nailonglaugh$rotate(final PoseStack poseStack, final Quaternionf quaternion) {
        /*? if >=26.3 {*/
        poseStack.rotate(quaternion);
        /*?}*/
        /*? if <26.3 {*/
        /*poseStack.mulPose(quaternion);*/
        /*?}*/
    }
}
