package org.aimtostar.nailonglaugh.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.util.Mth;
/*? if >=26.1 {*/
import net.minecraft.util.Util;
/*?}*/
/*? if <26.1 {*/
/*import net.minecraft.Util;*/
/*?}*/
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class NailongLaughController {
    public static final NailongLaughController INSTANCE = new NailongLaughController();

    private static final double ORBIT_DISTANCE = 4.0D;
    private static final double MIN_DISTANCE = 0.35D;
    private static final double WALL_MARGIN = 0.15D;
    private static final float START_YAW_OFFSET = 135.0F;
    private static final float START_PITCH = 10.0F;

    private static final float MOUSE_TURN_FACTOR = 0.15F;
    private static final float PITCH_LIMIT = 90.0F;

    private final LaughAnimation animation = new LaughAnimation();

    private boolean active;
    private float cameraYaw;
    private float cameraPitch;

    private SoundInstance sound;

    private float savedPlayerPitch;

    private NailongLaughController() {
    }

    public boolean isActive() {
        return this.active;
    }

    public LaughAnimation getAnimation() {
        return this.animation;
    }

    public float getCameraYaw() {
        return this.cameraYaw;
    }

    public float getCameraPitch() {
        return this.cameraPitch;
    }

    public void toggle() {
        if (this.active) {
            this.stop();
        } else {
            this.start();
        }
    }

    private void start() {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.level == null) {
            return;
        }

        this.cameraYaw = player.getYRot() + START_YAW_OFFSET;
        this.cameraPitch = START_PITCH;
        this.active = true;

        this.animation.start(Util.getMillis(), player.getId());

        this.savedPlayerPitch = player.getXRot();
        player.setXRot(0.0F);
        player.xRotO = 0.0F;

        this.playSound(minecraft);
        LaughBeacon.sendStart();
    }

    private void stop() {
        if (!this.active) {
            return;
        }

        this.active = false;
        this.animation.stop();

        Minecraft minecraft = Minecraft.getInstance();
        if (this.sound != null) {
            minecraft.getSoundManager().stop(this.sound);
            this.sound = null;
        }

        LaughBeacon.sendStop();

        LocalPlayer player = minecraft.player;
        if (player != null) {
            player.setXRot(this.savedPlayerPitch);
            player.xRotO = this.savedPlayerPitch;
        }
    }

    public void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null) {
            return;
        }

        if (!this.active) {
            return;
        }

        if (minecraft.level == null || player.isDeadOrDying()) {
            this.stop();
            return;
        }

        player.setXRot(0.0F);
        player.xRotO = 0.0F;

        if (this.animation.tick()) {
            this.stop();
        }
    }

    public void turnCamera(final double yawDelta, final double pitchDelta) {
        float yaw = (float) yawDelta * MOUSE_TURN_FACTOR;
        float pitch = (float) pitchDelta * MOUSE_TURN_FACTOR;

        this.cameraYaw = this.cameraYaw + yaw;
        this.cameraPitch = Mth.clamp(this.cameraPitch + pitch, -PITCH_LIMIT, PITCH_LIMIT);
    }

    public Vec3 computeCameraPosition(final LocalPlayer player, final float partialTicks) {
        Vec3 eye = player.getEyePosition(partialTicks);
        Vec3 direction = Vec3.directionFromRotation(this.cameraPitch, this.cameraYaw);
        Vec3 wanted = eye.subtract(direction.scale(ORBIT_DISTANCE));

        double distance = ORBIT_DISTANCE;
        HitResult hit = player.level().clip(
                new ClipContext(eye, wanted, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, player));
        if (hit.getType() != HitResult.Type.MISS) {
            distance = Math.max(MIN_DISTANCE, hit.getLocation().distanceTo(eye) - WALL_MARGIN);
        }

        return eye.subtract(direction.scale(distance));
    }

    private void playSound(final Minecraft minecraft) {
        this.sound = LaughSounds.forLocalPlayer();
        minecraft.getSoundManager().play(this.sound);
    }
}
