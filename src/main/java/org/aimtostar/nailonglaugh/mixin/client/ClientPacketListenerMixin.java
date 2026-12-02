package org.aimtostar.nailonglaugh.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockDestructionPacket;
import net.minecraft.network.protocol.game.ClientboundLoginPacket;
import org.aimtostar.nailonglaugh.client.LaughReceiver;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
    @Inject(method = "handleBlockDestruction", at = @At("HEAD"))
    private void nailonglaugh$handleBlockDestruction(
            final ClientboundBlockDestructionPacket packet, final CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.isSameThread()) {
            LaughReceiver.INSTANCE.handle(packet);
        } else {
            minecraft.execute(() -> LaughReceiver.INSTANCE.handle(packet));
        }
    }

    @Inject(method = "handleLogin", at = @At("TAIL"))
    private void nailonglaugh$clearReceiver(final ClientboundLoginPacket packet, final CallbackInfo ci) {
        LaughReceiver.INSTANCE.clear();
    }
}
