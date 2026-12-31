package com.bmt.kaleidoscope_chinesefood.block.entity;

import com.bmt.kaleidoscope_chinesefood.crafting.MortarInput;
import com.bmt.kaleidoscope_chinesefood.crafting.MortarRecipe;
import com.bmt.kaleidoscope_chinesefood.init.ModBlockEntities;
import com.bmt.kaleidoscope_chinesefood.init.ModRecipes;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems;
import com.github.ysbbbbbb.kaleidoscopecookery.item.quality.Quality;
import com.github.ysbbbbbb.kaleidoscopecookery.item.quality.QualityUtils;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

public final class MortarBlockEntity extends BlockEntity {
    public static final int HIT_INTERVAL = 6;
    private final List<ItemStack> ingredients = new ArrayList<>(MortarRecipe.CAPACITY);
    private @Nullable ResourceKey<Recipe<?>> locked;
    private ItemStack preview = ItemStack.EMPTY;
    private ItemStack rice = ItemStack.EMPTY;
    private int hits;
    private int target;
    private long lastHit = -HIT_INTERVAL;

    public MortarBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MORTAR, pos, state);
    }

    public List<ItemStack> ingredients() { return List.copyOf(ingredients); }
    public ItemStack preview() { return preview; }
    public ItemStack rice() { return rice; }
    public int hits() { return hits; }
    public int target() { return target; }
    public long lastHit() { return lastHit; }
    public boolean ready() { return target > 0 && hits == target && rice.isEmpty(); }

    public void interact(ServerLevel server, Player player) {
        ItemStack held = player.getMainHandItem();
        if (held.isEmpty() && player.isShiftKeyDown()) {
            if (!rice.isEmpty()) {
                give(player, rice);
                rice = ItemStack.EMPTY;
                hits = target;
            } else if (locked != null) {
                unlock();
            } else if (!ingredients.isEmpty()) {
                give(player, ingredients.removeLast());
            } else return;
            sound(server, SoundEvents.ITEM_FRAME_REMOVE_ITEM, 1);
        } else if (locked == null && !held.isEmpty()) {
            if (ingredients.size() >= MortarRecipe.CAPACITY) {
                hint(player, "full");
                return;
            }
            if (server.recipeAccess().getAllOfType(ModRecipes.MORTAR_TYPE).stream()
                    .noneMatch(h -> h.value().ingredients().stream().anyMatch(i -> i.test(held)))) {
                hint(player, "invalid");
                return;
            }
            ingredients.add(held.consumeAndReturn(1, player));
            sound(server, SoundEvents.ITEM_FRAME_ADD_ITEM, 1);
        } else if (ingredients.isEmpty()) {
            hint(player, "empty");
            return;
        } else {
            if (!process(server, player, held)) return;
        }
        setChanged();
        server.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    private boolean process(ServerLevel server, Player player, ItemStack held) {
        RecipeManager recipes = server.recipeAccess();
        MortarInput input = new MortarInput(ingredients);
        long now = server.getGameTime();
        if (!ready() && held.isEmpty() && now >= lastHit && now - lastHit < HIT_INTERVAL) return false;
        if (locked == null) {
            RecipeHolder<MortarRecipe> match = recipes.getRecipeFor(ModRecipes.MORTAR_TYPE, input, server).orElse(null);
            if (match == null) {
                hint(player, "invalid");
                return false;
            }
            locked = match.id();
            target = match.value().poundCount();
            preview = match.value().assemble(input);
        }
        // 数据包重载后，原配方可能已变更。
        var current = recipes.byKey(locked).orElse(null);
        if (current == null || !(current.value() instanceof MortarRecipe recipe)
                || !recipe.matches(input, server) || target != recipe.poundCount()
                || !ItemStack.matches(preview, recipe.assemble(input))
                || (!rice.isEmpty() && recipe.riceResult().isEmpty())) {
            if (!rice.isEmpty()) give(player, rice);
            rice = ItemStack.EMPTY;
            unlock();
            hint(player, "changed");
            return true;
        }

        if (ready()) {
            if (recipe.riceResult().isPresent() && held.is(ModItems.COOKED_RICE)) {
                rice = held.consumeAndReturn(1, player);
                hits = 0;
                sound(server, SoundEvents.ITEM_FRAME_ADD_ITEM, 0.8F);
                hint(player, "mix");
            } else if (recipe.carrier().map(i -> i.test(held)).orElse(held.isEmpty())) {
                if (!held.isEmpty()) held.consume(1, player);
                serve(server, player, recipe.assemble(input));
            } else {
                servingHint(player, recipe);
                return false;
            }
            return true;
        }
        if (!held.isEmpty()) {
            hint(player, "hands");
            return false;
        }
        lastHit = now;
        hits++;
        // 用米粒贴图，避免混入碗的碎片。
        var sample = rice.isEmpty() ? ingredients.get(server.getRandom().nextInt(ingredients.size())).getItem() : ModItems.RICE_SEED;
        server.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, sample),
                worldPosition.getX() + 0.5, worldPosition.getY() + 0.53, worldPosition.getZ() + 0.5,
                5, 0.095, 0.045, 0.095, 0.035);
        sound(server, SoundEvents.DECORATED_POT.hitSound().orElseThrow().value(), 0.72F + server.getRandom().nextFloat() * 0.18F);
        if (!rice.isEmpty() && hits == MortarRecipe.MIX_COUNT) {
            serve(server, player, recipe.riceResult().orElseThrow().create());
        } else if (ready()) {
            sound(server, SoundEvents.EXPERIENCE_ORB_PICKUP, 1.35F);
            servingHint(player, recipe);
        } else {
            hint(player, "progress", hits, rice.isEmpty() ? target : MortarRecipe.MIX_COUNT);
        }
        return true;
    }

    private void servingHint(Player player, MortarRecipe recipe) {
        if (recipe.carrier().isEmpty()) {
            hint(player, "take");
            return;
        }
        var container = recipe.carrier().get().items().findFirst().map(item -> item.value().getDefaultInstance()).orElse(ItemStack.EMPTY);
        hint(player, recipe.riceResult().isPresent() ? "serve_rice" : "serve", container.getHoverName());
    }

    // 打破擂钵时只掉落原料，预览成品不参与掉落。
    private void serve(ServerLevel server, Player player, ItemStack result) {
        Stream.concat(ingredients.stream(), Stream.of(rice))
                .filter(QualityUtils::hasQuality).map(QualityUtils::getQuality)
                .max(Comparator.comparingDouble(Quality::getScore)).ifPresent(q -> QualityUtils.setQuality(result, q));
        ingredients.clear();
        rice = ItemStack.EMPTY;
        unlock();
        give(player, result);
        sound(server, SoundEvents.ITEM_FRAME_REMOVE_ITEM, 1.15F);
    }

    private void unlock() {
        locked = null;
        hits = target = 0;
        preview = ItemStack.EMPTY;
    }

    private static void give(Player player, ItemStack stack) {
        player.getInventory().placeItemBackInInventory(stack, Prediction.SERVER_ONLY);
    }

    private static void hint(Player player, String key, Object... args) {
        player.sendOverlayMessage(Component.translatable("message.kaleidoscope_chinesefood.mortar." + key, args));
    }

    private void sound(ServerLevel server, SoundEvent sound, float pitch) {
        server.playSound(null, worldPosition, sound, SoundSource.BLOCKS, 0.65F, pitch);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level instanceof ServerLevel server) {
            for (ItemStack stack : ingredients) Block.popResource(server, pos, stack);
            if (!rice.isEmpty()) Block.popResource(server, pos, rice);
            ingredients.clear();
            rice = ItemStack.EMPTY;
        }
        super.preRemoveSideEffects(pos, state);
    }

    @Override public CompoundTag getUpdateTag(HolderGetter.Provider registries) { return saveCustomOnly(registries); }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }

    @Override
    protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        out.store("Ingredients", ItemStack.CODEC.listOf(), ingredients);
        out.storeNullable("Recipe", Recipe.KEY_CODEC, locked);
        out.store("Preview", ItemStack.OPTIONAL_CODEC, preview);
        out.store("Rice", ItemStack.OPTIONAL_CODEC, rice);
        out.putInt("Hits", hits);
        out.putInt("Target", target);
        out.putLong("LastHit", lastHit);
    }

    @Override
    protected void loadAdditional(ValueInput in) {
        super.loadAdditional(in);
        ingredients.clear();
        ingredients.addAll(in.read("Ingredients", ItemStack.CODEC.listOf(0, MortarRecipe.CAPACITY)).orElse(List.of()));
        locked = in.read("Recipe", Recipe.KEY_CODEC).orElse(null);
        preview = in.read("Preview", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
        rice = in.read("Rice", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
        target = in.getIntOr("Target", 0);
        hits = in.getIntOr("Hits", 0);
        lastHit = in.getLongOr("LastHit", -HIT_INTERVAL);
    }
}
