package com.github.ysbbbbbb.kaleidoscopecookery.gametest;

import com.github.ysbbbbbb.kaleidoscopecookery.block.crop.RiceCropBlock;
import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.decoration.FruitBasketBlockEntity;
import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.MillstoneBlockEntity;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModBlocks;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems;
import com.github.ysbbbbbb.kaleidoscopecookery.item.TransmutationLunchBagItem;
import com.mojang.authlib.GameProfile;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.component.Compostable;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

import static net.minecraft.world.InteractionHand.MAIN_HAND;

final class HarvestTests {
    static void register(Map<String, Consumer<GameTestHelper>> tests) {
        tests.put("harvest_rice_sickle", HarvestTests::riceSickle);
        tests.put("millstone_rice", HarvestTests::millstoneRice);
        tests.put("harvest_tomato_basket", HarvestTests::tomatoBasket);
        tests.put("harvest_basket_transfer", HarvestTests::basketTransfer);
        tests.put("harvest_basket_comparator", HarvestTests::basketComparator);
        tests.put("harvest_compost", HarvestTests::compost);
        tests.put("harvest_lunch_bag", HarvestTests::lunchBag);
    }

    private static void place(GameTestHelper h, Player player, BlockPos pos, ItemStack stack) {
        var target = h.absolutePos(pos);
        player.setItemInHand(MAIN_HAND, stack);
        h.useBlock(pos.below(), player, new BlockHitResult(Vec3.atBottomCenterOf(target), Direction.UP, target.below(), false));
    }

    private static void grow(GameTestHelper h, Player player, BlockPos pos) {
        var crop = (CropBlock) h.getBlockState(pos).getBlock();
        player.setItemInHand(MAIN_HAND, new ItemStack(Items.BONE_MEAL, crop.getMaxAge()));
        for (int i = 0; i < crop.getMaxAge() && !crop.isMaxAge(h.getBlockState(pos)); i++) {
            h.useBlock(pos, player);
        }
        h.assertTrue(crop.isMaxAge(h.getBlockState(pos)), "骨粉催熟作物");
    }

    private static void riceSickle(GameTestHelper h) {
        var player = new FakePlayer(h.getLevel(), new GameProfile(UUID.randomUUID(), "harvest"));
        var root = new BlockPos(4, 1, 4);
        var seed = new ItemStack(ModItems.RICE_SEED.get());
        h.setBlock(root.below(), Blocks.FARMLAND);
        place(h, player, root, seed);
        h.assertBlockPresent(Blocks.AIR, root);
        h.assertValueEqual(seed.getCount(), 1, "干地种植不消耗稻米");
        h.setBlock(root, Blocks.WATER);
        place(h, player, root, seed);
        h.assertTrue(player.getMainHandItem().isEmpty(), "水田种植消耗一粒稻米");
        h.assertBlockPresent(ModBlocks.RICE_CROP.get(), root.above());
        grow(h, player, root.above());
        h.assertValueEqual(h.getBlockState(root.above(2)).getValue(CropBlock.AGE), 7, "中段施肥使顶部也成熟");

        player.setItemInHand(MAIN_HAND, new ItemStack(ModItems.SICKLE.get()));
        h.useBlock(root.above(2), player);
        int panicles = h.getEntities(EntityTypes.ITEM, root, 1).stream().map(entity -> entity.getItem())
                .filter(stack -> stack.is(ModItems.RICE_PANICLE.get())).mapToInt(ItemStack::getCount).sum();
        h.assertTrue(panicles >= 2 && panicles <= 4, "收割顶部只掉落一份稻穗（2 至 4 个）");
        h.assertItemEntityPresent(ModItems.WILD_RICE_SEED.get(), root, 1);
        h.assertValueEqual(player.getMainHandItem().getDamageValue(), 1, "挥镰消耗一点耐久");
        for (int i = 0; i < 3; i++) {
            var state = h.getBlockState(root.above(i));
            h.assertTrue(state.is(ModBlocks.RICE_CROP.get()) && state.getValue(RiceCropBlock.LOCATION) == i
                    && state.getValue(CropBlock.AGE) == 0, "收割后水稻重置至幼苗，第 " + i + " 段");
        }
        h.assertTrue(h.getBlockState(root).getValue(RiceCropBlock.WATERLOGGED), "收割后根部保持含水");
        h.succeed();
    }

