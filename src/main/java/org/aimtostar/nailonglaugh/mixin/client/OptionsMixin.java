package org.aimtostar.nailonglaugh.mixin.client;

import net.minecraft.client.CameraType;
import net.minecraft.client.Options;
import org.aimtostar.nailonglaugh.client.NailongLaughController;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Options.class)
public class OptionsMixin {
    @Inject(method = "getCameraType", at = @At("HEAD"), cancellable = true)
    private void nailonglaugh$overrideCameraType(final CallbackInfoReturnable<CameraType> cir) {
        if (NailongLaughController.INSTANCE.isActive()) {
            cir.setReturnValue(CameraType.THIRD_PERSON_BACK);
        }
    }
}
