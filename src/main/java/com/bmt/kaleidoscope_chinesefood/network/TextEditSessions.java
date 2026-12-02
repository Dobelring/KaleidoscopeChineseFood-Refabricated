package com.bmt.kaleidoscope_chinesefood.network;

import com.bmt.kaleidoscope_chinesefood.block.entity.IWallTextBlockEntity;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Tracks the single wall-text editor opened by each player on the server. */
final class TextEditSessions {
    private static final int EDIT_TIMEOUT = 20 * 60 * 5;
    private static final Map<UUID, Session> SESSIONS = new HashMap<>();

    private TextEditSessions() {
    }

    static boolean open(ServerPlayer player, BlockPos pos) {
        clear(player);
        BlockEntity target = getAllowedTarget(player, pos);
        if (!(target instanceof IWallTextBlockEntity)) {
            return false;
        }
        SESSIONS.put(player.getUUID(), new Session(target, player.level().getGameTime() + EDIT_TIMEOUT));
        return true;
    }

    static void submit(ServerPlayer player, BlockPos pos, String text) {
        Session session = SESSIONS.get(player.getUUID());
        if (session == null) {
            return;
        }
        Level level = player.level();
        if (session.target().getLevel() != level || session.expiresAt() <= level.getGameTime()) {
            clear(player);
            return;
        }
        if (getAllowedTarget(player, pos) != session.target()) {
            return;
        }
        clear(player);
        IWallTextBlockEntity target = (IWallTextBlockEntity) session.target();
        String safe = text.replace("\r", "").replace("\n", "");
        int max = target.getMaxChars();
        if (safe.length() > max) {
            int end = max > 0 && Character.isHighSurrogate(safe.charAt(max - 1)) ? max - 1 : max;
            safe = safe.substring(0, end);
        }
        target.setText(safe);
    }

    static void clear(ServerPlayer player) {
        SESSIONS.remove(player.getUUID());
    }

    private static BlockEntity getAllowedTarget(ServerPlayer player, BlockPos pos) {
        Level level = player.level();
        if (player.isSpectator() || !player.getAbilities().mayBuild || !level.isLoaded(pos)
                || player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) > 64.0
                || !level.mayInteract(player, pos)) {
            return null;
        }
        return level.getBlockEntity(pos);
    }

    private record Session(BlockEntity target, long expiresAt) {
    }
}
