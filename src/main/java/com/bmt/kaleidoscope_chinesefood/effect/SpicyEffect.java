package com.bmt.kaleidoscope_chinesefood.effect;

import com.bmt.kaleidoscope_chinesefood.init.ModEffects;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

public final class SpicyEffect extends MobEffect {
    private static final UUID BONUS = UUID.fromString("369191b3-acc2-4bfc-ab6d-5b0bf353b334");
    private static final Map<Player, Long> ACTIVE_UNTIL = new WeakHashMap<>();
    private static final int DURATION = 15 * 20;

    public SpicyEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xEB4021);
    }

    public static boolean isActive(Player player) {
        return player.getAttribute(Attributes.MOVEMENT_SPEED).getModifier(BONUS) != null;
    }

    public static void onDamage(ServerLevel level, Player player) {
        var effect = player.getEffect(ModEffects.SPICY);
        if (effect == null || !player.isAlive()) return;

        long now = level.getGameTime();
        Long until = ACTIVE_UNTIL.put(player, now + DURATION);
        if (until != null && until > now) return;

        if (!isActive(player)) applyBonus(player, effect.getAmplifier());
        level.playSound(null, player.blockPosition(), SoundEvents.FIRECHARGE_USE, player.getSoundSource(), 0.45F, 1.65F);
        for (int color : new int[]{0xFF381E, 0xFF9C21}) {
            level.sendParticles(new DustParticleOptions(net.minecraft.world.phys.Vec3.fromRGB24(color).toVector3f(), 0.65F), player.getX(), player.getY(0.4),
                    player.getZ(), 5, 0.35, 0.2, 0.35, 0.02);
        }
    }

    private static void applyBonus(Player player, int amplifier) {
        var operation = AttributeModifier.Operation.MULTIPLY_TOTAL;
        player.getAttribute(Attributes.MOVEMENT_SPEED).addTransientModifier(
                new AttributeModifier(BONUS, "spicy", amplifier == 0 ? 0.2 : 0.3, operation));
        player.getAttribute(Attributes.ATTACK_SPEED).addTransientModifier(
                new AttributeModifier(BONUS, "spicy", amplifier == 0 ? 0.2 : 0.35, operation));
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (!(entity instanceof Player player) || !(entity.level() instanceof ServerLevel level)) return;
        Long until = ACTIVE_UNTIL.get(player);
        if (until == null) return;

        if (level.getGameTime() >= until) {
            ACTIVE_UNTIL.remove(player);
            removeAttributeModifiers(player, player.getAttributes(), amplifier);
        } else if (!isActive(player)) {
            // 原版在效果升级或续期时会先移除旧属性。
            applyBonus(player, amplifier);
        }
    }

    @Override
    public void removeAttributeModifiers(LivingEntity entity, AttributeMap attributes, int amplifier) {
        if (!(entity instanceof Player player)) return;
        // 升级和续期时保留触发时间，真正移除效果时再清除。
        if (!player.hasEffect(ModEffects.SPICY)) ACTIVE_UNTIL.remove(player);
        attributes.getInstance(Attributes.MOVEMENT_SPEED).removeModifier(BONUS);
        attributes.getInstance(Attributes.ATTACK_SPEED).removeModifier(BONUS);
    }
}
