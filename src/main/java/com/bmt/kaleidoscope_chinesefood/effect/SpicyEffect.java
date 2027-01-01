package com.bmt.kaleidoscope_chinesefood.effect;

import com.bmt.kaleidoscope_chinesefood.KaleidoscopeChineseFood;
import com.bmt.kaleidoscope_chinesefood.init.ModEffects;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.resources.ResourceLocation;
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
    private static final ResourceLocation BONUS = KaleidoscopeChineseFood.id("spicy");
    private static final AttachmentType<Long> ACTIVE_UNTIL = AttachmentRegistry.<Long>builder()
            .buildAndRegister(KaleidoscopeChineseFood.id("spicy_until"));
    private static final int DURATION = 15 * 20;

    public SpicyEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xEB4021);
    }

    public static boolean isActive(Player player) {
        return player.getAttributes().hasModifier(Attributes.MOVEMENT_SPEED, BONUS);
    }

    public static void onDamage(ServerLevel level, Player player) {
        var effect = player.getEffect(ModEffects.SPICY);
        if (effect == null || !player.isAlive()) return;

        long now = level.getGameTime();
        Long until = player.setAttached(ACTIVE_UNTIL, now + DURATION);
        if (until != null && until > now) return;

        applyBonus(player, effect.getAmplifier());
        level.playSound(null, player.blockPosition(), SoundEvents.FIRECHARGE_USE, player.getSoundSource(), 0.45F, 1.65F);
        for (int color : new int[]{0xFF381E, 0xFF9C21}) {
            level.sendParticles(new DustParticleOptions(net.minecraft.world.phys.Vec3.fromRGB24(color).toVector3f(), 0.65F), player.getX(), player.getY(0.4),
                    player.getZ(), 5, 0.35, 0.2, 0.35, 0.02);
        }
    }

    private static void applyBonus(Player player, int amplifier) {
        var operation = AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL;
        player.getAttribute(Attributes.MOVEMENT_SPEED).addOrUpdateTransientModifier(
                new AttributeModifier(BONUS, amplifier == 0 ? 0.2 : 0.3, operation));
        player.getAttribute(Attributes.ATTACK_SPEED).addOrUpdateTransientModifier(
                new AttributeModifier(BONUS, amplifier == 0 ? 0.2 : 0.35, operation));
        player.getAttribute(Attributes.BLOCK_BREAK_SPEED).addOrUpdateTransientModifier(
                new AttributeModifier(BONUS, amplifier == 0 ? 1.0 : 2.0, operation));
    }

    @Override
    public void onEffectAdded(LivingEntity entity, int amplifier) {
        entity.removeAttached(ACTIVE_UNTIL);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (!(entity.level() instanceof ServerLevel level)) return true;
        Long until = entity.getAttached(ACTIVE_UNTIL);
        if (until == null || !(entity instanceof Player player)) return true;

        if (level.getGameTime() >= until) {
            entity.removeAttached(ACTIVE_UNTIL);
            removeAttributeModifiers(player.getAttributes());
        } else if (!isActive(player)) {
            // 原版在效果升级或续期时会先移除旧属性。
            applyBonus(player, amplifier);
        }
        return true;
    }

    @Override
    public void removeAttributeModifiers(AttributeMap attributes) {
        if (attributes.hasModifier(Attributes.MOVEMENT_SPEED, BONUS)) {
            attributes.getInstance(Attributes.MOVEMENT_SPEED).removeModifier(BONUS);
            attributes.getInstance(Attributes.ATTACK_SPEED).removeModifier(BONUS);
            attributes.getInstance(Attributes.BLOCK_BREAK_SPEED).removeModifier(BONUS);
        }
    }
}
