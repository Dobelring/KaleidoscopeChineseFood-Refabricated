package com.bmt.kaleidoscope_chinesefood.item;

import com.bmt.kaleidoscope_chinesefood.KaleidoscopeChineseFood;
import com.github.ysbbbbbb.kaleidoscopecookery.api.item.ICustomEatEffect;
import com.github.ysbbbbbb.kaleidoscopecookery.block.food.FoodBiteBlock;
import com.github.ysbbbbbb.kaleidoscopecookery.config.ConfigGetter;
import com.github.ysbbbbbb.kaleidoscopecookery.item.quality.QualityFoodComponents;
import com.github.ysbbbbbb.kaleidoscopecookery.item.quality.QualityUtils;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import net.minecraft.util.Prediction;

/**
 * 碗装食物方块物品，行为对齐 cookery 的 BowlFoodBlockItem，但 Item id 使用本模组命名空间。
 * 26.1 Data Component Initializers：注册期组件未绑定，不得急切构造 ItemStack
 * （usingConvertsTo 因此存 Item 而非 ItemStack）。
 */
public class KCFBowlFoodBlockItem extends BlockItem implements ICustomEatEffect {
    private final QualityFoodComponents qualityComponents;
    private final Optional<Item> usingConvertsTo;

    public KCFBowlFoodBlockItem(Block block, FoodProperties properties, Consumable consumable,
                                @Nullable ItemLike usingConvertsTo, String name) {
        super(block, new Item.Properties().stacksTo(16).useBlockDescriptionPrefix()
                // 对齐 cookery BowlFoodBlockItem：声明使用后返还的容器（默认碗），getContainerItem/腌菜坛返还容器均依赖它
                .usingConvertsTo(usingConvertsTo == null ? Items.BOWL : usingConvertsTo.asItem())
                .food(properties, consumable)
                .setId(ResourceKey.create(net.minecraft.core.registries.Registries.ITEM,
                        KaleidoscopeChineseFood.id(name))));
        this.usingConvertsTo = usingConvertsTo == null ? Optional.empty() : Optional.of(usingConvertsTo.asItem());
        this.qualityComponents = new QualityFoodComponents(properties, consumable);
    }

    @Override
    public @Nullable FoodProperties modifyFoodProperties(ItemStack stack) {
        return this.qualityComponents.food(stack);
    }

    @Override
    public @Nullable Consumable modifyConsumables(ItemStack stack) {
        return this.qualityComponents.consumable(stack);
    }

    @Override
    public @NotNull ItemStack finishUsingItem(@NotNull ItemStack stack, @NotNull Level level, @NotNull LivingEntity entity) {
        if (level instanceof ServerLevel serverLevel && this.getBlock() instanceof FoodBiteBlock foodBiteBlock) {
            LootParams.Builder builder = new LootParams.Builder(serverLevel)
                    .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(entity.blockPosition()))
                    .withParameter(LootContextParams.TOOL, ItemStack.EMPTY)
                    .withOptionalParameter(LootContextParams.THIS_ENTITY, entity)
                    .withOptionalParameter(LootContextParams.BLOCK_ENTITY, null);
            BlockState state = foodBiteBlock.defaultBlockState().setValue(foodBiteBlock.getBites(), foodBiteBlock.getMaxBites());
            List<ItemStack> drops = getDrops(state, builder);
            drops.forEach(drop -> {
                if (drop.isEmpty()) {
                    return;
                }
                // 需要剔除 usingConvertsTo，因为已经给过了
                if (this.usingConvertsTo.isPresent() && drop.is(this.usingConvertsTo.get())) {
                    return;
                }
                if (entity instanceof Player player) {
                    player.getInventory().placeItemBackInInventory(drop, Prediction.PREDICTED);
                } else {
                    ItemEntity itemEntity = new ItemEntity(level, entity.getX(), entity.getY(), entity.getZ(), drop);
                    level.addFreshEntity(itemEntity);
                }
            });
        }
        return super.finishUsingItem(stack, level, entity);
    }

    private List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        if (state.getBlock().getLootTable().isEmpty()) {
            return Collections.emptyList();
        }
        ResourceKey<LootTable> resourcekey = state.getBlock().getLootTable().get();
        LootParams lootParams = params.withParameter(LootContextParams.BLOCK_STATE, state).create(LootContextParamSets.BLOCK);
        ServerLevel serverLevel = lootParams.getLevel();
        LootTable lootTable = serverLevel.getServer().reloadableRegistries().getLootTable(resourcekey);
        return lootTable.getRandomItems(lootParams);
    }

    @SuppressWarnings("deprecation")
    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext tooltip,
                                @NotNull TooltipDisplay tooltipDisplay, @NotNull Consumer<Component> consumer,
                                @NotNull TooltipFlag tooltipFlag) {
        Identifier id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        String key = "tooltip.%s.%s.maxim".formatted(id.getNamespace(), id.getPath());
        MutableComponent full = Component.translatable(key).withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC);
        // 先拿到纯文本，再按 \n 切
        String text = full.getString();
        for (String line : text.split("\n")) {
            if (!line.isEmpty()) {
                consumer.accept(Component.literal(line).withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
            } else {
                consumer.accept(CommonComponents.EMPTY);
            }
        }

        if (QualityUtils.hasQuality(stack)) {
            consumer.accept(QualityUtils.getQuality(stack).getTooltip());
        }
        if (ConfigGetter.Client.getShowFoodEffectTooltips()) {
            List<MobEffectInstance> effects = QualityUtils.getStatusEffects(modifyConsumables(stack));
            if (!effects.isEmpty()) {
                consumer.accept(CommonComponents.space());
                PotionContents.addPotionTooltip(effects, consumer, 1.0F, tooltip.tickRate());
            }
        }
    }
}
