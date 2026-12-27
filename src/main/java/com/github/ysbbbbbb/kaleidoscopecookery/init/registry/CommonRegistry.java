package com.github.ysbbbbbb.kaleidoscopecookery.init.registry;

import com.github.ysbbbbbb.kaleidoscopecookery.KaleidoscopeCookery;
import com.github.ysbbbbbb.kaleidoscopecookery.block.decoration.PlateBlock;
import com.github.ysbbbbbb.kaleidoscopecookery.block.dispenser.BambooTrayDispenseBehavior;
import com.github.ysbbbbbb.kaleidoscopecookery.block.dispenser.ChoppingBoardDispenseBehavior;
import com.github.ysbbbbbb.kaleidoscopecookery.block.dispenser.CookeryDispenseBehavior;
import com.github.ysbbbbbb.kaleidoscopecookery.block.dispenser.FruitBasketDispenseBehavior;
import com.github.ysbbbbbb.kaleidoscopecookery.block.dispenser.OilPotDispenseBehavior;
import com.github.ysbbbbbb.kaleidoscopecookery.block.dispenser.PotDispenseBehavior;
import com.github.ysbbbbbb.kaleidoscopecookery.block.dispenser.StockpotDispenseBehavior;
import com.github.ysbbbbbb.kaleidoscopecookery.block.dispenser.TeapotDispenseBehavior;
import com.github.ysbbbbbb.kaleidoscopecookery.block.drink.TeacupBlock;
import com.github.ysbbbbbb.kaleidoscopecookery.block.food.FoodBiteBlock;
import com.github.ysbbbbbb.kaleidoscopecookery.block.food.FoodBiteOneByTwoBlock;
/*
import com.github.ysbbbbbb.kaleidoscopecookery.compat.create.CreateCompat;
*/
import com.github.ysbbbbbb.kaleidoscopecookery.compat.farmersdelight.FarmersDelightCompat;
import com.github.ysbbbbbb.kaleidoscopecookery.compat.harvest.HarvestCompat;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModSoupBases;
import com.github.ysbbbbbb.kaleidoscopecookery.item.BowlFoodBlockItem;
import com.github.ysbbbbbb.kaleidoscopecookery.item.KitchenShovelItem;
import com.github.ysbbbbbb.kaleidoscopecookery.item.PlateBlockItem;
import com.github.ysbbbbbb.kaleidoscopecookery.item.TeacupItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.DefaultDataComponentsBoundEvent;
import net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

@EventBusSubscriber(modid = KaleidoscopeCookery.MOD_ID)
public class CommonRegistry {
    private static boolean stockpotDispenserRegistered;

    @SubscribeEvent
    public static void onComponentsBound(DefaultDataComponentsBoundEvent event) {
        // 汤底的展示物品栈需要等物品组件绑定后才能创建，重载数据包时避免重复包装发射器行为。
        if (event.getUpdateCause() == DefaultDataComponentsBoundEvent.UpdateCause.SERVER_DATA_LOAD && !stockpotDispenserRegistered) {
            StockpotDispenseBehavior.register();
            stockpotDispenserRegistered = true;
        }
    }

    @SubscribeEvent
    public static void onSetupEvent(FMLCommonSetupEvent event) {
        event.enqueueWork(ModSoupBases::registerAll);
        event.enqueueWork(CommonRegistry::modCompat);
        event.enqueueWork(CommonRegistry::addDispenserBehavior);
        event.enqueueWork(() -> NeoForge.EVENT_BUS.addListener(UseItemOnBlockEvent.class, KitchenShovelItem::onUseCampfire));
    }

