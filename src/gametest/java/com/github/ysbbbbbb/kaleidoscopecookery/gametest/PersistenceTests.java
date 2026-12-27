package com.github.ysbbbbbb.kaleidoscopecookery.gametest;

import com.github.ysbbbbbb.kaleidoscopecookery.api.blockentity.IPot;
import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.ChoppingBoardBlockEntity;
import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.PotBlockEntity;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.serializer.PotRecipeSerializer;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.serializer.StockpotRecipeSerializer;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModBlocks;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems;
import com.github.ysbbbbbb.kaleidoscopecookery.init.registry.FoodBiteRegistry;
import com.google.gson.JsonParser;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.JsonOps;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.ValueInput;

import java.util.Map;
import java.util.function.Consumer;

final class PersistenceTests {
    private static final BlockPos POS = new BlockPos(3, 2, 3);

    static void register(Map<String, Consumer<GameTestHelper>> tests) {
        tests.put("resume_cutting", PersistenceTests::resumeCutting);
        tests.put("resume_stir_fry", PersistenceTests::resumeStirFry);
        tests.put("recipe_carrier_sync", PersistenceTests::carrierSync);
    }

    // 直接读 26.1.2 的存档格式，避免新版写入和读取同时改变时误判为兼容。
    private static ValueInput saved(GameTestHelper helper, String snbt) {
        try {
            return TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), TagParser.parseCompoundFully(snbt));
        } catch (CommandSyntaxException e) {
            throw new IllegalArgumentException(e);
        }
    }

    private static void resumeCutting(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.CHOPPING_BOARD.get());
        var board = helper.getBlockEntity(POS, ChoppingBoardBlockEntity.class);
        board.loadWithComponents(saved(helper, """
                {CurrentCutCount:2, CurrentCutStack:{count:1,id:"minecraft:salmon"}, MaxCutCount:4,
                 ModelId:"kaleidoscope_cookery:salmon", ResultItem:[{count:3,id:"kaleidoscope_cookery:sashimi"}], components:{}}
                """));
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var knife = new ItemStack(ModItems.IRON_KITCHEN_KNIFE.get());
        helper.assertValueEqual(board.getCurrentCutCount(), 2, "恢复第二刀进度");
        for (int i = 0; i < 2; i++) {
            helper.assertTrue(board.onCutItem(helper.getLevel(), player, knife), "继续切三文鱼");
        }
        helper.assertTrue(board.onCutItem(helper.getLevel(), player, ItemStack.EMPTY), "第四刀后空手取出");
        helper.assertTrue(board.getCurrentCutStack().isEmpty(), "取走后清空菜板");
        helper.succeed();
    }

    private static void resumeStirFry(GameTestHelper helper) {
        helper.setBlock(POS.below(), ModBlocks.STOVE.get());
        helper.setBlock(POS, ModBlocks.POT.get());
        var pot = helper.getBlockEntity(POS, PotBlockEntity.class);
        helper.assertTrue(pot.insertOilByAutomation(helper.getLevel()), "恢复锅的有油方块状态");
        pot.loadWithComponents(saved(helper, """
                {Carrier:"minecraft:bowl", CurrentTick:200, Inputs:{Items:[
                 {Slot:0b,count:1,id:"kaleidoscope_cookery:caterpillar"},
                 {Slot:1b,count:1,id:"kaleidoscope_cookery:caterpillar"},
                 {Slot:2b,count:1,id:"kaleidoscope_cookery:caterpillar"}]},
                 Result:{count:1,id:"kaleidoscope_cookery:fried_caterpillar"}, Seed:1798081998835L,
                 Status:1, StirFryCount:2, components:{}}
                """));
        var level = helper.getLevel();
        helper.assertValueEqual(pot.countIngredients(), 3, "锅中三份食材");
        helper.assertValueEqual(pot.getCurrentTick(), 200, "保留烹饪时间");
        helper.assertTrue(pot.stirFryByRedstone(level) && pot.stirFryByRedstone(level), "红石继续翻炒两次");
        for (int i = 0; i < 400 && pot.getStatus() == IPot.COOKING; i++) {
            pot.tick(level);
        }
        helper.assertValueEqual(pot.getStatus(), IPot.FINISHED, "按剩余翻炒次数完成");
        var bowl = new ItemStack(Items.BOWL);
        var output = pot.takeOutProductByDispenser(level, bowl);
        helper.assertTrue(output.is(FoodBiteRegistry.getItem(FoodBiteRegistry.FRIED_CATERPILLAR)) && output.getCount() == 1, "用碗取出原配方成品，实际得到 " + output);
        helper.assertTrue(bowl.isEmpty() && pot.getStatus() == IPot.PUT_INGREDIENT, "消耗碗并复位");
        helper.succeed();
    }

    private static void carrierSync(GameTestHelper helper) {
        var access = helper.getLevel().registryAccess();
        var ops = access.createSerializationContext(JsonOps.INSTANCE);
        for (String carrier : new String[]{"", "[]", "\"minecraft:bowl\"", "\"#kaleidoscope_cookery:ingredient_container\""}) {
            var data = JsonParser.parseString("""
                    {"ingredients":["minecraft:sugar"],"result":{"id":"minecraft:cookie"}}
                    """).getAsJsonObject();
            if (!carrier.isEmpty()) {
                data.add("carrier", JsonParser.parseString(carrier));
            }
            var pot = PotRecipeSerializer.CODEC.codec().parse(ops, data).getOrThrow();
            var soup = StockpotRecipeSerializer.CODEC.codec().parse(ops, data).getOrThrow();
            var buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), access);
            try {
                PotRecipeSerializer.STREAM_CODEC.encode(buffer, pot);
                StockpotRecipeSerializer.STREAM_CODEC.encode(buffer, soup);
                var potCarrier = PotRecipeSerializer.STREAM_CODEC.decode(buffer).carrier();
                var soupCarrier = StockpotRecipeSerializer.STREAM_CODEC.decode(buffer).carrier();
                helper.assertTrue(!buffer.isReadable(), "同步数据完整");
                var bowl = new ItemStack(Items.BOWL);
                helper.assertValueEqual(potCarrier.isPresent(), !carrier.isEmpty() && !carrier.equals("[]"), "炒锅默认无载体");
                helper.assertValueEqual(soupCarrier.isPresent(), !carrier.equals("[]"), "汤锅默认用碗");
                potCarrier.ifPresent(value -> helper.assertTrue(value.test(bowl), "炒锅接受碗"));
                soupCarrier.ifPresent(value -> helper.assertTrue(value.test(bowl), "汤锅接受碗"));
            } finally {
                buffer.release();
            }
        }
        helper.succeed();
    }
}
