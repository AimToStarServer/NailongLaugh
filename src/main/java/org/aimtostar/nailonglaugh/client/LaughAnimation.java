package org.aimtostar.nailonglaugh.client;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.minecraft.util.Mth;
/*? if >=26.1 {*/
import net.minecraft.util.Util;
/*?}*/
/*? if <26.1 {*/
/*import net.minecraft.Util;*/
/*?}*/

public final class LaughAnimation {
    public static final float HEAD_LEAN_COMPENSATION = 0.3F;
    private static final float SMOOTH = 0.25F;
    private static final float STEP_DEGREES = 5.0F;
    private static final float HEAD_LIMIT_DEGREES = 85.0F;
    private static final double WAIT_SECONDS = 2.0D;
    private static final int INTERVAL_MS = 200;

    private static final List<Phase> PHASES = List.of(
            new Phase(19, 0.5D),
            new Phase(16, 0.1D),
            new Phase(22, 0.1D),
            new Phase(18, 0.0D));

    private static final float PULSE_MILLIS = 200.0F;
    private static final float PULSE_STRETCH = 0.09F;
    private static final float PULSE_SQUEEZE = 0.03F;

    private static final int ARM_TRANSITION_TICKS = 5;
    private static final int LIE_TRANSITION_TICKS = 8;
    private static final int RECOVER_TICKS = LIE_TRANSITION_TICKS;
    private static final float FINAL_PHASE_FLAIL = 2.0F;
    private static final int FLAIL_RAMP_TICKS = 4;
    private static final float FINAL_ARM_RAISE = 0.45F;
    private static final float FINAL_LEG_RAISE = 0.30F;
    private static final float HEAD_PULSE_RAISE = 0.06F;
    private static final float HEAD_PULSE_TIGHTEN = 0.05F;
    private static final float SECOND_PHASE_HEAD_FRACTION = 0.25F;
    private static final float SECOND_PHASE_BELLY_FRACTION = 0.75F;
    private static final float LEG_SPLAY = 0.35F;
    private static final float ROCK_ANGLE = -0.035F;
    private static final double BELLY_SWAY_X = 0.035D;
    private static final double BELLY_SWAY_X_FINE = 0.018D;
    private static final double BELLY_SWAY_Z = 0.025D;
    private static final double BELLY_SWAY_Z_FINE = 0.012D;
    private static final double LIE_SWAY_X = 0.06D;
    private static final double LIE_SWAY_X_FINE = 0.05D;
    private static final double LIE_SWAY_X_FINER = 0.03D;
    private static final double LIE_SWAY_Z = 0.05D;
    private static final double LIE_SWAY_Z_FINE = 0.03D;
    private static final int RIGHT_X = 0;
    private static final int RIGHT_Z = 1;
    private static final int LEFT_X = 2;
    private static final int LEFT_Z = 3;
    private static final int BODY = 4;

    private final List<TimelineEvent> events = new ArrayList<>();
    private final List<ArmEvent> armEvents = new ArrayList<>();
    private BodyLean bodyLean = new BodyLean(0);

    private boolean active;
    private int elapsedTicks;
    private int endTick;
    private int recoverStartTick = -1;
    private int finalPhaseStartTick = -1;
    private int eventIndex;
    private int armEventIndex;
    private float targetOffset;
    private float currentOffset;
    private float leanTarget;
    private float leanCurrent;
    private long startMillis;
    private long pulseStartMillis;

    private boolean armActive;
    private ArmPose armPose = ArmPose.NORMAL;
    private int armTransitionTicks = ARM_TRANSITION_TICKS;
    private final float[] armFrom = new float[5];
    private final float[] armCurrent = new float[5];

    private boolean lieTarget;
    private int lieTicks;
    private float lieProgress;

    public boolean isActive() {
        return this.active;
    }

    public void start(final long nowMillis, final int seed) {
        this.startMillis = nowMillis;
        this.pulseStartMillis = nowMillis - (long) PULSE_MILLIS;
        this.active = true;
        this.bodyLean = new BodyLean(seed);

        this.buildTimeline();
        this.elapsedTicks = 0;
        this.eventIndex = 0;
        this.targetOffset = 0.0F;
        this.currentOffset = 0.0F;
        this.leanTarget = 0.0F;
        this.leanCurrent = 0.0F;

        this.armEventIndex = 0;
        this.armActive = false;
        this.armPose = ArmPose.NORMAL;
        this.armTransitionTicks = ARM_TRANSITION_TICKS;
        Arrays.fill(this.armFrom, 0.0F);
        Arrays.fill(this.armCurrent, 0.0F);
        this.lieTarget = false;
        this.lieTicks = 0;
        this.lieProgress = 0.0F;
    }

