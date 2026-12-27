package com.github.ysbbbbbb.kaleidoscopecookery.gametest;

import com.github.ysbbbbbb.kaleidoscopecookery.api.blockentity.IPot;
import com.github.ysbbbbbb.kaleidoscopecookery.api.event.ChoppingBoardCutEvent;
import com.github.ysbbbbbb.kaleidoscopecookery.api.event.PotShovelHitEvent;
import com.github.ysbbbbbb.kaleidoscopecookery.block.kitchen.PotBlock;
import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.ChoppingBoardBlockEntity;
import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.PotBlockEntity;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModBlocks;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems;
import com.github.ysbbbbbb.kaleidoscopecookery.init.registry.FoodBiteRegistry;
import com.github.ysbbbbbb.kaleidoscopecookery.item.KitchenShovelItem;
import com.github.ysbbbbbb.kaleidoscopecookery.item.OilPotItem;
import com.github.ysbbbbbb.kaleidoscopecookery.item.quality.Quality;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

final class CookingTests {
    private static final BlockPos POS = new BlockPos(2, 2, 2);

    static void register(Map<String, Consumer<GameTestHelper>> tests) {
        tests.put("cooking_chopping_board", CookingTests::choppingBoard);
        tests.put("cooking_oil_sources", CookingTests::oilSources);
        tests.put("cooking_shovel_block_use", CookingTests::shovelBlockUse);
        tests.put("cooking_shovel_and_serving", CookingTests::shovelAndServing);
        tests.put("cooking_too_few_stirs", CookingTests::tooFewStirs);
        tests.put("cooking_flex_quality", h -> slimeBallMeal(h, 4, 3));
        tests.put("cooking_fixed_recipe_priority", h -> slimeBallMeal(h, 6, 1));
    }

    private static void choppingBoard(GameTestHelper h) {
        h.setBlock(POS, ModBlocks.CHOPPING_BOARD.get());
        var board = h.getBlockEntity(POS, ChoppingBoardBlockEntity.class);
        var player = h.makeMockPlayer(GameType.SURVIVAL);
        var fish = new ItemStack(Items.COOKED_COD, 2);
        use(h, player, fish);
        h.assertTrue(fish.getCount() == 1 && board.getMaxCutCount() == 4, "放入一条熟鳕鱼，需要切四刀");
        h.useBlock(POS, player);
        h.assertValueEqual(fish.getCount(), 1, "菜板占用时不能再放食材");

        var knife = new ItemStack(ModItems.IRON_KITCHEN_KNIFE.get());
        List<Integer> cuts = new ArrayList<>();
        Consumer<ChoppingBoardCutEvent.Pre> cancel = event -> {
            if (event.getChoppingBoard() == board) event.setCanceled(true);
        };
        Consumer<ChoppingBoardCutEvent.Post> record = event -> {
            if (event.getChoppingBoard() == board) cuts.add(board.getCurrentCutCount());
        };
        NeoForge.EVENT_BUS.addListener(ChoppingBoardCutEvent.Post.class, record);
        try {
            NeoForge.EVENT_BUS.addListener(ChoppingBoardCutEvent.Pre.class, cancel);
            try {
                use(h, player, knife);
                h.assertTrue(cuts.isEmpty() && board.getCurrentCutCount() == 0 && knife.getDamageValue() == 0,
                        "取消切菜不推进进度、不磨损刀具、不发 Post");
            } finally {
                NeoForge.EVENT_BUS.unregister(cancel);
            }
            for (int i = 0; i < 4; i++) h.useBlock(POS, player);
            h.assertItemEntityCountIs(Items.BONE, POS, 1, 0);
            h.useBlock(POS, player);
            h.assertValueEqual(cuts, List.of(1, 2, 3, 4), "每刀完成后触发一次 Post，收菜不触发");
            h.assertItemEntityCountIs(Items.BONE, POS, 1, 3);
            h.assertTrue(board.getModelId() == null && board.getCurrentCutStack().isEmpty()
                    && board.getCurrentCutCount() == 0, "收菜后清空菜板");
        } finally {
            NeoForge.EVENT_BUS.unregister(record);
        }
        h.succeed();
    }

