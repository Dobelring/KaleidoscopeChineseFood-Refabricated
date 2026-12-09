package com.bmt.kaleidoscope_chinesefood.mixins;

import com.bmt.kaleidoscope_chinesefood.init.ModItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
public abstract class MobMixin {
    @Shadow @Final protected GoalSelector goalSelector;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void kcf$addCandiedSkewerTemptGoal(EntityType<? extends Mob> type, Level level, CallbackInfo ci) {
        if (!level.isClientSide() && type.getCategory().isFriendly() && (Object) this instanceof PathfinderMob mob
                && mob.getAttributes().hasAttribute(Attributes.TEMPT_RANGE)) {
            this.goalSelector.addGoal(3, new TemptGoal(mob, 1.0, stack -> stack.is(ModItems.CANDIED_GOLDEN_APPLE_SKEWER), false));
        }
    }
}