    public void stop() {
        this.active = false;
        this.currentOffset = 0.0F;
        this.targetOffset = 0.0F;
        this.leanCurrent = 0.0F;
        this.leanTarget = 0.0F;
        this.events.clear();
        this.eventIndex = 0;

        this.armEvents.clear();
        this.armEventIndex = 0;
        this.armActive = false;
        this.armPose = ArmPose.NORMAL;
        this.armTransitionTicks = ARM_TRANSITION_TICKS;
        Arrays.fill(this.armFrom, 0.0F);
        Arrays.fill(this.armCurrent, 0.0F);
        this.lieTarget = false;
        this.lieTicks = 0;
        this.lieProgress = 0.0F;
        this.recoverStartTick = -1;
        this.finalPhaseStartTick = -1;
    }

    public boolean tick() {
        if (!this.active) {
            return false;
        }

        this.elapsedTicks++;
        while (this.eventIndex < this.events.size() && this.events.get(this.eventIndex).tick() <= this.elapsedTicks) {
            TimelineEvent event = this.events.get(this.eventIndex++);
            this.targetOffset = event.offset();
            this.leanTarget = event.lean();
            if (event.offset() != 0.0F) {
                this.pulseStartMillis = Util.getMillis();
            }
        }

        while (this.armEventIndex < this.armEvents.size()
                && this.armEvents.get(this.armEventIndex).tick() <= this.elapsedTicks) {
            this.beginArmTransition(this.armEvents.get(this.armEventIndex++).pose());
        }
        this.tickArmTransition();
        this.tickLie();

        this.currentOffset += (this.targetOffset - this.currentOffset) * SMOOTH;
        this.leanCurrent += (this.leanTarget - this.leanCurrent) * SMOOTH;

        if (this.elapsedTicks >= this.endTick) {
            this.active = false;
            return true;
        }
        return false;
    }

    private void beginArmTransition(final ArmPose pose) {
        this.armActive = true;
        if (pose == ArmPose.LIE) {
            this.lieTarget = true;
        } else if (pose == ArmPose.NORMAL) {
            this.lieTarget = false;
        }
        if (pose == this.armPose) {
            return;
        }
        System.arraycopy(this.armCurrent, 0, this.armFrom, 0, BODY + 1);
        this.armPose = pose;
        this.armTransitionTicks = 0;
    }

    private void tickArmTransition() {
        if (this.armTransitionTicks >= ARM_TRANSITION_TICKS) {
            return;
        }
        this.armTransitionTicks++;
        float progress = this.armTransitionTicks / (float) ARM_TRANSITION_TICKS;
        float eased = progress * progress * (3.0F - 2.0F * progress);
        for (int i = 0; i <= BODY; i++) {
            this.armCurrent[i] = Mth.lerp(eased, this.armFrom[i], this.armPose.values[i]);
        }
    }

    private void tickLie() {
        int target = this.lieTarget ? LIE_TRANSITION_TICKS : 0;
        if (this.lieTicks == target) {
            return;
        }
        if (this.lieTicks < target) {
            this.lieTicks++;
        } else {
            this.lieTicks--;
        }
        float progress = this.lieTicks / (float) LIE_TRANSITION_TICKS;
        this.lieProgress = progress * progress * (3.0F - 2.0F * progress);
    }

    public float getHeadOffsetDegrees() {
        return this.currentOffset * (1.0F - this.lieProgress) * this.recoverFade();
    }

    public float getLeanRadians() {
        if (!this.active) {
            return 0.0F;
        }
        double seconds = this.elapsedSeconds();
        float lean = this.leanCurrent + this.bodyLean.wobble(seconds);
        return lean * this.bodyLean.fade(seconds) * (1.0F - this.lieProgress) * this.recoverFade();
    }

    public float getSquashScaleY() {
        return 1.0F + PULSE_STRETCH * this.pulseAmount();
    }

    public float getSquashScaleXZ() {
        return 1.0F - PULSE_SQUEEZE * this.pulseAmount();
    }

    public boolean isArmPoseActive() {
        return this.active && this.armActive;
    }

    public float getLieProgress() {
        return this.lieProgress;
    }

    public float getRightArmXRot() {
        return (this.armCurrent[RIGHT_X] - HEAD_PULSE_RAISE * this.headPulse() + this.bellySway(RIGHT_X)
                - FINAL_ARM_RAISE * this.flailProgress()) * this.recoverFade();
    }

    public float getRightArmZRot() {
        return (this.armCurrent[RIGHT_Z] + HEAD_PULSE_TIGHTEN * this.headPulse() + this.bellySway(RIGHT_Z))
                * this.recoverFade();
    }