    private static void oilSources(GameTestHelper h) {
        var player = h.makeMockPlayer(GameType.SURVIVAL);
        h.setBlock(POS, ModBlocks.POT.get());
        var pot = h.getBlockEntity(POS, PotBlockEntity.class);
        var oil = new ItemStack(ModItems.OIL.get());
        use(h, player, oil);
        h.assertTrue(!pot.hasOil() && oil.getCount() == 1, "冷锅不能倒油");
        h.setBlock(POS.below(), Blocks.CAMPFIRE);
        var bottle = new ItemStack(ModItems.OIL_POT.get());
        OilPotItem.setOilCount(bottle, 2);
        use(h, player, bottle);
        h.assertTrue(pot.hasOil() && OilPotItem.getOilCount(bottle) == 1, "热锅仅消耗一份壶装油");
        pot.reset();
        var shovel = new ItemStack(ModItems.KITCHEN_SHOVEL.get());
        KitchenShovelItem.setHasOil(shovel, true);
        use(h, player, shovel);
        h.assertTrue(pot.hasOil() && !KitchenShovelItem.hasOil(shovel) && !shovel.isEmpty(), "锅铲只转移油");
        h.succeed();
    }

    private static void shovelBlockUse(GameTestHelper h) {
        var player = h.makeMockPlayer(GameType.SURVIVAL);
        var shovel = new ItemStack(ModItems.KITCHEN_SHOVEL.get());
        KitchenShovelItem.setHasOil(shovel, true);
        h.setBlock(POS, Blocks.CAMPFIRE);
        use(h, player, shovel);
        h.assertFalse(h.getBlockState(POS).getValue(CampfireBlock.LIT), "锅铲扑灭营火");
        h.assertFalse(KitchenShovelItem.hasOil(shovel), "扑灭营火后清除锅铲上的油");
        h.assertValueEqual(shovel.getDamageValue(), 1, "扑灭营火只消耗一点耐久");

        KitchenShovelItem.setHasOil(shovel, true);
        h.useBlock(POS, player);
        h.assertTrue(KitchenShovelItem.hasOil(shovel) && shovel.getDamageValue() == 1, "再次点击熄灭的营火不耗油或耐久");
        h.setBlock(POS, Blocks.SOUL_CAMPFIRE);
        var pos = h.absolutePos(POS);
        h.useBlock(POS, player, new BlockHitResult(Vec3.atBottomCenterOf(pos), Direction.DOWN, pos, false));
        h.assertTrue(h.getBlockState(POS).getValue(CampfireBlock.LIT)
                && KitchenShovelItem.hasOil(shovel) && shovel.getDamageValue() == 1, "点击底面不灭火也不消耗");

        h.setBlock(POS, Blocks.DIRT);
        h.useBlock(POS, player);
        h.assertBlockPresent(Blocks.DIRT_PATH, POS);
        h.assertTrue(!KitchenShovelItem.hasOil(shovel) && shovel.getDamageValue() == 2, "铲出土径清油并消耗一点耐久");
        h.succeed();
    }

    private static void shovelAndServing(GameTestHelper h) {
        var player = h.makeMockPlayer(GameType.SURVIVAL);
        var pot = prepare(h, player, new ItemStack(Items.BEEF));
        var shovel = new ItemStack(ModItems.KITCHEN_SHOVEL.get());
        List<Integer> hits = new ArrayList<>();
        Consumer<PotShovelHitEvent.Pre> cancel = event -> {
            if (event.getPot() == pot) event.setCanceled(true);
        };
        Consumer<PotShovelHitEvent.Post> record = event -> {
            if (event.getPot() == pot) hits.add(pot.getStatus());
        };
        NeoForge.EVENT_BUS.addListener(PotShovelHitEvent.Post.class, record);
        try {
            NeoForge.EVENT_BUS.addListener(PotShovelHitEvent.Pre.class, cancel);
            try {
                use(h, player, shovel);
                h.assertTrue(hits.isEmpty() && pot.getStatus() == IPot.PUT_INGREDIENT && shovel.getDamageValue() == 0,
                        "取消翻炒不开始烹饪、不磨损锅铲、不发 Post");
            } finally {
                NeoForge.EVENT_BUS.unregister(cancel);
            }
            for (int i = 0; i < 3; i++) h.useBlock(POS, player);
            h.assertValueEqual(hits, List.of(IPot.COOKING, IPot.COOKING, IPot.COOKING), "第一铲即开始烹饪");
        } finally {
            NeoForge.EVENT_BUS.unregister(record);
        }
        h.assertValueEqual(pot.getCurrentTick(), 200, "牛排烹饪时间");
        h.setBlock(POS.below(), Blocks.STONE);
        h.runAfterDelay(5, () -> {
            h.assertValueEqual(pot.getCurrentTick(), 200, "离火后暂停烹饪");
            h.setBlock(POS.below(), Blocks.CAMPFIRE);
            h.runAfterDelay(201, () -> {
                h.assertTrue(pot.getStatus() == IPot.FINISHED && !pot.hasCarrier(), "复火后牛排正常完成");
                h.useBlock(POS, player);
                h.assertValueEqual(pot.getStatus(), IPot.FINISHED, "未潜行时不能用锅铲出餐");
                player.setShiftKeyDown(true);
                h.useBlock(POS, player);
                h.assertValueEqual(player.getInventory().countItem(Items.COOKED_BEEF), 1, "潜行用锅铲取出一份牛排");
                assertEmpty(h, pot);
                h.succeed();
            });
        });
    }

