package org.aimtostar.nailonglaugh.mixin.client;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import org.aimtostar.nailonglaugh.client.NailongLaughController;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class LocalPlayerMixin {
    @Inject(method = "turn", at = @At("HEAD"), cancellable = true)
    private void nailonglaugh$turnCamera(
            final double yawDelta, final double pitchDelta, final CallbackInfo ci) {
        if (!((Object) this instanceof LocalPlayer)) {
            return;
        }

        NailongLaughController controller = NailongLaughController.INSTANCE;
        if (controller.isActive()) {
            controller.turnCamera(yawDelta, pitchDelta);
            ci.cancel();
        }
    }
}
