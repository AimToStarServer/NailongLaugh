package org.aimtostar.nailonglaugh.mixin.client;

/*? if <26.1 {*/
/*import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;*/
/*?}*/
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import org.aimtostar.nailonglaugh.client.NailongLaughController;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow
    protected abstract void setRotation(float yRot, float xRot);

    @Shadow
    protected abstract void setPosition(Vec3 position);

    /*? if >=26.1 {*/
    @Inject(method = "alignWithEntity", at = @At("TAIL"))
    private void nailonglaugh$applyOrbitCamera(final float partialTicks, final CallbackInfo ci) {
    /*?}*/
    /*? if <26.1 {*/
    /*@Inject(method = "setup", at = @At("TAIL"))
    private void nailonglaugh$applyOrbitCamera(
            final BlockGetter level,
            final Entity entity,
            final boolean detached,
            final boolean thirdPerson,
            final float partialTicks,
            final CallbackInfo ci) {*/
    /*?}*/
        NailongLaughController controller = NailongLaughController.INSTANCE;
        if (!controller.isActive()) {
            return;
        }

        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }

        this.setRotation(controller.getCameraYaw(), controller.getCameraPitch());
        this.setPosition(controller.computeCameraPosition(player, partialTicks));
    }
}
