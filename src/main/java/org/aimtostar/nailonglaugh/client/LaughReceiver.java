package org.aimtostar.nailonglaugh.client;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundBlockDestructionPacket;
/*? if >=26.1 {*/
import net.minecraft.util.Util;
/*?}*/
/*? if <26.1 {*/
/*import net.minecraft.Util;*/
/*?}*/
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public final class LaughReceiver {
    public static final LaughReceiver INSTANCE = new LaughReceiver();

    private static final long SEQUENCE_TIMEOUT_MILLIS = 500L;
    private static final long DECODER_EXPIRE_MILLIS = 60_000L;
    private static final int DECODER_PRUNE_THRESHOLD = 64;
    private static final long DUPLICATE_WINDOW_MILLIS = 200L;

    private final Map<UUID, Decoder> decoders = new HashMap<>();

    private int lastPacketId = Integer.MIN_VALUE;
    private int lastPacketProgress = Integer.MIN_VALUE;
    private BlockPos lastPacketPosition;
    private long lastPacketMillis;

    private LaughReceiver() {
    }

    public void handle(final ClientboundBlockDestructionPacket packet) {
        if (!SyncConfig.syncEnabled() || !LaughProtocol.isResetProgress(packet.getProgress())) {
            return;
        }

        BlockPos position = packet.getPos();
        long now = Util.getMillis();
        if (packet.getId() == this.lastPacketId
                && packet.getProgress() == this.lastPacketProgress
                && position.equals(this.lastPacketPosition)
                && now - this.lastPacketMillis <= DUPLICATE_WINDOW_MILLIS) {
            return;
        }
        this.lastPacketId = packet.getId();
        this.lastPacketProgress = packet.getProgress();
        this.lastPacketPosition = position;
        this.lastPacketMillis = now;

        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null) {
            return;
        }

        Entity entity = level.getEntity(packet.getId());
        if (!(entity instanceof Player player) || player == minecraft.player) {
            return;
        }

        UUID uuid = player.getUUID();
        int handshake0 = LaughProtocol.handshakeSymbol0(uuid);
        int handshake1 = LaughProtocol.handshakeSymbol1(uuid);
        int symbol = LaughProtocol.symbolAt(position);

        Decoder decoder = this.decoders.computeIfAbsent(uuid, key -> new Decoder());
        decoder.lastSeenMillis = now;
        this.pruneDecoders(now);

        if (now - decoder.lastMillis > SEQUENCE_TIMEOUT_MILLIS) {
            decoder.stage = 0;
        }

        switch (decoder.stage) {
            case 0 -> {
                if (symbol == handshake0) {
                    decoder.stage = 1;
                    decoder.lastMillis = now;
                }
            }
            case 1 -> {
                if (symbol == handshake1) {
                    decoder.stage = 2;
                    decoder.lastMillis = now;
                } else if (symbol == handshake0) {
                    decoder.lastMillis = now;
                }
            }
            default -> {
                if (symbol == LaughProtocol.startSymbol(uuid)) {
                    decoder.lastMillis = now;
                    this.onStart(player);
                } else if (symbol == LaughProtocol.stopSymbol(uuid)) {
                    decoder.lastMillis = now;
                    this.onStop(player);
                }
            }
        }
    }

    public void clear() {
        this.decoders.clear();
        this.lastPacketId = Integer.MIN_VALUE;
        this.lastPacketProgress = Integer.MIN_VALUE;
        this.lastPacketPosition = null;
    }

    private void pruneDecoders(final long now) {
        if (this.decoders.size() <= DECODER_PRUNE_THRESHOLD) {
            return;
        }
        this.decoders.entrySet().removeIf(
                entry -> now - entry.getValue().lastSeenMillis > DECODER_EXPIRE_MILLIS);
    }

    private void onStart(final Player player) {
        LaughAnimationManager.INSTANCE.startRemote(player.getId(), LaughSounds.forRemotePlayer(player));
    }

    private void onStop(final Player player) {
        LaughAnimationManager.INSTANCE.stopRemote(player.getId());
    }

    private static final class Decoder {
        private int stage;
        private long lastMillis;
        private long lastSeenMillis;
    }
}
