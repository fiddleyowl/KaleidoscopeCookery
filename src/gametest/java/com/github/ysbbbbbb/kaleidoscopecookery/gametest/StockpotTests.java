package com.github.ysbbbbbb.kaleidoscopecookery.gametest;

import com.github.ysbbbbbb.kaleidoscopecookery.api.blockentity.IStockpot;
import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.StockpotBlockEntity;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModBlocks;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModSoupBases;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.storage.TagValueInput;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

final class StockpotTests {
    private static final BlockPos POT = new BlockPos(5, 2, 5);

    static void register(Map<String, Consumer<GameTestHelper>> tests) {
        tests.put("stockpot_base_and_containers", StockpotTests::baseAndContainers);
        tests.put("stockpot_bucket_fallback", StockpotTests::bucketFallback);
        tests.put("stockpot_rice_automation", StockpotTests::riceAutomation);
        tests.put("stockpot_syrup_servings", StockpotTests::syrupServings);
    }

    private static void baseAndContainers(GameTestHelper h) {
        h.setBlock(POT, ModBlocks.STOCKPOT.get());
        var player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.COD_BUCKET));
        h.useBlock(POT, player);
        h.assertValueEqual(pot(h).getSoupBaseId(), ModSoupBases.COD_BUCKET, "鳕鱼桶对应独立汤底");
        h.assertTrue(player.getMainHandItem().is(Items.BUCKET), "添加汤底返还空桶");
        h.useBlock(POT, player);
        h.assertTrue(player.getMainHandItem().is(Items.COD_BUCKET), "用空桶取回鳕鱼桶");
        h.assertValueEqual(pot(h).getStatus(), IStockpot.PUT_SOUP_BASE, "取出汤底后可重新加汤底");

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.MILK_BUCKET));
        h.useBlock(POT, player);
        h.assertValueEqual(pot(h).getSoupBaseId(), ModSoupBases.MILK, "牛奶汤底与水不同");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.MUSHROOM_STEW));
        h.useBlock(POT, player);
        var inventory = player.getInventory();
        h.assertValueEqual(inventory.countItem(Items.BOWL), 1, "放入蘑菇煲返还一个碗");
        h.assertTrue(player.getMainHandItem().isEmpty(), "蘑菇煲已入锅");
        h.useBlock(POT, player);
        h.assertValueEqual(pot(h).countIngredients(), 1, "空手不能取回蘑菇煲");
        int slot = inventory.findSlotMatchingItem(new ItemStack(Items.BOWL));
        player.setItemInHand(InteractionHand.MAIN_HAND, inventory.removeItem(slot, 1));
        h.useBlock(POT, player);
        h.assertValueEqual(inventory.countItem(Items.BOWL), 0, "取回蘑菇煲消耗返还的碗");
        h.assertTrue(player.getMainHandItem().is(Items.MUSHROOM_STEW), "用碗取回原来的蘑菇煲");
        h.assertTrue(pot(h).isEmpty(), "取出食材后清空槽位");
        h.succeed();
    }

    private static void bucketFallback(GameTestHelper h) {
        h.setBlock(POT.below(), Blocks.STONE);
        var dispenser = dispenser(h);
        dispense(h, dispenser, new ItemStack(Items.WATER_BUCKET));
        h.runAfterDelay(6, () -> {
            h.assertBlockPresent(Blocks.WATER, POT);
            h.assertValueEqual(dispenser.countItem(Items.BUCKET), 1, "无锅时发射器正常放水并返还空桶");
            h.succeed();
        });
    }

    private static void riceAutomation(GameTestHelper h) {
        h.setBlock(POT.below(), Blocks.CAMPFIRE);
        h.setBlock(POT, ModBlocks.STOCKPOT.get());
        h.setBlock(POT.east(), Blocks.BARREL);
        var barrel = h.getBlockEntity(POT.east(), BarrelBlockEntity.class);
        var dispenser = dispenser(h);
        var lid = new ItemStack(ModItems.STOCKPOT_LID.get());
        lid.setDamageValue(17);
        dispense(h, dispenser, new ItemStack(Items.WATER_BUCKET));
        h.startSequence().thenExecuteAfter(6, () -> {
            h.assertValueEqual(dispenser.countItem(Items.BUCKET), 1, "往锅中注水只返还一个空桶");
            h.assertValueEqual(pot(h).getStatus(), IStockpot.PUT_INGREDIENT, "注水后可以放食材");
            var player = h.makeMockPlayer(GameType.SURVIVAL);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.RICE_SEED.get(), 2));
            h.useBlock(POT, player);
            h.useBlock(POT, player);
            h.assertTrue(player.getMainHandItem().isEmpty(), "两次放入消耗两粒米");
            h.assertValueEqual(pot(h).countIngredients(), 2, "两粒米各占一个槽位");
        }).thenExecuteAfter(8, () -> {
            h.assertValueEqual(pot(h).getStatus(), IStockpot.PUT_INGREDIENT, "有热源没盖子时保持等待");
            dispense(h, dispenser, lid.copy());
        }).thenExecuteAfter(40, () -> {
            h.assertTrue(dispenser.isEmpty(), "发射器消耗锅盖");
            h.assertValueEqual(pot(h).getStatus(), IStockpot.COOKING, "盖上锅盖后开始烹饪");
            reloadPot(h);
            h.assertTrue(pot(h).hasLid() && ItemStack.matches(pot(h).getLidItem(), lid), "读档保留盖子和耐久");
            h.assertValueEqual(pot(h).countIngredients(), 2, "读档保留两份原料");
            h.assertTrue(pot(h).getResult().is(ModItems.COOKED_RICE.get()), "读档保留米饭产物");
        }).thenExecuteAfter(150, () -> {
            h.assertValueEqual(pot(h).getStatus(), IStockpot.COOKING, "读档不会跳过剩余时间");
        }).thenExecuteAfter(25, () -> {
            h.assertValueEqual(pot(h).getStatus(), IStockpot.FINISHED, "读档不会重新计时 200 刻");
            h.assertValueEqual(pot(h).getTakeoutCount(), 2, "两粒米产出两份米饭");
            h.pulseRedstone(POT.north(), 2);
            h.assertFalse(pot(h).hasLid(), "给汤锅通电弹开盖子");
            var drops = h.getEntities(EntityTypes.ITEM, POT, 2);
            h.assertTrue(drops.size() == 1 && ItemStack.matches(drops.getFirst().getItem(), lid), "只弹出原先的锅盖并保留耐久");
            dispense(h, dispenser, new ItemStack(Items.FLOWER_POT));
        }).thenExecuteAfter(6, () -> {
            h.assertItemEntityCountIs(Items.FLOWER_POT, POT, 3, 1);
            h.assertValueEqual(pot(h).getTakeoutCount(), 2, "错误容器按原版弹出，不消耗米饭");
            h.assertTrue(barrel.isEmpty(), "取餐失败时不向木桶输出");
            dispense(h, dispenser, new ItemStack(Items.BOWL, 3));
        }).thenExecuteAfter(6, () -> {
            h.assertValueEqual(dispenser.countItem(Items.BOWL), 2, "一次只消耗一个碗");
            h.assertValueEqual(barrel.countItem(ModItems.COOKED_RICE.get()), 1, "一份米饭进入木桶");
            h.assertItemEntityNotPresent(ModItems.COOKED_RICE.get());
            h.assertValueEqual(pot(h).getTakeoutCount(), 1, "锅中还剩一份");
            barrel.clearContent();
            h.setBlock(POT.east(), Blocks.AIR);
            h.pulseRedstone(POT.west(2), 2);
        }).thenExecuteAfter(6, () -> {
            h.assertValueEqual(dispenser.countItem(Items.BOWL), 1, "第二次脉冲再消耗一个碗");
            h.assertItemEntityCountIs(ModItems.COOKED_RICE.get(), POT.east(), 2, 1);
            h.assertValueEqual(pot(h).getStatus(), IStockpot.PUT_SOUP_BASE, "盛完米饭后汤锅复位");
            h.assertTrue(pot(h).isEmpty() && pot(h).getResult().isEmpty(), "锅内不残留食材或成品");
        }).thenSucceed();
    }

    private static void syrupServings(GameTestHelper h) {
        h.setBlock(POT.below(), Blocks.CAMPFIRE);
        h.setBlock(POT, ModBlocks.STOCKPOT.get());
        h.setBlock(POT.east(), Blocks.BARREL);
        var barrel = h.getBlockEntity(POT.east(), BarrelBlockEntity.class);
        var dispenser = dispenser(h);
        var player = h.makeMockPlayer(GameType.SURVIVAL);
        for (var item : List.of(Items.WATER_BUCKET, Items.SUGAR, Items.SUGAR, ModItems.STOCKPOT_LID.get())) {
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
            h.useBlock(POT, player);
        }
        h.startSequence().thenWaitUntil(() -> h.assertValueEqual(pot(h).getStatus(), IStockpot.FINISHED, "糖浆煮好"))
                .thenExecute(() -> {
                    h.useBlock(POT, player);
                    h.assertTrue(player.getMainHandItem().is(ModItems.STOCKPOT_LID.get()), "空手揭盖取回锅盖");
                    h.assertValueEqual(pot(h).getSyrupUses(), 2, "两份糖浆可蘸两串");
                    dispense(h, dispenser, new ItemStack(ModItems.APPLE_SKEWER.get()));
                }).thenExecuteAfter(6, () -> {
                    h.assertValueEqual(barrel.countItem(ModItems.CANDIED_APPLE_SKEWER.get()), 1, "苹果串制成苹果糖葫芦");
                    h.assertTrue(dispenser.isEmpty(), "消耗第一串");
                    reloadPot(h);
                    h.assertValueEqual(pot(h).getSyrupUses(), 1, "读档后保留一次蘸糖机会");
                    dispense(h, dispenser, new ItemStack(ModItems.SWEET_BERRY_SKEWER.get()));
                }).thenExecuteAfter(6, () -> {
                    h.assertValueEqual(barrel.countItem(ModItems.CANDIED_SWEET_BERRY_SKEWER.get()), 1, "第二次按新的果串种类出餐");
                    h.assertTrue(dispenser.isEmpty(), "消耗最后一串");
                    h.assertValueEqual(pot(h).getSyrupUses(), 0, "糖浆用尽");
                    h.assertValueEqual(pot(h).getStatus(), IStockpot.PUT_SOUP_BASE, "糖浆用尽后汤锅复位");
                }).thenSucceed();
    }

    private static StockpotBlockEntity pot(GameTestHelper h) {
        return h.getBlockEntity(POT, StockpotBlockEntity.class);
    }

    private static void reloadPot(GameTestHelper h) {
        var registries = h.getLevel().registryAccess();
        var saved = pot(h).saveWithoutMetadata(registries);
        var state = h.getBlockState(POT);
        h.setBlock(POT, Blocks.AIR);
        h.setBlock(POT, state);
        pot(h).loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, registries, saved));
    }

    private static DispenserBlockEntity dispenser(GameTestHelper h) {
        h.setBlock(POT.west(), Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, Direction.EAST));
        return h.getBlockEntity(POT.west(), DispenserBlockEntity.class);
    }

    private static void dispense(GameTestHelper h, DispenserBlockEntity dispenser, ItemStack stack) {
        dispenser.setItem(0, stack);
        h.pulseRedstone(POT.west(2), 2);
    }
}
