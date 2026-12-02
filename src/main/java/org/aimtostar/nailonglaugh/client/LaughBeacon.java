package org.aimtostar.nailonglaugh.client;

import java.util.UUID;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

final class LaughBeacon {
    private static final int SEARCH_RADIUS = 5;
    private static final double INTERACTION_MARGIN = 0.0D;

    private enum Event {
        START,
        STOP
    }

    private LaughBeacon() {
    }

    static void sendStart() {
        sendEvent(Event.START);
    }

    static void sendStop() {
        sendEvent(Event.STOP);
    }

    private static void sendEvent(final Event event) {
        if (!SyncConfig.syncEnabled()) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        ClientLevel level = minecraft.level;
        ClientPacketListener connection = minecraft.getConnection();
        if (player == null || level == null || connection == null) {
            return;
        }

        UUID uuid = player.getUUID();
        int[] symbols = {
            LaughProtocol.handshakeSymbol0(uuid),
            LaughProtocol.handshakeSymbol1(uuid),
            event == Event.START
                    ? LaughProtocol.startSymbol(uuid)
                    : LaughProtocol.stopSymbol(uuid)
        };

        GameType gameType = minecraft.gameMode != null ? minecraft.gameMode.getPlayerMode() : null;
        boolean canStart = gameType != null && gameType.isSurvival();

        BlockPos[] positions = findPositions(level, player, symbols, canStart);
        if (positions == null) {
            canStart = false;
            positions = findPositions(level, player, symbols, false);
            if (positions == null) {
                return;
            }
        }

        for (BlockPos position : positions) {
            if (canStart) {
                connection.send(new ServerboundPlayerActionPacket(
                        ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK, position, Direction.DOWN));
            }
            connection.send(new ServerboundPlayerActionPacket(
                    ServerboundPlayerActionPacket.Action.ABORT_DESTROY_BLOCK, position, Direction.DOWN));
        }
    }

    private static BlockPos[] findPositions(
            final ClientLevel level, final LocalPlayer player, final int[] symbols, final boolean airOnly) {
        BlockPos[] positions = new BlockPos[symbols.length];
        for (int i = 0; i < symbols.length; i++) {
            positions[i] = findPosition(level, player, symbols[i], airOnly);
            if (positions[i] == null) {
                return null;
            }
        }
        return positions;
    }

    private static BlockPos findPosition(
            final ClientLevel level, final LocalPlayer player, final int symbol, final boolean airOnly) {
        BlockPos feet = player.blockPosition();
        /*? if >=26.1 {*/
        int minY = level.getMinY();
        int maxY = level.getMaxY();
        /*?}*/
        /*? if <26.1 {*/
        /*int minY = level.getMinBuildHeight();
        int maxY = level.getMaxBuildHeight();*/
        /*?}*/
        for (int radius = 0; radius <= SEARCH_RADIUS; radius++) {
            for (int dy = -radius; dy <= radius; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    for (int dx = -radius; dx <= radius; dx++) {
                        if (Math.max(Math.abs(dx), Math.max(Math.abs(dy), Math.abs(dz))) != radius) {
                            continue;
                        }
                        BlockPos candidate = feet.offset(dx, dy, dz);
                        if (candidate.getY() < minY || candidate.getY() > maxY) {
                            continue;
                        }
                        if (LaughProtocol.symbolAt(candidate) != symbol) {
                            continue;
                        }
                        if (airOnly && !level.getBlockState(candidate).isAir()) {
                            continue;
                        }
                        if (!canInteract(player, candidate)) {
                            continue;
                        }
                        return candidate;
                    }
                }
            }
        }
        return null;
    }

    private static boolean canInteract(final LocalPlayer player, final BlockPos position) {
        /*? if >=26.1 {*/
        return player.isWithinBlockInteractionRange(position, INTERACTION_MARGIN);
        /*?}*/
        /*? if >=1.21.1 && <26.1 {*/
        /*return player.canInteractWithBlock(position, INTERACTION_MARGIN);*/
        /*?}*/
        /*? if <1.21.1 {*/
        /*return player.getEyePosition().distanceToSqr(Vec3.atCenterOf(position)) <= 4.5D * 4.5D;*/
        /*?}*/
    }
}
