package com.bmt.kaleidoscope_chinesefood.event;

import com.bmt.kaleidoscope_chinesefood.KaleidoscopeChineseFood;
import com.bmt.kaleidoscope_chinesefood.init.ModItems;
import com.mojang.serialization.Codec;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/**
 * 中秋登录礼（官方 1.1.13 新增）：活动期（各年中秋起 3 天）内每天首次登录送一个月饼，
 * 并授予 mid_autumn_festival 进度、发金色祝福消息。
 * 官方 NeoForge 版把领取标记存 PlayerPersisted（跨死亡/重登），Fabric 无等价物，
 * 这里改用主世界 SavedData 按玩家 UUID 记录。26.x 的存储是 SavedDataType(Identifier,
 * Supplier, Codec, DataFixTypes) 记录 + Codec 序列化；DataFixTypes 必须给真实枚举值
 * （读存档路径会对它调 update，存档版本恒等时 DFU 空跑、不碰我们的数据）。
 */
public class MidAutumnEventHandler {
    private static final Map<Integer, LocalDate> MID_AUTUMN_DATES = Map.ofEntries(
            Map.entry(2026, LocalDate.of(2026, 9, 25)),
            Map.entry(2027, LocalDate.of(2027, 9, 15)),
            Map.entry(2028, LocalDate.of(2028, 10, 3)),
            Map.entry(2029, LocalDate.of(2029, 9, 22)),
            Map.entry(2030, LocalDate.of(2030, 9, 12)),
            Map.entry(2031, LocalDate.of(2031, 10, 1)),
            Map.entry(2032, LocalDate.of(2032, 9, 19)),
            Map.entry(2033, LocalDate.of(2033, 9, 8)),
            Map.entry(2034, LocalDate.of(2034, 9, 27)),
            Map.entry(2035, LocalDate.of(2035, 9, 16)),
            Map.entry(2036, LocalDate.of(2036, 10, 4)),
            Map.entry(2037, LocalDate.of(2037, 9, 24)),
            Map.entry(2038, LocalDate.of(2038, 9, 13)),
            Map.entry(2039, LocalDate.of(2039, 10, 2)),
            Map.entry(2040, LocalDate.of(2040, 9, 20)),
            Map.entry(2041, LocalDate.of(2041, 9, 10)),
            Map.entry(2042, LocalDate.of(2042, 9, 28)),
            Map.entry(2043, LocalDate.of(2043, 9, 17)),
            Map.entry(2044, LocalDate.of(2044, 10, 5)),
            Map.entry(2045, LocalDate.of(2045, 9, 25)),
            Map.entry(2046, LocalDate.of(2046, 9, 15)),
            Map.entry(2047, LocalDate.of(2047, 10, 4)),
            Map.entry(2048, LocalDate.of(2048, 9, 22)),
            Map.entry(2049, LocalDate.of(2049, 9, 11)),
            Map.entry(2050, LocalDate.of(2050, 9, 30))
    );
    private static final Set<LocalDate> NEW_YEAR_EVE = Set.of(
            LocalDate.of(2027, 2, 5), LocalDate.of(2028, 1, 25), LocalDate.of(2029, 2, 12),
            LocalDate.of(2030, 2, 2), LocalDate.of(2031, 1, 22), LocalDate.of(2032, 2, 10));
    private static final int FESTIVAL_DAYS = 3;
    private static final int GRANT_DELAY_TICKS = 60;
    private static final SavedDataType<MidAutumnClaimData> CLAIM_DATA = new SavedDataType<>(
            KaleidoscopeChineseFood.id("mid_autumn"),
            MidAutumnClaimData::new,
            MidAutumnClaimData.CODEC,
            DataFixTypes.SAVED_DATA_RANDOM_SEQUENCES
    );
    private static final Set<UUID> PENDING_PLAYERS = ConcurrentHashMap.newKeySet();