    private static void millstoneRice(GameTestHelper h) {
        var pos = new BlockPos(7, 1, 7);
        for (var floor : BlockPos.betweenClosed(pos.offset(-3, -1, -3), pos.offset(3, -1, 3))) {
            h.setBlock(floor, Blocks.STONE);
        }
        h.setBlock(pos, ModBlocks.MILLSTONE.get());
        var mill = h.getBlockEntity(pos, MillstoneBlockEntity.class);
        var cow = h.spawnWithNoFreeWill(EntityTypes.COW, pos.south(2));
        mill.bindEntity(cow);
        h.assertTrue(mill.isBoundTo(cow), "牛牵引磨盘");
        var panicles = new ItemStack(ModItems.RICE_PANICLE.get(), 9);
        h.assertTrue(mill.onPutItem(h.getLevel(), panicles), "稻穗可以入磨");
        h.assertFalse(mill.onPutItem(h.getLevel(), panicles), "运转中拒绝第二批");
        h.assertValueEqual(panicles.getCount(), 1, "一批最多收八穗");
        h.succeedWhen(() -> {
            h.assertItemEntityCountIs(ModItems.RICE_SEED.get(), pos, 2, 24);
            h.assertTrue(mill.getInput().isEmpty() && mill.isOutputEmpty(), "每穗三粒米，落地后磨盘无残留");
        });
    }

