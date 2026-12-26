package com.bmt.kaleidoscope_chinesefood.network;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import com.bmt.kaleidoscope_chinesefood.KaleidoscopeChineseFood;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record FirecrackerBurst(double x, double y, double z, int color) implements CustomPacketPayload {
    private static final int[] COLORS = {0xFF0000, 0xFF8000, 0xFFFF00, 0x00FF00, 0x00FFFF, 0x0000FF, 0x8000FF, 0xFF00FF};
    public static final Type<FirecrackerBurst> TYPE = new Type<>(KaleidoscopeChineseFood.id("firecracker_explosion"));
    public static final StreamCodec<RegistryFriendlyByteBuf, FirecrackerBurst> STREAM_CODEC = StreamCodec.of(
            (buf, msg) -> {
                buf.writeDouble(msg.x);
                buf.writeDouble(msg.y);
                buf.writeDouble(msg.z);
                buf.writeInt(msg.color);
            },
            buf -> new FirecrackerBurst(buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readInt()));

    public Type<FirecrackerBurst> type() { return TYPE; }

    public static void explode(ServerLevel level, Entity source, Entity owner, double x, double y, double z) {
        FirecrackerBurst burst = new FirecrackerBurst(x, y, z, COLORS[level.getRandom().nextInt(COLORS.length)]);
        for (var player : level.players()) {
            if (player.distanceToSqr(x, y, z) <= 64 * 64) ServerPlayNetworking.send(player, burst);
        }

        Vec3 center = new Vec3(x, y, z);
        AABB area = new AABB(x - 5, y - 5, z - 5, x + 5, y + 5, z + 5);
        var damageSource = level.damageSources().explosion(source, owner);
        for (LivingEntity mob : level.getEntitiesOfClass(LivingEntity.class, area, e -> e instanceof Enemy && e.isAlive())) {
            double distance = Math.sqrt(mob.distanceToSqr(center)) / 4.0;
            if (distance > 1.0) continue;
            double impact = (1.0 - distance) * ServerExplosion.getSeenPercent(center, mob);
            float damage = (int) ((impact * impact + impact) * 14.0 + 1.0);
            mob.hurtServer(level, damageSource, damage);
        }
    }
}
