package org.aimtostar.nailonglaugh.client;

import java.util.UUID;

import net.minecraft.core.BlockPos;

final class LaughProtocol {
    static final int DESTROY_RESET_PROGRESS = 0xFF;

    private static final int SYMBOL_MOD = 4;
    private static final int SYMBOL_COUNT = 64;
    private static final int START_BASE = 17;
    private static final int STOP_BASE = 46;

    private LaughProtocol() {
    }

    static boolean isResetProgress(final int progress) {
        return (progress & 0xFF) == DESTROY_RESET_PROGRESS;
    }

    static int symbolAt(final BlockPos position) {
        int x = Math.floorMod(position.getX(), SYMBOL_MOD);
        int y = Math.floorMod(position.getY(), SYMBOL_MOD);
        int z = Math.floorMod(position.getZ(), SYMBOL_MOD);
        return x | (y << 2) | (z << 4);
    }

    static int handshakeSymbol0(final UUID uuid) {
        return hashSymbol(uuid, 0x1234ABCDL);
    }

    static int handshakeSymbol1(final UUID uuid) {
        int value = hashSymbol(uuid, 0x5678EF01L);
        if (value == handshakeSymbol0(uuid)) {
            value = (value + 1) % SYMBOL_COUNT;
        }
        return value;
    }

    static int startSymbol(final UUID uuid) {
        return resolveSymbol(uuid, START_BASE);
    }

    static int stopSymbol(final UUID uuid) {
        return resolveSymbol(uuid, STOP_BASE, startSymbol(uuid));
    }

    private static int resolveSymbol(final UUID uuid, final int base, final int... forbidden) {
        int handshake0 = handshakeSymbol0(uuid);
        int handshake1 = handshakeSymbol1(uuid);
        int candidate = Math.floorMod(base, SYMBOL_COUNT);
        for (int attempt = 0; attempt < SYMBOL_COUNT; attempt++) {
            if (candidate != handshake0 && candidate != handshake1 && !contains(forbidden, candidate)) {
                return candidate;
            }
            candidate = (candidate + 1) % SYMBOL_COUNT;
        }
        throw new IllegalStateException("Unable to derive a free symbol for " + uuid);
    }

    private static boolean contains(final int[] values, final int candidate) {
        for (int value : values) {
            if (value == candidate) {
                return true;
            }
        }
        return false;
    }

    private static int hashSymbol(final UUID uuid, final long salt) {
        long hash = uuid.getMostSignificantBits() * 0x9E3779B97F4A7C15L
                + uuid.getLeastSignificantBits() * 0xC2B2AE3D27D4EB4FL
                + salt;
        hash ^= hash >>> 33;
        hash *= 0xFF51AFD7ED558CCDL;
        hash ^= hash >>> 33;
        hash *= 0xC4CEB9FE1A85EC53L;
        hash ^= hash >>> 33;
        return (int) Math.floorMod(hash, (long) SYMBOL_COUNT);
    }
}