    public float getLeftArmXRot() {
        return (this.armCurrent[LEFT_X] - HEAD_PULSE_RAISE * this.headPulse() + this.bellySway(LEFT_X)
                - FINAL_ARM_RAISE * this.flailProgress()) * this.recoverFade();
    }

    public float getLeftArmZRot() {
        return (this.armCurrent[LEFT_Z] - HEAD_PULSE_TIGHTEN * this.headPulse() + this.bellySway(LEFT_Z))
                * this.recoverFade();
    }

    public float getBodyRot() {
        return this.armCurrent[BODY] * this.recoverFade();
    }

    public float getRockAngle() {
        return ROCK_ANGLE * this.pulseAmount() * (1.0F - this.lieProgress);
    }

    public float getRightLegXRot() {
        double t = this.elapsedSeconds();
        double lift = 0.10D + 0.14D * Math.sin(t * 11.0D) + 0.06D * Math.sin(t * 21.1D + 1.9D);
        return (float) (-Math.max(0.0D, lift) * this.flail() - FINAL_LEG_RAISE * this.flailProgress());
    }

    public float getRightLegZRot() {
        double t = this.elapsedSeconds();
        double wiggle = 0.18D * Math.sin(t * 6.5D + 0.6D) + 0.08D * Math.sin(t * 13.7D);
        return (LEG_SPLAY + (float) wiggle) * this.flail();
    }

    public float getLeftLegXRot() {
        double t = this.elapsedSeconds();
        double lift = 0.10D + 0.14D * Math.sin(t * 9.5D + 2.7D) + 0.06D * Math.sin(t * 24.0D + 0.4D);
        return (float) (-Math.max(0.0D, lift) * this.flail() - FINAL_LEG_RAISE * this.flailProgress());
    }

    public float getLeftLegZRot() {
        double t = this.elapsedSeconds();
        double wiggle = 0.18D * Math.sin(t * 5.6D + 2.2D) + 0.08D * Math.sin(t * 12.5D + 1.1D);
        return (-LEG_SPLAY - (float) wiggle) * this.flail();
    }

    private float flail() {
        return 1.0F + (FINAL_PHASE_FLAIL - 1.0F) * this.flailProgress();
    }

    private float flailProgress() {
        if (this.finalPhaseStartTick < 0) {
            return 0.0F;
        }
        float progress = Mth.clamp((this.elapsedTicks - this.finalPhaseStartTick) / (float) FLAIL_RAMP_TICKS,
                0.0F, 1.0F);
        return progress * progress * (3.0F - 2.0F * progress);
    }

    private float recoverFade() {
        if (!this.active) {
            return 0.0F;
        }
        if (this.recoverStartTick < 0) {
            return 1.0F;
        }
        float progress = Mth.clamp((this.elapsedTicks - this.recoverStartTick) / (float) RECOVER_TICKS,
                0.0F, 1.0F);
        return 1.0F - progress * progress * (3.0F - 2.0F * progress);
    }

    private double elapsedSeconds() {
        return (Util.getMillis() - this.startMillis) / 1000.0D;
    }

    private float headPulse() {
        return this.armPose == ArmPose.HEAD ? this.pulseAmount() : 0.0F;
    }

    private float bellySway(final int part) {
        boolean sways = this.armPose == ArmPose.BELLY || this.armPose == ArmPose.LIE
                || (this.armPose == ArmPose.NORMAL && this.lieProgress > 0.0F);
        if (!sways) {
            return 0.0F;
        }
        double t = this.elapsedSeconds();
        float standing = switch (part) {
            case RIGHT_X -> (float) (BELLY_SWAY_X * Math.sin(t * 2.3D) + BELLY_SWAY_X_FINE * Math.sin(t * 4.7D + 1.1D));
            case RIGHT_Z -> (float) (BELLY_SWAY_Z * Math.sin(t * 1.7D + 0.4D) + BELLY_SWAY_Z_FINE * Math.sin(t * 3.9D));
            case LEFT_X -> (float) (BELLY_SWAY_X * Math.sin(t * 2.1D + 2.2D) + BELLY_SWAY_X_FINE * Math.sin(t * 5.3D + 0.6D));
            default -> (float) (-BELLY_SWAY_Z * Math.sin(t * 1.9D + 2.8D) - BELLY_SWAY_Z_FINE * Math.sin(t * 4.3D + 1.4D));
        };
        float lying = switch (part) {
            case RIGHT_X -> (float) (LIE_SWAY_X * Math.sin(t * 3.1D) + LIE_SWAY_X_FINE * Math.sin(t * 7.3D + 1.1D)
                    + LIE_SWAY_X_FINER * Math.sin(t * 13.7D + 0.4D));
            case RIGHT_Z -> (float) (LIE_SWAY_Z * Math.sin(t * 2.7D + 0.6D) + LIE_SWAY_Z_FINE * Math.sin(t * 8.1D + 2.2D));
            case LEFT_X -> (float) (LIE_SWAY_X_FINE * Math.sin(t * 3.6D + 2.5D) + LIE_SWAY_X * Math.sin(t * 6.7D + 0.9D)
                    + LIE_SWAY_X_FINER * Math.sin(t * 11.3D + 1.7D));
            default -> (float) (-LIE_SWAY_Z * Math.sin(t * 3.3D + 2.3D) - LIE_SWAY_Z_FINE * Math.sin(t * 7.9D + 0.7D));
        };
        return Mth.lerp(this.lieProgress, standing, lying * this.flail());
    }

