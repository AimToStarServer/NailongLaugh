package org.aimtostar.nailonglaugh.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;

final class RemoteLaughSound extends AbstractSoundInstance implements TickableSoundInstance {
    private static final float MAX_DISTANCE = 64.0F;

    private final Player player;
    private boolean stopped;

    RemoteLaughSound(final Player player) {
        super(LaughSounds.LAUGH_SOUND, SoundSource.PLAYERS, RandomSource.create());
        this.player = player;
        this.attenuation = SoundInstance.Attenuation.NONE;
        this.relative = false;
        this.syncSource();
        this.volume = this.computeVolume();
    }

    @Override
    public boolean isStopped() {
        return this.stopped;
    }

    @Override
    public boolean canPlaySound() {
        return !this.player.isSilent();
    }

    @Override
    public void tick() {
        if (this.player.isRemoved() || this.player.isDeadOrDying()) {
            this.stopped = true;
            return;
        }

        this.syncSource();
        this.volume = this.computeVolume();
    }

    private void syncSource() {
        this.x = this.player.getX();
        this.y = this.player.getY();
        this.z = this.player.getZ();
    }

    private float computeVolume() {
        LocalPlayer listener = Minecraft.getInstance().player;
        if (listener == null) {
            return 0.0F;
        }

        double distance = listener.getEyePosition().distanceTo(this.player.position());
        if (distance >= MAX_DISTANCE) {
            return 0.0F;
        }

        return (float) (1.0D - distance / MAX_DISTANCE);
    }
}
