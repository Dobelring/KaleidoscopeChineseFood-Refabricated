package com.bmt.kaleidoscope_chinesefood.event;

import com.bmt.kaleidoscope_chinesefood.KaleidoscopeChineseFood;
import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import com.bmt.kaleidoscope_chinesefood.init.ModEffects;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

public class FoodEventHandler {
    private static final float MAX_ABSORPTION = 60.0F;
    private static final AttachmentType<Float> SHIELD = AttachmentRegistry.createPersistent(
            KaleidoscopeChineseFood.id("shield_absorption"), Codec.FLOAT);
    private static final AttachmentType<Float> PRE_DAMAGE = AttachmentRegistry.create(
            KaleidoscopeChineseFood.id("pre_damage_absorption"));

    public static void register() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> setMaxAbsorption(handler.player));

        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            setMaxAbsorption(newPlayer);
            if (!alive) {
                clearShieldAbsorption(newPlayer);
            }
        });

        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (!entity.level().isClientSide()) {
                if (entity instanceof Player player && player.hasEffect(ModEffects.SATURATION_SHIELD)) {
                    float ourAbsorption = getShieldAbsorption(player);
                    if (ourAbsorption > 0.0F) {
                        player.setAttached(PRE_DAMAGE, player.getAbsorptionAmount());
                    }
                }
            }
            return true;
        });

        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damageTaken, blocked) -> {
            if (!entity.level().isClientSide()) {
                if (entity instanceof Player player) {
                    Float absorptionBefore = player.removeAttached(PRE_DAMAGE);
                    if (absorptionBefore != null) {
                        float absorptionAfter = player.getAbsorptionAmount();
                        float absorbedDamage = absorptionBefore - absorptionAfter;
                        if (absorbedDamage > 0.0F) {
                            float ourAbsorption = getShieldAbsorption(player);
                            float newOurAbsorption = Math.max(0.0F, ourAbsorption - absorbedDamage);
                            setShieldAbsorption(player, newOurAbsorption);
                        }
                    }
                }
            }
        });
    }

    public static void onFinishEating(Player player, int before, int nutrition) {
        MobEffectInstance effect = player.getEffect(ModEffects.SATURATION_SHIELD);
        int overflow = before + nutrition - 20;
        if (effect == null || overflow <= 0) {
            return;
        }
        float previous = player.getAbsorptionAmount();
        float ours = Math.min(previous, getShieldAbsorption(player));
        float gain = Math.min(overflow * (0.5F + effect.getAmplifier()), MAX_ABSORPTION - ours);
        player.setAbsorptionAmount(previous + gain);
        setShieldAbsorption(player, ours + player.getAbsorptionAmount() - previous);
    }

    public static void onPlayerTick(Player player) {
        if (!player.level().isClientSide() && getShieldAbsorption(player) > 0
                && !player.hasEffect(ModEffects.SATURATION_SHIELD)) {
            clearShieldAbsorption(player);
            player.removeAttached(PRE_DAMAGE);
        }
    }

    private static void setMaxAbsorption(Player player) {
        AttributeInstance maxAbsorption = player.getAttribute(Attributes.MAX_ABSORPTION);
        if (maxAbsorption != null && maxAbsorption.getBaseValue() < 60.0) {
            maxAbsorption.setBaseValue(60.0);
        }
    }

    private static void clearShieldAbsorption(Player player) {
        float ourAbsorption = getShieldAbsorption(player);
        if (ourAbsorption > 0.0F) {
            float newAbsorption = Math.max(0.0F, player.getAbsorptionAmount() - ourAbsorption);
            player.setAbsorptionAmount(newAbsorption);
            player.removeAttached(SHIELD);
        }
    }

    private static float getShieldAbsorption(Player player) {
        return player.getAttachedOrElse(SHIELD, 0.0F);
    }

    private static void setShieldAbsorption(Player player, float value) {
        player.setAttached(SHIELD, value);
    }
}
