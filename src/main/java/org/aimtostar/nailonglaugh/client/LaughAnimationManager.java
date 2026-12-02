package org.aimtostar.nailonglaugh.client;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SoundInstance;
/*? if >=26.1 {*/
import net.minecraft.util.Util;
/*?}*/
/*? if <26.1 {*/
/*import net.minecraft.Util;*/
/*?}*/

public final class LaughAnimationManager {
    public static final LaughAnimationManager INSTANCE = new LaughAnimationManager();

    private final Map<Integer, LaughAnimation> remote = new HashMap<>();
    private final Map<Integer, SoundInstance> sounds = new HashMap<>();

    private LaughAnimationManager() {
    }

    public void startRemote(final int entityId, final SoundInstance sound) {
        this.stopSound(entityId);

        LaughAnimation animation = new LaughAnimation();
        animation.start(Util.getMillis(), entityId);
        this.remote.put(entityId, animation);

        if (sound != null) {
            this.sounds.put(entityId, sound);
            Minecraft.getInstance().getSoundManager().play(sound);
        }
    }

    public void stopRemote(final int entityId) {
        this.remote.remove(entityId);
        this.stopSound(entityId);
    }

    private void stopSound(final int entityId) {
        SoundInstance sound = this.sounds.remove(entityId);
        if (sound != null) {
            Minecraft.getInstance().getSoundManager().stop(sound);
        }
    }

    public LaughAnimation get(final int entityId) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null && entityId == player.getId()) {
            NailongLaughController controller = NailongLaughController.INSTANCE;
            return controller.isActive() ? controller.getAnimation() : null;
        }
        return this.remote.get(entityId);
    }

    public void tick() {
        if (this.remote.isEmpty()) {
            return;
        }

        ClientLevel level = Minecraft.getInstance().level;
        Iterator<Map.Entry<Integer, LaughAnimation>> iterator = this.remote.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Integer, LaughAnimation> entry = iterator.next();
            LaughAnimation animation = entry.getValue();
            if (!animation.isActive() || level == null || level.getEntity(entry.getKey()) == null) {
                iterator.remove();
                this.stopSound(entry.getKey());
                continue;
            }
            if (animation.tick()) {
                iterator.remove();
                this.stopSound(entry.getKey());
            }
        }
    }
}
