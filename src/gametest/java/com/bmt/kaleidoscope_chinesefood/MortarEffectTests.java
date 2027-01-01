package com.bmt.kaleidoscope_chinesefood;

import com.bmt.kaleidoscope_chinesefood.effect.SpicyEffect;
import com.bmt.kaleidoscope_chinesefood.init.ModEffects;
import com.bmt.kaleidoscope_chinesefood.init.ModItems;
import com.github.ysbbbbbb.kaleidoscopecookery.block.crop.RiceCropBlock;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModBlocks;
import com.github.ysbbbbbb.kaleidoscopecookery.init.registry.FoodBiteRegistry;
import com.github.ysbbbbbb.kaleidoscopecookery.init.tag.TagMod;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class MortarEffectTests {
    private static final BlockPos POS = new BlockPos(1, 1, 1);

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void foodEffects(GameTestHelper h) {
        checkDish(h, ModItems.POUNDED_CHILI, 3, 1, false);
        checkDish(h, ModItems.POUNDED_CHILI_EGG, 5, 1, false);
        checkDish(h, ModItems.POUNDED_CHILI_AND_EGGPLANT, 5, 1, false);
        checkDish(h, ModItems.POUNDED_CHILI_POTATO, 6, 0, true);
        checkDish(h, ModItems.POUNDED_CHILI_BEEF, 6, 2, true);
        checkDish(h, ModItems.POUNDED_CHILI_EGGPLANT, 8, 2, false);
        checkDish(h, ModItems.POUNDED_CHILI_EGGPLANT_RICE, 8, 2, true);
        h.succeed();
    }

    private static void checkDish(GameTestHelper h, Item dish, int minutes, int spicyLevel, boolean harvest) {
        var player = h.makeMockPlayer(GameType.SURVIVAL);
        var stack = new ItemStack(dish);
        h.assertTrue(stack.is(TagMod.MEALS), "机械臂上菜缺少 meals 标签 " + dish);
        var result = stack.finishUsingItem(h.getLevel(), player);
        h.assertTrue(result.is(Items.BOWL), "未返还碗 " + dish);
        var spicy = player.getEffect(ModEffects.SPICY);
        var grain = player.getEffect(ModEffects.HARVEST);
        h.assertTrue(spicyLevel == 0 ? spicy == null : spicy != null && spicy.getAmplifier() == spicyLevel - 1
                && spicy.getDuration() == minutes * 1200, "劲辣等级或时长错误 " + dish);
        h.assertTrue(!harvest ? grain == null : grain != null && grain.getAmplifier() == 0
                && grain.getDuration() == minutes * 1200, "颗粒归仓时长错误 " + dish);
        h.assertTrue(player.getActiveEffects().size() == (spicyLevel > 0 ? 1 : 0) + (harvest ? 1 : 0), "多余额外效果 " + dish);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 350)
    public void spicyRefresh(GameTestHelper h) {
        var player = h.makeMockPlayer(GameType.SURVIVAL);
        player.addEffect(new MobEffectInstance(ModEffects.SPICY, 2400));
        checkSpeed(h, player, 1, 1, 1);
        player.hurt(player.damageSources().generic(), 1);
        checkSpeed(h, player, 1.2, 1.2, 2.0);
        h.runAtTickTime(25, () -> {
            player.baseTick();
            player.hurt(player.damageSources().fall(), 2);
            checkSpeed(h, player, 1.2, 1.2, 2.0);
        });
        h.runAtTickTime(324, () -> {
            player.baseTick();
            checkSpeed(h, player, 1.2, 1.2, 2.0);
        });
        h.runAtTickTime(325, () -> {
            player.baseTick();
            checkSpeed(h, player, 1, 1, 1);
            h.assertTrue(player.hasEffect(ModEffects.SPICY), "激活结束后应保留劲辣");
            h.succeed();
        });
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void spicyUpgradeAndRemoval(GameTestHelper h) {
        var player = h.makeMockPlayer(GameType.SURVIVAL);
        player.addEffect(new MobEffectInstance(ModEffects.SPICY, 2400));
        player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 200));
        player.hurt(player.damageSources().generic(), 1);
        h.assertTrue(!SpicyEffect.isActive(player), "完全吸收的伤害不应激活劲辣");
        player.removeEffect(MobEffects.ABSORPTION);
        player.hurt(player.damageSources().generic(), 6);
        checkSpeed(h, player, 1.2, 1.2, 2.0);
        player.addEffect(new MobEffectInstance(ModEffects.SPICY, 7200, 1));
        player.baseTick();
        checkSpeed(h, player, 1.3, 1.35, 3.0);
        player.removeEffect(ModEffects.SPICY);
        checkSpeed(h, player, 1, 1, 1);
        player.addEffect(new MobEffectInstance(ModEffects.SPICY, 2400));
        player.baseTick();
        checkSpeed(h, player, 1, 1, 1);
        h.succeed();
    }

    private static void checkSpeed(GameTestHelper h, Player p, double movement, double attack, double mining) {
        double speed = p.getAttributeValue(Attributes.MOVEMENT_SPEED) / p.getAttributeBaseValue(Attributes.MOVEMENT_SPEED);
        double rate = p.getAttributeValue(Attributes.ATTACK_SPEED) / p.getAttributeBaseValue(Attributes.ATTACK_SPEED);
        double digging = p.getAttributeValue(Attributes.BLOCK_BREAK_SPEED) / p.getAttributeBaseValue(Attributes.BLOCK_BREAK_SPEED);
        h.assertTrue(Math.abs(digging - mining) < 0.0001, "挖掘速度倍率 " + digging + "，预期 " + mining);
        h.assertTrue(Math.abs(speed - movement) < 0.0001 && Math.abs(rate - attack) < 0.0001,
                "移速与攻速倍率 " + speed + " / " + rate + "，预期 " + movement + " / " + attack);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void spicyMiningTicks(GameTestHelper h) {
        var player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND_PICKAXE));
        player.setOnGround(true);
        checkMiningTicks(h, player, 6, 12);
        player.addEffect(new MobEffectInstance(ModEffects.SPICY, 2400));
        player.hurt(player.damageSources().generic(), 1);
        checkMiningTicks(h, player, 3, 6);
        player.addEffect(new MobEffectInstance(ModEffects.SPICY, 7200, 1));
        player.baseTick();
        checkMiningTicks(h, player, 2, 4);
        h.succeed();
    }

    private static void checkMiningTicks(GameTestHelper h, Player player, int stone, int deepslate) {
        var pos = h.absolutePos(POS);
        for (var block : new Block[]{Blocks.STONE, Blocks.DEEPSLATE}) {
            float progress = block.defaultBlockState().getDestroyProgress(player, h.getLevel(), pos);
            int ticks = (int) Math.ceil(1.0 / progress);
            h.assertTrue(ticks == (block == Blocks.STONE ? stone : deepslate), block + " 挖掘所需刻数 " + ticks);
        }
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void spicyWithHaste(GameTestHelper h) {
        var player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND_PICKAXE));
        player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 600));
        var stone = Blocks.STONE.defaultBlockState();
        float base = player.getDestroySpeed(stone);
        player.addEffect(new MobEffectInstance(ModEffects.SPICY, 2400, 1));
        player.hurt(player.damageSources().generic(), 1);
        h.assertTrue(Math.abs(player.getDestroySpeed(stone) / base - 3.0) < 0.0001, "劲辣应在急迫基础上加快挖掘");
        player.removeEffect(ModEffects.SPICY);
        h.assertTrue(player.getDestroySpeed(stone) == base && player.hasEffect(MobEffects.DIG_SPEED), "移除劲辣不应影响急迫");
        h.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void mining(GameTestHelper h) {
        var player = h.makeMockPlayer(GameType.SURVIVAL);
        player.addEffect(new MobEffectInstance(ModEffects.HARVEST, 6000));
        var level = h.getLevel();
        var pos = h.absolutePos(POS);
        var tool = new ItemStack(Items.DIAMOND_PICKAXE);
        var enchantments = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        tool.enchant(enchantments.getHolderOrThrow(Enchantments.SILK_TOUCH), 1);
        var ore = Blocks.IRON_ORE.defaultBlockState();
        Block.getDrops(ore, level, pos, null, player, tool);
        h.assertTrue(player.getInventory().isEmpty(), "预览掉落不应发放物品");
        Block.dropResources(ore, level, pos, null, player, tool);
        h.assertTrue(player.getInventory().countItem(Items.IRON_ORE) == 1, "精准采集");
        var shovel = new ItemStack(Items.DIAMOND_SHOVEL);
        shovel.enchant(enchantments.getHolderOrThrow(Enchantments.FORTUNE), 3);
        Block.dropResources(Blocks.GRAVEL.defaultBlockState(), level, pos, null, player, shovel);
        h.assertTrue(player.getInventory().countItem(Items.FLINT) == 1, "时运 III 挖沙砾应获得燧石");
        player.addEffect(new MobEffectInstance(com.github.ysbbbbbb.kaleidoscopecookery.init.ModEffects.INSTANT_SMELTING, 6000));
        Block.dropResources(ore, level, pos, null, player, new ItemStack(Items.IRON_PICKAXE));
        h.assertTrue(player.getInventory().countItem(Items.IRON_INGOT) == 1 && !player.getInventory().contains(new ItemStack(Items.RAW_IRON)), "即时熔炼");
        h.assertItemEntityCountIs(Items.IRON_INGOT, POS, 2, 0);
        h.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void unrelatedDrops(GameTestHelper h) {
        var player = h.makeMockPlayer(GameType.SURVIVAL);
        var pos = h.absolutePos(POS);
        Block.dropResources(Blocks.DIRT.defaultBlockState(), h.getLevel(), pos, null, player, ItemStack.EMPTY);
        player.addEffect(new MobEffectInstance(ModEffects.HARVEST, 6000));
        Block.popResource(h.getLevel(), pos, new ItemStack(Items.EMERALD));
        Block.dropResources(Blocks.DIRT.defaultBlockState(), h.getLevel(), pos, null, null, ItemStack.EMPTY);
        h.assertTrue(player.getInventory().isEmpty(), "不能收取其他来源的掉落物");
        h.assertItemEntityCountIs(Items.DIRT, POS, 2, 2);
        h.assertItemEntityCountIs(Items.EMERALD, POS, 2, 1);
        h.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void harvestOverflow(GameTestHelper h) {
        var player = h.makeMockPlayer(GameType.SURVIVAL);
        player.addEffect(new MobEffectInstance(ModEffects.HARVEST, 6000));
        for (int i = 0; i < 36; i++) player.getInventory().setItem(i, new ItemStack(Items.STONE, 64));
        player.getInventory().setItem(0, new ItemStack(Items.CLAY_BALL, 63));
        Block.dropResources(Blocks.CLAY.defaultBlockState(), h.getLevel(), h.absolutePos(POS), null, player, ItemStack.EMPTY);
        h.assertTrue(player.getInventory().countItem(Items.CLAY_BALL) == 64, "应补满已有物品栈");
        h.assertItemEntityCountIs(Items.CLAY_BALL, POS, 2, 3);
        Block.dropResources(Blocks.DIRT.defaultBlockState(), h.getLevel(), h.absolutePos(POS), null, player, ItemStack.EMPTY);
        h.assertItemEntityCountIs(Items.DIRT, POS, 2, 1);
        h.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void pickCrops(GameTestHelper h) {
        var player = h.makeMockPlayer(GameType.SURVIVAL);
        player.addEffect(new MobEffectInstance(ModEffects.HARVEST, 6000));
        var lettuce = com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems.LETTUCE;
        h.setBlock(POS.below(), Blocks.FARMLAND);
        h.setBlock(POS, ((CropBlock) ModBlocks.LETTUCE_CROP).getStateForAge(7));
        h.useBlock(POS, player);
        h.assertTrue(player.getInventory().countItem(lettuce) == 1, "右键采摘生菜");
        h.assertItemEntityCountIs(lettuce, POS, 2, 0);
        h.setBlock(POS.below(), Blocks.DIRT);
        h.setBlock(POS, Blocks.SWEET_BERRY_BUSH.defaultBlockState().setValue(SweetBerryBushBlock.AGE, 3));
        h.useBlock(POS, player);
        h.assertTrue(player.getInventory().countItem(Items.SWEET_BERRIES) >= 2, "采摘甜浆果");
        h.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void pickChili(GameTestHelper h) {
        var player = harvester(h);
        var red = com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems.RED_CHILI;
        var green = com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems.GREEN_CHILI;
        var crop = (CropBlock) ModBlocks.CHILI_CROP;
        var type = crop.getStateDefinition().getProperty("chili_type");
        h.setBlock(POS.below(), Blocks.FARMLAND);
        int count = 0;
        for (var state : crop.getStateDefinition().getPossibleStates()) {
            if (!crop.isMaxAge(state)) continue;
            var color = type == null ? "" : state.getValue(type).toString();
            if (color.equals("UNDEFINED")) continue;
            h.setBlock(POS, state);
            h.useBlock(POS, player);
            var inventory = player.getInventory();
            count++;
            h.assertTrue(inventory.countItem(red) + inventory.countItem(green) == count, "每次采摘应收取一个辣椒");
            if (type != null) {
                h.assertTrue(inventory.countItem(color.equals("RED") ? red : green) == 1, "辣椒颜色应与作物一致");
            }
            h.assertItemEntityCountIs(red, POS, 2, 0);
            h.assertItemEntityCountIs(green, POS, 2, 0);
        }
        h.assertTrue(count == (type == null ? 1 : 2), "成熟辣椒种类异常");
        h.succeed();
    }

    private static FakePlayer harvester(GameTestHelper h) {
        var player = FakePlayer.get(h.getLevel(), new GameProfile(UUID.randomUUID(), "harvest-test"));
        player.setGameMode(GameType.SURVIVAL);
        player.addEffect(new MobEffectInstance(ModEffects.HARVEST, 6000));
        h.assertTrue(!player.isCreative(), "测试玩家应处于生存模式");
        return player;
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void tavernBarrel(GameTestHelper h) {
        if (!net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("kaleidoscope_tavern")) {
            h.succeed();
            return;
        }
        var player = harvester(h);
        var level = h.getLevel();
        var origin = h.absolutePos(POS);
        var barrel = com.github.ysbbbbbb.kaleidoscopetavern.init.ModBlocks.BARREL;
        int count = 0;
        for (var target : BlockPos.betweenClosed(origin.offset(-1, 0, -1), origin.offset(1, 2, 1))) {
            level.setBlockAndUpdate(origin, barrel.defaultBlockState());
            barrel.setPlacedBy(level, origin, barrel.defaultBlockState(), player, new ItemStack(barrel));
            if (target.getY() == origin.getY() + 2) {
                var entity = (com.github.ysbbbbbb.kaleidoscopetavern.blockentity.brew.BarrelBlockEntity) level.getBlockEntity(origin);
                entity.getOutput().setStackInSlot(0, new ItemStack(com.github.ysbbbbbb.kaleidoscopetavern.init.ModItems.WINE));
            }
            player.gameMode.destroyBlock(target.immutable());
            h.assertTrue(level.getBlockState(origin).isAir(), "酒桶未拆除");
            h.assertTrue(player.getInventory().countItem(barrel.asItem()) == ++count, "酒桶归仓数量异常 " + target);
            h.assertItemEntityCountIs(barrel.asItem(), POS, 2, 0);
        }
        player.removeEffect(ModEffects.HARVEST);
        level.setBlockAndUpdate(origin, barrel.defaultBlockState());
        barrel.setPlacedBy(level, origin, barrel.defaultBlockState(), player, new ItemStack(barrel));
        player.gameMode.destroyBlock(origin.above());
        h.assertItemEntityCountIs(barrel.asItem(), POS, 2, 1);
        player.addEffect(new MobEffectInstance(ModEffects.HARVEST, 6000));
        for (int i = 0; i < 36; i++) player.getInventory().setItem(i, new ItemStack(Items.STONE, 64));
        level.setBlockAndUpdate(origin, barrel.defaultBlockState());
        barrel.setPlacedBy(level, origin, barrel.defaultBlockState(), player, new ItemStack(barrel));
        player.gameMode.destroyBlock(origin.above(2));
        h.assertItemEntityCountIs(barrel.asItem(), POS, 2, 2);
        h.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void doubleBlocks(GameTestHelper h) {
        var player = harvester(h);
        var level = h.getLevel();
        var pos = h.absolutePos(POS);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND_PICKAXE));
        for (var block : new Block[]{Blocks.OAK_DOOR, Blocks.IRON_DOOR, Blocks.SUNFLOWER, ModBlocks.SHAWARMA_SPIT}) {
            h.setBlock(POS.below(), Blocks.DIRT);
            int count = 0;
            for (var target : new BlockPos[]{pos.above(), pos}) {
                var state = block.defaultBlockState();
                level.setBlock(pos, state.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER), Block.UPDATE_CLIENTS);
                level.setBlock(pos.above(), state.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER), Block.UPDATE_CLIENTS);
                h.assertTrue(player.gameMode.destroyBlock(target), "未能挖掘 " + block);
                h.assertTrue(player.getInventory().countItem(block.asItem()) == ++count, "双格掉落数异常 " + block + " " + target + "，预期 " + count);
                h.assertItemEntityCountIs(block.asItem(), POS, 2, 0);
            }
        }
        h.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void bedParts(GameTestHelper h) {
        var player = harvester(h);
        var pos = h.absolutePos(POS);
        var bed = Blocks.RED_BED.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST);
        int count = 0;
        for (var target : new BlockPos[]{pos, pos.east()}) {
            h.getLevel().setBlock(pos, bed.setValue(BlockStateProperties.BED_PART, BedPart.FOOT), Block.UPDATE_CLIENTS);
            h.getLevel().setBlock(pos.east(), bed.setValue(BlockStateProperties.BED_PART, BedPart.HEAD), Block.UPDATE_CLIENTS);
            player.gameMode.destroyBlock(target);
            h.assertTrue(player.getInventory().countItem(Items.RED_BED) == ++count, "床掉落数异常 " + target);
            h.assertItemEntityCountIs(Items.RED_BED, POS, 2, 0);
        }
        h.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void sharedDish(GameTestHelper h) {
        var player = harvester(h);
        var dish = FoodBiteRegistry.getBlock(FoodBiteRegistry.COLD_ROASTED_MEAT);
        var pos = h.absolutePos(POS);
        var state = dish.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH);
        var level = h.getLevel();
        level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(pos.east().below(), Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(pos, state);
        dish.setPlacedBy(level, pos, state, player, new ItemStack(dish));
        player.gameMode.destroyBlock(pos.east());
        h.assertTrue(player.getInventory().countItem(dish.asItem()) == 1, "双格菜品从左侧拆除");
        h.assertItemEntityCountIs(dish.asItem(), POS, 2, 0);
        h.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void decorations(GameTestHelper h) {
        var player = harvester(h);
        var pos = h.absolutePos(POS);
        var level = h.getLevel();
        var couplet = com.bmt.kaleidoscope_chinesefood.init.ModBlocks.COUPLET;
        var scroll = com.bmt.kaleidoscope_chinesefood.init.ModBlocks.HORIZONTAL_SCROLL;
        for (var wall : new BlockPos[]{pos, pos.above(), pos.east(), pos.west()}) {
            level.setBlockAndUpdate(wall.south(), Blocks.STONE.defaultBlockState());
        }
        var upright = couplet.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH);
        level.setBlockAndUpdate(pos, upright);
        couplet.setPlacedBy(level, pos, upright, player, new ItemStack(couplet));
        player.gameMode.destroyBlock(pos.above());
        h.assertTrue(player.getInventory().countItem(couplet.asItem()) == 1, "对联上半部分应收回一副");
        var banner = scroll.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH);
        for (var part : new BlockPos[]{pos.east(), pos, pos.west()}) {
            level.setBlockAndUpdate(part, banner);
            scroll.setPlacedBy(level, part, banner, player, new ItemStack(scroll));
        }
        player.gameMode.destroyBlock(pos);
        h.assertTrue(player.getInventory().countItem(scroll.asItem()) == 3, "横批从中间拆除应收回三份");
        h.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void riceParts(GameTestHelper h) {
        var player = harvester(h);
        var pos = h.absolutePos(POS);
        var seed = com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems.WILD_RICE_SEED;
        var rice = ((RiceCropBlock) ModBlocks.RICE_CROP).getStateForAge(0);
        h.setBlock(POS.below(), Blocks.FARMLAND);
        for (int part = 0; part < 3; part++) {
            for (int i = 0; i < 3; i++) {
                h.getLevel().setBlock(pos.above(i), rice.setValue(RiceCropBlock.LOCATION, i)
                        .setValue(RiceCropBlock.WATERLOGGED, i == 0), Block.UPDATE_CLIENTS);
            }
            player.gameMode.destroyBlock(pos.above(part));
            h.assertTrue(player.getInventory().countItem(seed) == part + 1, "水稻掉落数异常 " + part);
            h.assertItemEntityCountIs(seed, POS, 2, 0);
        }
        h.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void sickle(GameTestHelper h) {
        var player = harvester(h);
        var pos = h.absolutePos(POS);
        for (var crop : new BlockPos[]{POS, POS.east()}) {
            h.setBlock(crop.below(), Blocks.FARMLAND);
            h.setBlock(crop, ((CropBlock) Blocks.WHEAT).getStateForAge(7));
        }
        var sickle = new ItemStack(com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems.SICKLE);
        player.setItemInHand(InteractionHand.MAIN_HAND, sickle);
        var hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        sickle.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
        h.assertTrue(player.getInventory().countItem(Items.WHEAT) == 2, "镰刀应收取两份小麦");
        h.assertItemEntityCountIs(Items.WHEAT, POS, 2, 0);
        h.succeed();
    }
}