    @SubscribeEvent
    public static void onBlockRegistryEvent(RegisterEvent event) {
        if (event.getRegistry().equals(BuiltInRegistries.BLOCK)) {
            // 方块类食物
            FoodBiteRegistry.FOOD_DATA_MAP.forEach((resourceLocation, data) ->
                    event.register(BuiltInRegistries.BLOCK.key(), resourceLocation, () -> {
                        BlockBehaviour.Properties properties = blockProperties(resourceLocation);
                        FoodBiteBlock biteBlock;
                        if (data.blockType() == FoodBiteRegistry.BlockType.ONE_BY_TWO) {
                            biteBlock = new FoodBiteOneByTwoBlock(properties, data.blockFood(), data.maxBites(), data.animateTick());
                        } else {
                            biteBlock = new FoodBiteBlock(properties, data.blockFood(), data.maxBites(), data.animateTick());
                        }

                        VoxelShape aabb = data.getAABB();
                        if (aabb != null) {
                            biteBlock.setAABB(aabb);
                        }
                        return biteBlock;
                    }));

            // 方块类茶水
            TeacupRegistry.TEACUP_DATA_MAP.forEach((resourceLocation, data) ->
                    event.register(BuiltInRegistries.BLOCK.key(), resourceLocation, () -> {
                        TeacupBlock teacupBlock = new TeacupBlock(blockProperties(resourceLocation), data.getMaxCount(), data.getAnimateTick());

                        VoxelShape aabb = data.getAABB();
                        if (aabb != null) {
                            teacupBlock.setAABB(aabb);
                        }
                        return teacupBlock;
                    }));

            // 方块类盘装食物
            PlateRegistry.PLATE_DATA_MAP.forEach((resourceLocation, data) -> {
                event.register(BuiltInRegistries.BLOCK.key(), resourceLocation, () -> {
                    PlateBlock plateBlock = new PlateBlock(blockProperties(resourceLocation), data.getMaxCount(), data.getServingItems());

                    VoxelShape aabb = data.getAABB();
                    if (aabb != null) {
                        plateBlock.setAABB(aabb);
                    }
                    return plateBlock;
                });
            });
        }

        if (event.getRegistry().equals(BuiltInRegistries.ITEM)) {
            FoodBiteRegistry.FOOD_DATA_MAP.forEach((resourceLocation, data) -> {
                Block block = BuiltInRegistries.BLOCK.getValue(resourceLocation);
                // 选取第一个掉落物作为 usingConvertsTo
                ItemLike first = data.getLootItems().getFirst();
                event.register(BuiltInRegistries.ITEM.key(), resourceLocation,
                        () -> new BowlFoodBlockItem(blockItemProperties(resourceLocation), block, data.itemFood(), first));
            });

            TeacupRegistry.TEACUP_DATA_MAP.forEach((resourceLocation, data) -> {
                Block block = BuiltInRegistries.BLOCK.getValue(resourceLocation);
                event.register(BuiltInRegistries.ITEM.key(), resourceLocation,
                        () -> new TeacupItem(blockItemProperties(resourceLocation), block, data.getEffects()));
            });

            PlateRegistry.PLATE_DATA_MAP.forEach((resourceLocation, data) -> {
                Block block = BuiltInRegistries.BLOCK.getValue(resourceLocation);
                event.register(BuiltInRegistries.ITEM.key(), resourceLocation,
                        () -> new PlateBlockItem(block, blockItemProperties(resourceLocation), resourceLocation.getPath()));
            });
        }
    }

    private static BlockBehaviour.Properties blockProperties(Identifier id) {
        return BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, id));
    }

    private static Item.Properties blockItemProperties(Identifier id) {
        return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).useBlockDescriptionPrefix();
    }

    private static void modCompat() {
        FarmersDelightCompat.init();
        /*
        CreateCompat.init();
        */
        HarvestCompat.init();
    }

    private static void addDispenserBehavior() {
        CookeryDispenseBehavior.registerBehavior(ModItems.OIL_POT.get(), new OilPotDispenseBehavior());
        CookeryDispenseBehavior.registerBehavior(ModItems.BAMBOO_TRAY.get(), new BambooTrayDispenseBehavior());
        CookeryDispenseBehavior.registerBehavior(ModItems.TEAPOT.get(), new TeapotDispenseBehavior());
        CookeryDispenseBehavior.registerBehavior(ModItems.FRUIT_BASKET.get(), new FruitBasketDispenseBehavior());

        ChoppingBoardDispenseBehavior.register();
        PotDispenseBehavior.register();
    }
}