    private float pulseAmount() {
        if (!this.active) {
            return 0.0F;
        }

        float progress = (Util.getMillis() - this.pulseStartMillis) / PULSE_MILLIS;
        if (progress <= 0.0F || progress >= 1.0F) {
            return 0.0F;
        }
        float recover = this.recoverFade();
        if (recover <= 0.0F) {
            return 0.0F;
        }

        final float halfPi = (float) (Math.PI / 2.0);
        if (progress < 0.3F) {
            return Mth.sin(progress / 0.3F * halfPi) * recover;
        }
        return Mth.sin((1.0F - (progress - 0.3F) / 0.7F) * halfPi) * recover;
    }

    private void buildTimeline() {
        this.events.clear();
        this.armEvents.clear();
        int intervalTicks = Math.max(1, Math.round(INTERVAL_MS / 50.0F));
        int tick = Math.max(1, (int) Math.round(WAIT_SECONDS * 20.0D));
        int lastResetTick = tick;

        for (int phase = 0; phase < PHASES.size(); phase++) {
            Phase current = PHASES.get(phase);
            int phaseStart = tick;
            if (phase == PHASES.size() - 1) {
                this.finalPhaseStartTick = phaseStart;
            }
            int pauseTicks = (int) Math.round(current.pauseSeconds() * 20.0D);
            int phaseTicks = current.count() * intervalTicks + pauseTicks;
            if (phase == 0) {
                this.armEvents.add(new ArmEvent(phaseStart, ArmPose.BELLY));
            } else if (phase == 1) {
                int headIndex = (int) (current.count() * SECOND_PHASE_HEAD_FRACTION);
                int bellyIndex = (int) (current.count() * SECOND_PHASE_BELLY_FRACTION);
                this.armEvents.add(new ArmEvent(phaseStart + headIndex * intervalTicks, ArmPose.HEAD));
                this.armEvents.add(new ArmEvent(phaseStart + bellyIndex * intervalTicks, ArmPose.BELLY));
            }

            float tilt = 0.0F;
            for (int i = 0; i < current.count(); i++) {
                tilt = Math.min(HEAD_LIMIT_DEGREES, tilt + STEP_DEGREES);
                double progress = (double) (tick - phaseStart) / phaseTicks;
                this.events.add(new TimelineEvent(tick, -tilt, this.bodyLean.nextTarget(phase, progress)));
                tick += intervalTicks;
            }
            this.events.add(new TimelineEvent(tick, 0.0F, 0.0F));
            lastResetTick = tick;
            if (phase == 2) {
                this.armEvents.add(new ArmEvent(lastResetTick, ArmPose.LIE));
            }
            tick += pauseTicks;
        }

        this.armEvents.add(new ArmEvent(tick, ArmPose.NORMAL));
        this.recoverStartTick = tick;
        this.endTick = tick + RECOVER_TICKS;
        this.bodyLean.setEndSeconds(this.endTick * 0.05D);
    }

    private record Phase(int count, double pauseSeconds) {
    }

    private record TimelineEvent(int tick, float offset, float lean) {
    }

    private record ArmEvent(int tick, ArmPose pose) {
    }

    private enum ArmPose {
        NORMAL(0.0F, 0.0F, 0.0F, 0.0F, 0.0F),
        BELLY(-0.35F, -0.28F, -0.35F, 0.28F, 0.14F),
        HEAD(-2.95F, 0.22F, -2.95F, -0.22F, -0.10F),
        LIE(-0.32F, -0.08F, -0.20F, 0.03F, 0.0F);

        private final float[] values;

        ArmPose(final float rightX, final float rightZ, final float leftX, final float leftZ, final float bodyRot) {
            this.values = new float[] {rightX, rightZ, leftX, leftZ, bodyRot};
        }
    }
}
