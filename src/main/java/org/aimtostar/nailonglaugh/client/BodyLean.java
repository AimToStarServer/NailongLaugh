package org.aimtostar.nailonglaugh.client;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

final class BodyLean {
    private static final float MAX_FORWARD_RADIANS = (float) Math.toRadians(40.0D);
    private static final float MAX_BACKWARD_RADIANS = (float) Math.toRadians(20.0D);
    private static final float MIN_AMPLITUDE_FRACTION = 0.55F;
    private static final float WOBBLE_RADIANS = (float) Math.toRadians(5.0D);
    private static final float WOBBLE_BIAS_RADIANS = (float) Math.toRadians(1.5D);
    private static final double FADE_IN_SECONDS = 0.8D;
    private static final double FADE_OUT_SECONDS = 0.6D;

    private final RandomSource random;
    private final float wobblePhaseA;
    private final float wobblePhaseB;
    private final float wobblePhaseC;
    private double endSeconds = Double.MAX_VALUE;

    BodyLean(final int seed) {
        this.random = RandomSource.create(seed * 0x9E3779B97F4A7C15L + 0x632BE59BD9B4E019L);
        this.wobblePhaseA = this.random.nextFloat() * Mth.TWO_PI;
        this.wobblePhaseB = this.random.nextFloat() * Mth.TWO_PI;
        this.wobblePhaseC = this.random.nextFloat() * Mth.TWO_PI;
    }

    void setEndSeconds(final double endSeconds) {
        this.endSeconds = endSeconds;
    }

    float nextTarget(final int phaseIndex, final double progress) {
        return switch (phaseIndex) {
            case 0 -> {
                if (progress < 0.5D) {
                    yield this.pick(-MAX_BACKWARD_RADIANS);
                }
                if (progress < 0.75D) {
                    yield this.pick(MAX_FORWARD_RADIANS);
                }
                yield progress < 0.9D ? this.pick(-MAX_BACKWARD_RADIANS) : 0.0F;
            }
            case 1 -> progress < 0.2D ? this.pick(MAX_FORWARD_RADIANS) : 0.0F;
            case 2 -> {
                if (progress < 0.2D) {
                    yield this.pick(MAX_FORWARD_RADIANS);
                }
                yield progress < 0.9D ? this.pick(-MAX_BACKWARD_RADIANS) : 0.0F;
            }
            default -> 0.0F;
        };
    }

    private float pick(final float signedMax) {
        float magnitude = Math.abs(signedMax) * (MIN_AMPLITUDE_FRACTION + (1.0F - MIN_AMPLITUDE_FRACTION) * this.random.nextFloat());
        return Math.copySign(magnitude, signedMax);
    }

    float wobble(final double seconds) {
        float value = 0.62F * Mth.sin((float) (seconds * 1.15D) + this.wobblePhaseA)
                + 0.38F * Mth.sin((float) (seconds * 2.35D) + this.wobblePhaseB)
                + 0.15F * Mth.sin((float) (seconds * 4.70D) + this.wobblePhaseC);
        return WOBBLE_BIAS_RADIANS + WOBBLE_RADIANS * value;
    }

    float fade(final double seconds) {
        float fadeIn = smoothstep((float) Mth.clamp(seconds / FADE_IN_SECONDS, 0.0D, 1.0D));
        float fadeOut = this.endSeconds == Double.MAX_VALUE
                ? 1.0F
                : smoothstep((float) Mth.clamp((this.endSeconds - seconds) / FADE_OUT_SECONDS, 0.0D, 1.0D));
        return fadeIn * fadeOut;
    }

    private static float smoothstep(final float t) {
        return t * t * (3.0F - 2.0F * t);
    }
}