    private static ItemStack roundTrip(GameTestHelper h, ItemStack stack) {
        var registries = h.getLevel().registryAccess();
        var ops = registries.createSerializationContext(NbtOps.INSTANCE);
        var saved = ItemStack.CODEC.encodeStart(ops, stack).getOrThrow();
        var buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), registries);
        try {
            ItemStack.STREAM_CODEC.encode(buf, ItemStack.CODEC.parse(ops, saved).getOrThrow());
            var received = ItemStack.STREAM_CODEC.decode(buf);
            h.assertValueEqual(buf.readableBytes(), 0, "容器同步数据完整");
            return received;
        } finally {
            buf.release();
        }
    }

    private static void tomatoBasket(GameTestHelper h) {
        var player = h.makeMockPlayer(GameType.SURVIVAL);
        var crop = new BlockPos(2, 1, 2);
        h.setBlock(crop.below(), Blocks.FARMLAND);
        place(h, player, crop, new ItemStack(ModItems.TOMATO_SEED.get()));
        h.assertBlockPresent(ModBlocks.TOMATO_CROP.get(), crop);
        grow(h, player, crop);
        player.setItemInHand(MAIN_HAND, ItemStack.EMPTY);
        h.useBlock(crop, player);
        h.assertValueEqual(h.getBlockState(crop).getValue(CropBlock.AGE), 5, "徒手采摘后番茄回到第五阶段");
        h.assertItemEntityCountIs(ModItems.TOMATO.get(), crop, 1, 1);

        var pos = crop.east(4);
        h.setBlock(pos.below(), Blocks.STONE);
        place(h, player, pos, new ItemStack(ModItems.FRUIT_BASKET.get()));
        var tomato = h.getEntities(EntityTypes.ITEM, crop, 1).getFirst();
        player.setItemInHand(MAIN_HAND, tomato.getItem().copy());
        tomato.discard();
        h.useBlock(pos, player);
        h.assertTrue(player.getMainHandItem().isEmpty(), "采摘的番茄放入果篮");
        player.setItemInHand(MAIN_HAND, new ItemStack(Items.STICK));
        h.useBlock(pos, player);
        h.getLevel().destroyBlock(h.absolutePos(pos), true, player);
        var drops = h.getEntities(EntityTypes.ITEM, pos, 1);
        h.assertValueEqual(drops.size(), 1, "破坏果篮只掉落一个装好物品的果篮");
        var packed = roundTrip(h, drops.getFirst().getItem());
        drops.getFirst().discard();
        place(h, player, pos, packed);

        var basket = h.getBlockEntity(pos, FruitBasketBlockEntity.class).getItems();
        var bag = new ItemStack(ModItems.TRANSMUTATION_LUNCH_BAG.get());
        player.setItemInHand(MAIN_HAND, bag);
        h.useBlock(pos, player);
        var food = TransmutationLunchBagItem.getItems(bag).getStackInSlot(0);
        h.assertTrue(food.is(ModItems.TOMATO.get()) && food.getCount() == 1, "午餐袋收走果篮中保存的一颗番茄");
        h.assertTrue(basket.getStackInSlot(0).isEmpty() && basket.getStackInSlot(1).is(Items.STICK), "非食物留在果篮");
        player.setItemInHand(MAIN_HAND, ItemStack.EMPTY);
        h.useBlock(pos, player);
        h.assertValueEqual(player.getInventory().countItem(Items.STICK), 1, "空手取回木棍");
        player.setItemInHand(MAIN_HAND, bag);
        h.useBlock(pos, player);
        h.assertTrue(!TransmutationLunchBagItem.hasItems(bag) && basket.getStackInSlot(0).is(ModItems.TOMATO.get()),
                "对空果篮使用午餐袋，放回番茄并清空袋子");
        h.succeed();
    }

    private static void basketTransfer(GameTestHelper h) {
        var pos = new BlockPos(3, 1, 3);
        h.setBlock(pos, ModBlocks.FRUIT_BASKET.get());
        var basket = h.getBlockEntity(pos, FruitBasketBlockEntity.class);
        basket.loadWithComponents(PersistenceTests.saved(h, """
                {BasketItems:{Size:8,Items:[{Slot:6b,id:"minecraft:apple",count:62}]},components:{}}
                """));
        var slots = basket.getItems();
        var handler = basket.getItemResourceHandler();
        var apples = new ItemStack(Items.APPLE, 5);
        h.assertTrue(slots.getStackInSlot(0).isEmpty() && slots.getStackInSlot(6).is(Items.APPLE), "读取旧果篮保留空槽和位置");
        h.assertValueEqual(slots.insertItem(6, apples, true).getCount(), 3, "模拟堆叠只接受两颗苹果");
        h.assertValueEqual(slots.getStackInSlot(6).getCount(), 62, "模拟不改变果篮");
        try (var tx = Transaction.openRoot()) {
            h.assertValueEqual(handler.extract(6, ItemResource.of(apples), 5, tx), 5, "自动化提取苹果");
            h.assertValueEqual(slots.getStackInSlot(6).getCount(), 57, "事务内能看到提取结果");
        }
        h.assertValueEqual(slots.getStackInSlot(6).getCount(), 62, "回滚后恢复原数");
        h.assertValueEqual(slots.insertItem(6, apples, false).getCount(), 3, "实际堆叠退回余量");
        h.assertValueEqual(handler.getAmountAsInt(6), 64, "提交后自动化接口也看到整组物品");
        h.assertValueEqual(apples.getCount(), 5, "不修改调用方传入的物品");
        h.succeed();
    }

    private static void basketComparator(GameTestHelper h) {
        var pos = new BlockPos(3, 1, 3);
        h.setBlock(pos, ModBlocks.FRUIT_BASKET.get());
        var basket = h.getBlockEntity(pos, FruitBasketBlockEntity.class);
        var state = h.getBlockState(pos);
        var absolute = h.absolutePos(pos);
        h.assertValueEqual(state.getAnalogOutputSignal(h.getLevel(), absolute, Direction.NORTH), 0, "空果篮无信号");
        basket.putOn(new ItemStack(Items.APPLE));
        h.assertValueEqual(state.getAnalogOutputSignal(h.getLevel(), absolute, Direction.NORTH), 1, "一颗苹果输出一级");
        basket.putOn(new ItemStack(Items.APPLE, 63));
        h.assertValueEqual(state.getAnalogOutputSignal(h.getLevel(), absolute, Direction.NORTH), 2, "仅一槽满时按全部八槽计算");
        for (int i = 1; i < 8; i++) {
            basket.putOn(new ItemStack(Items.APPLE, 64));
        }
        h.assertValueEqual(state.getAnalogOutputSignal(h.getLevel(), absolute, Direction.NORTH), 15, "全满果篮输出十五级");
        h.succeed();
    }

    private static void compost(GameTestHelper h) {
        var low = List.of(ModItems.TOMATO_SEED, ModItems.CHILI_SEED, ModItems.LETTUCE_SEED, ModItems.WILD_RICE_SEED,
                ModItems.RICE_SEED, ModItems.TEA_SEED, ModItems.FRESH_TEA_LEAVES, ModItems.DRIED_TEA_LEAVES);
        var medium = List.of(ModItems.TOMATO, ModItems.RED_CHILI, ModItems.GREEN_CHILI, ModItems.LETTUCE, ModItems.RICE_PANICLE);
        var chances = Map.of(low, ContextIntProviders.COMPOSTABLE_LOW, medium, ContextIntProviders.COMPOSTABLE_MEDIUM,
                List.of(ModItems.CATERPILLAR), ContextIntProviders.COMPOSTABLE_ALWAYS_ADD_ONE);
        chances.forEach((items, chance) -> items.forEach(item -> {
            var stack = new ItemStack(item.get());
            h.assertValueEqual(stack.get(DataComponents.COMPOSTABLE), new Compostable(chance), "保留堆肥概率 " + item.getId());
            var villager = stack.getData(NeoForgeDataMaps.VILLAGER_COMPOSTABLES);
            h.assertTrue(villager != null && villager.canVillagerCompost(), "农民仍可堆肥 " + item.getId());
        }));
        h.succeed();
    }

    private static void lunchBag(GameTestHelper h) {
        var player = h.makeMockPlayer(GameType.SURVIVAL);
        var bag = new ItemStack(ModItems.TRANSMUTATION_LUNCH_BAG.get());
        var contents = TransmutationLunchBagItem.getItems(bag);
        contents.setStackInSlot(0, new ItemStack(ModItems.COOKED_RICE.get(), 2));
        contents.setStackInSlot(1, PotionContents.createItemStack(Items.POTION, Potions.WATER));
        contents.setStackInSlot(2, PotionContents.createItemStack(Items.POTION, Potions.WATER));
        TransmutationLunchBagItem.setItems(bag, contents);
        bag = roundTrip(h, bag);
        player.setItemInHand(MAIN_HAND, bag);
        player.getFoodData().setFoodLevel(14);
        h.assertTrue(bag.use(h.getLevel(), player, MAIN_HAND).consumesAction(), "饥饿时可以使用午餐袋");
        bag.finishUsingItem(h.getLevel(), player);
        player.stopUsingItem();
        h.assertValueEqual(player.getFoodData().getFoodLevel(), 20, "米饭补满六点饥饿值");
        h.assertValueEqual(player.getInventory().countItem(Items.BOWL), 1, "只返还一个空碗");
        h.assertValueEqual(player.getInventory().countItem(Items.GLASS_BOTTLE), 0, "吃饱后立即停止，不再喝药水");
        h.assertTrue(bag.use(h.getLevel(), player, MAIN_HAND).consumesAction(), "饱食时仍可喝药水");
        bag.finishUsingItem(h.getLevel(), player);
        player.stopUsingItem();
        var remaining = TransmutationLunchBagItem.getItems(bag);
        h.assertValueEqual(remaining.getStackInSlot(0).getCount(), 1, "饱食时跳过剩余米饭");
        h.assertTrue(remaining.getStackInSlot(1).isEmpty() && remaining.getStackInSlot(2).is(Items.POTION),
                "饱食时只喝第一瓶药水");
        h.assertValueEqual(player.getInventory().countItem(Items.GLASS_BOTTLE), 1, "只返还一个玻璃瓶");
        h.succeed();
    }
}