    public static void register() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> onPlayerLoggedIn(handler.player));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> PENDING_PLAYERS.remove(handler.player.getUUID()));
        ServerTickEvents.END_SERVER_TICK.register(MidAutumnEventHandler::onServerTick);
    }

    private static void onPlayerLoggedIn(ServerPlayer player) {
        LocalDate today = LocalDate.now();
        if (isInFestival(today) || NEW_YEAR_EVE.contains(today)) {
            String todayKey = today.format(DateTimeFormatter.BASIC_ISO_DATE);
            if (!todayKey.equals(getClaimedKey(player))) {
                PENDING_PLAYERS.add(player.getUUID());
            }
        }
    }

    private static void onServerTick(MinecraftServer server) {
        if (PENDING_PLAYERS.isEmpty()) {
            return;
        }
        // 迭代副本：DISCONNECT 事件可能在同一 tick 内修改集合
        for (UUID uuid : new ArrayList<>(PENDING_PLAYERS)) {
            ServerPlayer player = server.getPlayerList().getPlayer(uuid);
            if (player == null) {
                PENDING_PLAYERS.remove(uuid);
                continue;
            }
            if (player.tickCount < GRANT_DELAY_TICKS) {
                continue;
            }
            PENDING_PLAYERS.remove(uuid);
            LocalDate today = LocalDate.now();
            if (isInFestival(today) || NEW_YEAR_EVE.contains(today)) {
                String todayKey = today.format(DateTimeFormatter.BASIC_ISO_DATE);
                if (!todayKey.equals(getClaimedKey(player))) {
                    setClaimedKey(player, todayKey);
                    boolean newYear = NEW_YEAR_EVE.contains(today);
                    ItemStack gift = newYear ? com.bmt.kaleidoscope_chinesefood.crafting.NewYearFireworkStarRecipe.gift() : new ItemStack(ModItems.MOONCAKE);
                    if (!player.getInventory().add(gift)) {
                        player.drop(gift, false, Prediction.PREDICTED);
                    }
                    if (!newYear) grantAdvancement(player);
                    player.sendSystemMessage(Component.translatable(newYear ? "message.kaleidoscope_chinesefood.new_year_eve_gift" : "message.kaleidoscope_chinesefood.mid_autumn_gift").withStyle(ChatFormatting.GOLD));
                }
            }
        }
    }

    private static boolean isInFestival(LocalDate today) {
        LocalDate midAutumn = MID_AUTUMN_DATES.get(today.getYear());
        return midAutumn != null && !today.isBefore(midAutumn) && today.isBefore(midAutumn.plusDays(FESTIVAL_DAYS));
    }

    private static void grantAdvancement(ServerPlayer player) {
        AdvancementHolder advancement = player.level().getServer().getAdvancements().get(KaleidoscopeChineseFood.id("mid_autumn_festival"));
        if (advancement != null) {
            PlayerAdvancements advancements = player.getAdvancements();
            AdvancementProgress progress = advancements.getOrStartProgress(advancement);
            if (!progress.isDone()) {
                for (String criterion : progress.getRemainingCriteria()) {
                    advancements.award(advancement, criterion);
                }
            }
        }
    }

    private static String getClaimedKey(ServerPlayer player) {
        return claimData(player.level().getServer()).claimed.get(player.getUUID());
    }

    private static void setClaimedKey(ServerPlayer player, String todayKey) {
        MidAutumnClaimData data = claimData(player.level().getServer());
        data.claimed.put(player.getUUID(), todayKey);
        data.setDirty();
    }

    private static MidAutumnClaimData claimData(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(CLAIM_DATA);
    }

    public static class MidAutumnClaimData extends SavedData {
        public static final Codec<MidAutumnClaimData> CODEC = Codec.unboundedMap(Codec.STRING, Codec.STRING)
                .xmap(MidAutumnClaimData::fromRaw, MidAutumnClaimData::toRaw);

        final Map<UUID, String> claimed;

        public MidAutumnClaimData() {
            this(new HashMap<>());
        }

        public MidAutumnClaimData(Map<UUID, String> claimed) {
            this.claimed = claimed;
        }

        private static MidAutumnClaimData fromRaw(Map<String, String> raw) {
            Map<UUID, String> map = new HashMap<>();
            for (Map.Entry<String, String> entry : raw.entrySet()) {
                try {
                    map.put(UUID.fromString(entry.getKey()), entry.getValue());
                } catch (IllegalArgumentException ignored) {
                    // UUID 键损坏时跳过该条
                }
            }
            return new MidAutumnClaimData(map);
        }

        private static Map<String, String> toRaw(MidAutumnClaimData data) {
            Map<String, String> map = new HashMap<>();
            for (Map.Entry<UUID, String> entry : data.claimed.entrySet()) {
                map.put(entry.getKey().toString(), entry.getValue());
            }
            return map;
        }
    }
}