    private static void tooFewStirs(GameTestHelper h) {
        var player = h.makeMockPlayer(GameType.SURVIVAL);
        var pot = prepare(h, player, new ItemStack(Items.BEEF));
        use(h, player, new ItemStack(ModItems.KITCHEN_SHOVEL.get()));
        h.useBlock(POS, player);
        h.runAfterDelay(201, () -> {
            h.assertTrue(pot.getStatus() == IPot.FINISHED && pot.hasCarrier(), "少炒一铲的牛排改为用碗盛装");
            use(h, player, new ItemStack(Items.BOWL));
            h.assertTrue(player.getMainHandItem().is(FoodBiteRegistry.getItem(FoodBiteRegistry.SUSPICIOUS_STIR_FRY)),
                    "翻炒不足只能得到迷之炒菜");
            assertEmpty(h, pot);
            h.succeed();
        });
    }

    private static void slimeBallMeal(GameTestHelper h, int ingredients, int portions) {
        var player = h.makeMockPlayer(GameType.SURVIVAL);
        var pot = prepare(h, player, new ItemStack(Items.SLIME_BALL, ingredients));
        use(h, player, new ItemStack(ModItems.KITCHEN_SHOVEL.get()));
        h.useBlock(POS, player);
        h.useBlock(POS, player);
        // 四份单一原料必为极佳，六份则优先匹配固定配方，不参与品质计算。
        var data = pot.saveWithoutMetadata(h.getLevel().registryAccess());
        h.assertValueEqual(data.getIntOr("Quality", -1), portions == 1 ? -1 : Quality.SUPERB.getId(), "配方品质");
        h.runAfterDelay(201, () -> {
            var meal = FoodBiteRegistry.getItem(FoodBiteRegistry.SLIME_BALL_MEAL);
            h.assertTrue(pot.getStatus() == IPot.FINISHED && pot.getResult().is(meal)
                    && pot.getResult().getCount() == portions, "品质倍率决定成品数");
            if (portions > 1) {
                var bowls = new ItemStack(Items.BOWL, portions - 1);
                use(h, player, bowls);
                h.assertTrue(bowls.getCount() == portions - 1 && pot.getResult().getCount() == portions,
                        "碗不够时不能部分出餐或扣碗");
            }
            use(h, player, new ItemStack(Items.BOWL, portions));
            h.assertValueEqual(player.getInventory().countItem(meal), portions, "每只碗盛一份成品");
            h.assertValueEqual(player.getInventory().countItem(Items.BOWL), 0, "消耗对应数量的碗");
            assertEmpty(h, pot);
            h.succeed();
        });
    }

    private static PotBlockEntity prepare(GameTestHelper h, Player player, ItemStack ingredients) {
        h.setBlock(POS.below(), Blocks.CAMPFIRE);
        h.setBlock(POS, ModBlocks.POT.get());
        var pot = h.getBlockEntity(POS, PotBlockEntity.class);
        var oil = new ItemStack(ModItems.OIL.get(), 2);
        use(h, player, oil);
        h.assertTrue(oil.getCount() == 1 && pot.hasOil() && h.getBlockState(POS).getValue(PotBlock.SHOW_OIL),
                "热锅消耗一份油");
        int count = ingredients.getCount();
        player.setItemInHand(InteractionHand.MAIN_HAND, ingredients);
        for (int i = 0; i < count; i++) h.useBlock(POS, player);
        h.assertTrue(ingredients.isEmpty() && pot.countIngredients() == count, "每次放入一份食材");
        return pot;
    }

    private static void use(GameTestHelper h, Player player, ItemStack stack) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        h.useBlock(POS, player);
    }

    private static void assertEmpty(GameTestHelper h, PotBlockEntity pot) {
        h.assertTrue(pot.getStatus() == IPot.PUT_INGREDIENT && pot.isEmpty() && pot.getResult().isEmpty()
                && !pot.hasCarrier() && !pot.hasOil() && pot.getCurrentTick() == 0, "出餐后清空锅并复位");
    }
}
