package org.aimtostar.nailonglaugh.client;

import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
/*? if >=26.1 {*/
import net.minecraft.resources.Identifier;
/*?}*/
/*? if <26.1 {*/
/*import net.minecraft.resources.ResourceLocation;*/
/*?}*/
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import org.aimtostar.nailonglaugh.NailongLaugh;

final class LaughSounds {
    /*? if >=26.1 {*/
    static final Identifier LAUGH_SOUND =
            Identifier.fromNamespaceAndPath(NailongLaugh.MOD_ID, "nailong_laughs");
    /*?}*/
    /*? if >=1.21.1 && <26.1 {*/
    /*static final ResourceLocation LAUGH_SOUND =
            ResourceLocation.fromNamespaceAndPath(NailongLaugh.MOD_ID, "nailong_laughs");*/
    /*?}*/
    /*? if <1.21.1 {*/
    /*static final ResourceLocation LAUGH_SOUND =
            new ResourceLocation(NailongLaugh.MOD_ID, "nailong_laughs");*/
    /*?}*/

    private LaughSounds() {
    }

    static SoundInstance forLocalPlayer() {
        return new SimpleSoundInstance(
                LAUGH_SOUND,
                SoundSource.PLAYERS,
                1.0F,
                1.0F,
                RandomSource.create(),
                false,
                0,
                SoundInstance.Attenuation.NONE,
                0.0D,
                0.0D,
                0.0D,
                true);
    }

    static SoundInstance forRemotePlayer(final Player player) {
        return new RemoteLaughSound(player);
    }
}
