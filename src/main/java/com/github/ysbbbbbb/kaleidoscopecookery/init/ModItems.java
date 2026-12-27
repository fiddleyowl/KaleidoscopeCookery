package com.github.ysbbbbbb.kaleidoscopecookery.init;

import com.github.ysbbbbbb.kaleidoscopecookery.KaleidoscopeCookery;
import com.github.ysbbbbbb.kaleidoscopecookery.item.*;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.*;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(KaleidoscopeCookery.MOD_ID);

    // 厨具
    public static DeferredItem<Item> STOVE = ITEMS.registerItem("stove",
            properties -> new WithTooltipsBlockItem(ModBlocks.STOVE.get(), properties.useBlockDescriptionPrefix(), "stove"));
    public static DeferredItem<Item> POT = ITEMS.registerItem("pot",
            properties -> new WithTooltipsBlockItem(ModBlocks.POT.get(), properties.useBlockDescriptionPrefix(), "pot", "pot.fail"));
    public static DeferredItem<Item> STOCKPOT = ITEMS.registerItem("stockpot",
            properties -> new WithTooltipsBlockItem(ModBlocks.STOCKPOT.get(), properties.useBlockDescriptionPrefix(), "stockpot", "stockpot.fail"));
    public static DeferredItem<Item> STOCKPOT_LID = ITEMS.registerItem("stockpot_lid", StockpotLidItem::new);
    public static DeferredItem<Item> CHOPPING_BOARD = ITEMS.registerItem("chopping_board",
            properties -> new WithTooltipsBlockItem(ModBlocks.CHOPPING_BOARD.get(), properties.useBlockDescriptionPrefix(), "chopping_board"));
    public static DeferredItem<Item> KITCHENWARE_RACKS = ITEMS.registerItem("kitchenware_racks",
            properties -> new WithTooltipsBlockItem(ModBlocks.KITCHENWARE_RACKS.get(), properties.useBlockDescriptionPrefix(), "kitchenware_racks"));
    public static DeferredItem<Item> KITCHEN_SHELF = ITEMS.registerItem("kitchen_shelf",
            properties -> new BlockItem(ModBlocks.KITCHEN_SHELF.get(), properties.useBlockDescriptionPrefix()));
    public static DeferredItem<Item> BAMBOO_TRAY = ITEMS.registerItem("bamboo_tray",
            properties -> new BlockItem(ModBlocks.BAMBOO_TRAY.get(), properties.useBlockDescriptionPrefix()));
    public static DeferredItem<Item> SHAWARMA_SPIT = ITEMS.registerItem("shawarma_spit",
            properties -> new WithTooltipsBlockItem(ModBlocks.SHAWARMA_SPIT.get(), properties.useBlockDescriptionPrefix(), "shawarma_spit"));
    public static DeferredItem<Item> MILLSTONE = ITEMS.registerItem("millstone",
            properties -> new WithTooltipsBlockItem(ModBlocks.MILLSTONE.get(), properties.useBlockDescriptionPrefix(), "millstone"));
    public static DeferredItem<Item> STEAMER = ITEMS.registerItem("steamer", SteamerItem::new);

    // 茶
    public static DeferredItem<Item> TEAPOT = ITEMS.registerItem("teapot", TeapotItem::new);
    public static DeferredItem<Item> EMPTY_CUP = ITEMS.registerItem("empty_cup", EmptyCupItem::new);
    public static DeferredItem<Item> TIEGUANYIN_TEA_BAG = ITEMS.registerSimpleItem("tieguanyin_tea_bag");
    public static DeferredItem<Item> BILUOCHUN_TEA_BAG = ITEMS.registerSimpleItem("biluochun_tea_bag");
    public static DeferredItem<Item> OOLONG_TEA_BAG = ITEMS.registerSimpleItem("oolong_tea_bag");
    public static DeferredItem<Item> SAKURA_FUBUKI_TEA_BAG = ITEMS.registerSimpleItem("sakura_fubuki_tea_bag");
    public static DeferredItem<Item> BARLEY_TEA_BAG = ITEMS.registerSimpleItem("barley_tea_bag");
    public static DeferredItem<Item> BUTTER_TEA_BAG = ITEMS.registerSimpleItem("butter_tea_bag");
    public static DeferredItem<Item> CLAY_POT_MILK_TEA = ITEMS.registerItem("clay_pot_milk_tea",
            properties -> new ClayPotMilkTeaItem(ModBlocks.CLAY_POT_MILK_TEA.get(), properties));

    // 垃圾桶
    public static DeferredItem<Item> TRASH_CAN = ITEMS.registerItem("trash_can",
            properties -> new BlockItem(ModBlocks.TRASH_CAN.get(), properties.useBlockDescriptionPrefix()));

    // 油
    public static DeferredItem<Item> OIL = ITEMS.registerItem("oil", OilItem::new);
    public static DeferredItem<Item> OIL_POT = ITEMS.registerItem("oil_pot", OilPotItem::new);
    public static DeferredItem<Item> OIL_BLOCK = ITEMS.registerItem("oil_block",
            properties -> new BlockItem(ModBlocks.OIL_BLOCK.get(), properties.useBlockDescriptionPrefix()));
    public static DeferredItem<Item> ENAMEL_BASIN = ITEMS.registerItem("enamel_basin",
            properties -> new WithTooltipsBlockItem(ModBlocks.ENAMEL_BASIN.get(), properties.useBlockDescriptionPrefix(), "enamel_basin"));

    // 杂项
    public static DeferredItem<Item> CHILI_RISTRA = ITEMS.registerItem("chili_ristra",
            properties -> new BlockItem(ModBlocks.CHILI_RISTRA.get(), properties.useBlockDescriptionPrefix()));
    public static DeferredItem<Item> STRUNG_MUSHROOMS = ITEMS.registerItem("strung_mushrooms",
            properties -> new BlockItem(ModBlocks.STRUNG_MUSHROOMS.get(), properties.useBlockDescriptionPrefix()));
    public static DeferredItem<Item> STRAW_BLOCK = ITEMS.registerItem("straw_block",
            properties -> new BlockItem(ModBlocks.STRAW_BLOCK.get(), properties.useBlockDescriptionPrefix()));
    public static DeferredItem<Item> FRUIT_BASKET = ITEMS.registerItem("fruit_basket",
            properties -> new FruitBasketItem(properties.useBlockDescriptionPrefix()));
    public static DeferredItem<Item> SCARECROW = ITEMS.registerItem("scarecrow", ScarecrowItem::new);
    public static DeferredItem<Item> RECIPE_ITEM = ITEMS.registerItem("recipe_item", RecipeItem::new);
    public static DeferredItem<Item> RECIPE_BINDER = ITEMS.registerItem("recipe_binder", RecipeBinderItem::new);
    public static DeferredItem<Item> TRANSMUTATION_LUNCH_BAG = ITEMS.registerItem("transmutation_lunch_bag", TransmutationLunchBagItem::new);
    public static DeferredItem<Item> TEA_BANNER = ITEMS.registerItem("tea_banner", TeaBannerItem::new);

    // 工具
    public static DeferredItem<Item> IRON_KITCHEN_KNIFE = ITEMS.registerItem("iron_kitchen_knife",
            properties -> new KitchenKnifeItem(ToolMaterial.IRON, properties));
    public static DeferredItem<Item> GOLD_KITCHEN_KNIFE = ITEMS.registerItem("gold_kitchen_knife",
            properties -> new KitchenKnifeItem(ToolMaterial.GOLD, properties));
    public static DeferredItem<Item> DIAMOND_KITCHEN_KNIFE = ITEMS.registerItem("diamond_kitchen_knife",
            properties -> new KitchenKnifeItem(ToolMaterial.DIAMOND, properties));
    public static DeferredItem<Item> NETHERITE_KITCHEN_KNIFE = ITEMS.registerItem("netherite_kitchen_knife",
            properties -> new KitchenKnifeItem(ToolMaterial.NETHERITE, properties.fireResistant()));
    public static DeferredItem<Item> KITCHEN_SHOVEL = ITEMS.registerItem("kitchen_shovel", KitchenShovelItem::new);
    public static DeferredItem<Item> SICKLE = ITEMS.registerItem("sickle", SickleItem::new);

    // 服装
    public static DeferredItem<Item> STRAW_HAT = ITEMS.registerItem("straw_hat", properties -> new StrawHatItem(false, properties));
    public static DeferredItem<Item> STRAW_HAT_FLOWER = ITEMS.registerItem("straw_hat_flower", properties -> new StrawHatItem(true, properties));
    public static final DeferredItem<Item> FARMER_CHEST_PLATE = ITEMS.registerSimpleItem("farmer_chest_plate",
            properties -> ModArmorMaterials.farmerArmor(properties, ArmorType.CHESTPLATE));
    public static final DeferredItem<Item> FARMER_LEGGINGS = ITEMS.registerSimpleItem("farmer_leggings",
            properties -> ModArmorMaterials.farmerArmor(properties, ArmorType.LEGGINGS));
    public static final DeferredItem<Item> FARMER_BOOTS = ITEMS.registerSimpleItem("farmer_boots",
            properties -> ModArmorMaterials.farmerArmor(properties, ArmorType.BOOTS));

    // 种子
    public static DeferredItem<Item> TOMATO_SEED = ITEMS.registerItem("tomato_seed",
            properties -> new WithTooltipsBlockItem(ModBlocks.TOMATO_CROP.get(), properties.compostable(ContextIntProviders.COMPOSTABLE_LOW).useItemDescriptionPrefix(), "crop_seed"));
    public static DeferredItem<Item> CHILI_SEED = ITEMS.registerItem("chili_seed",
            properties -> new WithTooltipsBlockItem(ModBlocks.CHILI_CROP.get(), properties.compostable(ContextIntProviders.COMPOSTABLE_LOW).useItemDescriptionPrefix(), "crop_seed"));
    public static DeferredItem<Item> LETTUCE_SEED = ITEMS.registerItem("lettuce_seed",
            properties -> new WithTooltipsBlockItem(ModBlocks.LETTUCE_CROP.get(), properties.compostable(ContextIntProviders.COMPOSTABLE_LOW).useItemDescriptionPrefix(), "crop_seed"));
    public static DeferredItem<Item> RICE_SEED = ITEMS.registerItem("rice", properties -> new RiceItem(properties.compostable(ContextIntProviders.COMPOSTABLE_LOW)));
    public static DeferredItem<Item> WILD_RICE_SEED = ITEMS.registerItem("wild_rice",
            properties -> new WithTooltipsBlockItem(ModBlocks.RICE_CROP.get(), properties.compostable(ContextIntProviders.COMPOSTABLE_LOW).useItemDescriptionPrefix(), "crop_seed"));
    public static DeferredItem<Item> TEA_SEED = ITEMS.registerItem("tea_seed",
            properties -> new WithTooltipsBlockItem(ModBlocks.TEA_TREE.get(), properties.compostable(ContextIntProviders.COMPOSTABLE_LOW).useItemDescriptionPrefix(), "crop_seed"));

    // 凳子
    public static DeferredItem<Item> COOK_STOOL_OAK = ITEMS.registerItem("cook_stool_oak",
            properties -> new BlockItem(ModBlocks.COOK_STOOL_OAK.get(), properties.useBlockDescriptionPrefix()));
    public static DeferredItem<Item> COOK_STOOL_SPRUCE = ITEMS.registerItem("cook_stool_spruce",
            properties -> new BlockItem(ModBlocks.COOK_STOOL_SPRUCE.get(), properties.useBlockDescriptionPrefix()));
    public static DeferredItem<Item> COOK_STOOL_ACACIA = ITEMS.registerItem("cook_stool_acacia",
            properties -> new BlockItem(ModBlocks.COOK_STOOL_ACACIA.get(), properties.useBlockDescriptionPrefix()));
    public static DeferredItem<Item> COOK_STOOL_BAMBOO = ITEMS.registerItem("cook_stool_bamboo",
            properties -> new BlockItem(ModBlocks.COOK_STOOL_BAMBOO.get(), properties.useBlockDescriptionPrefix()));
    public static DeferredItem<Item> COOK_STOOL_BIRCH = ITEMS.registerItem("cook_stool_birch",
            properties -> new BlockItem(ModBlocks.COOK_STOOL_BIRCH.get(), properties.useBlockDescriptionPrefix()));
    public static DeferredItem<Item> COOK_STOOL_CHERRY = ITEMS.registerItem("cook_stool_cherry",
            properties -> new BlockItem(ModBlocks.COOK_STOOL_CHERRY.get(), properties.useBlockDescriptionPrefix()));
    public static DeferredItem<Item> COOK_STOOL_CRIMSON = ITEMS.registerItem("cook_stool_crimson",
            properties -> new BlockItem(ModBlocks.COOK_STOOL_CRIMSON.get(), properties.useBlockDescriptionPrefix()));
    public static DeferredItem<Item> COOK_STOOL_DARK_OAK = ITEMS.registerItem("cook_stool_dark_oak",
            properties -> new BlockItem(ModBlocks.COOK_STOOL_DARK_OAK.get(), properties.useBlockDescriptionPrefix()));
    public static DeferredItem<Item> COOK_STOOL_JUNGLE = ITEMS.registerItem("cook_stool_jungle",
            properties -> new BlockItem(ModBlocks.COOK_STOOL_JUNGLE.get(), properties.useBlockDescriptionPrefix()));
    public static DeferredItem<Item> COOK_STOOL_MANGROVE = ITEMS.registerItem("cook_stool_mangrove",
            properties -> new BlockItem(ModBlocks.COOK_STOOL_MANGROVE.get(), properties.useBlockDescriptionPrefix()));
    public static DeferredItem<Item> COOK_STOOL_WARPED = ITEMS.registerItem("cook_stool_warped",
            properties -> new BlockItem(ModBlocks.COOK_STOOL_WARPED.get(), properties.useBlockDescriptionPrefix()));

    // 椅子
    public static DeferredItem<Item> CHAIR_OAK = ITEMS.registerItem("chair_oak",
            properties -> new BlockItem(ModBlocks.CHAIR_OAK.get(), properties.useBlockDescriptionPrefix()));
    public static DeferredItem<Item> CHAIR_SPRUCE = ITEMS.registerItem("chair_spruce",
            properties -> new BlockItem(ModBlocks.CHAIR_SPRUCE.get(), properties.useBlockDescriptionPrefix()));
    public static DeferredItem<Item> CHAIR_ACACIA = ITEMS.registerItem("chair_acacia",
            properties -> new BlockItem(ModBlocks.CHAIR_ACACIA.get(), properties.useBlockDescriptionPrefix()));
    public static DeferredItem<Item> CHAIR_BAMBOO = ITEMS.registerItem("chair_bamboo",
            properties -> new BlockItem(ModBlocks.CHAIR_BAMBOO.get(), properties.useBlockDescriptionPrefix()));
    public static DeferredItem<Item> CHAIR_BIRCH = ITEMS.registerItem("chair_birch",
            properties -> new BlockItem(ModBlocks.CHAIR_BIRCH.get(), properties.useBlockDescriptionPrefix()));
    public static DeferredItem<Item> CHAIR_CHERRY = ITEMS.registerItem("chair_cherry",
            properties -> new BlockItem(ModBlocks.CHAIR_CHERRY.get(), properties.useBlockDescriptionPrefix()));
    public static DeferredItem<Item> CHAIR_CRIMSON = ITEMS.registerItem("chair_crimson",
            properties -> new BlockItem(ModBlocks.CHAIR_CRIMSON.get(), properties.useBlockDescriptionPrefix()));
    public static DeferredItem<Item> CHAIR_DARK_OAK = ITEMS.registerItem("chair_dark_oak",
            properties -> new BlockItem(ModBlocks.CHAIR_DARK_OAK.get(), properties.useBlockDescriptionPrefix()));
    public static DeferredItem<Item> CHAIR_JUNGLE = ITEMS.registerItem("chair_jungle",
            properties -> new BlockItem(ModBlocks.CHAIR_JUNGLE.get(), properties.useBlockDescriptionPrefix()));
    public static DeferredItem<Item> CHAIR_MANGROVE = ITEMS.registerItem("chair_mangrove",
            properties -> new BlockItem(ModBlocks.CHAIR_MANGROVE.get(), properties.useBlockDescriptionPrefix()));
    public static DeferredItem<Item> CHAIR_WARPED = ITEMS.registerItem("chair_warped",
            properties -> new BlockItem(ModBlocks.CHAIR_WARPED.get(), properties.useBlockDescriptionPrefix()));

    // 桌子
    public static DeferredItem<Item> TABLE_OAK = ITEMS.registerItem("table_oak",
            properties -> new BlockItem(ModBlocks.TABLE_OAK.get(), properties.useBlockDescriptionPrefix()));
    public static DeferredItem<Item> TABLE_SPRUCE = ITEMS.registerItem("table_spruce",
            properties -> new BlockItem(ModBlocks.TABLE_SPRUCE.get(), properties.useBlockDescriptionPrefix()));
    public static DeferredItem<Item> TABLE_ACACIA = ITEMS.registerItem("table_acacia",
            properties -> new BlockItem(ModBlocks.TABLE_ACACIA.get(), properties.useBlockDescriptionPrefix()));
    public static DeferredItem<Item> TABLE_BAMBOO = ITEMS.registerItem("table_bamboo",
            properties -> new BlockItem(ModBlocks.TABLE_BAMBOO.get(), properties.useBlockDescriptionPrefix()));
    public static DeferredItem<Item> TABLE_BIRCH = ITEMS.registerItem("table_birch",
            properties -> new BlockItem(ModBlocks.TABLE_BIRCH.get(), properties.useBlockDescriptionPrefix()));
    public static DeferredItem<Item> TABLE_CHERRY = ITEMS.registerItem("table_cherry",
            properties -> new BlockItem(ModBlocks.TABLE_CHERRY.get(), properties.useBlockDescriptionPrefix()));
    public static DeferredItem<Item> TABLE_CRIMSON = ITEMS.registerItem("table_crimson",
            properties -> new BlockItem(ModBlocks.TABLE_CRIMSON.get(), properties.useBlockDescriptionPrefix()));
    public static DeferredItem<Item> TABLE_DARK_OAK = ITEMS.registerItem("table_dark_oak",
            properties -> new BlockItem(ModBlocks.TABLE_DARK_OAK.get(), properties.useBlockDescriptionPrefix()));
    public static DeferredItem<Item> TABLE_JUNGLE = ITEMS.registerItem("table_jungle",
            properties -> new BlockItem(ModBlocks.TABLE_JUNGLE.get(), properties.useBlockDescriptionPrefix()));
    public static DeferredItem<Item> TABLE_MANGROVE = ITEMS.registerItem("table_mangrove",
            properties -> new BlockItem(ModBlocks.TABLE_MANGROVE.get(), properties.useBlockDescriptionPrefix()));
    public static DeferredItem<Item> TABLE_WARPED = ITEMS.registerItem("table_warped",
            properties -> new BlockItem(ModBlocks.TABLE_WARPED.get(), properties.useBlockDescriptionPrefix()));
    public static DeferredItem<Item> LONG_BENCH = ITEMS.registerItem("long_bench",
            properties -> new BlockItem(ModBlocks.LONG_BENCH.get(), properties.useBlockDescriptionPrefix()));
    public static DeferredItem<Item> RED_LANTERN = ITEMS.registerItem("red_lantern",
            properties -> new BlockItem(ModBlocks.RED_LANTERN.get(), properties.useBlockDescriptionPrefix()));
    public static DeferredItem<Item> RED_LANTERN_STRING = ITEMS.registerItem("red_lantern_string", RedLanternStringItem::new);
    public static DeferredItem<Item> EIGHT_IMMORTALS_TABLE = ITEMS.registerItem("eight_immortals_table",
            properties -> new BlockItem(ModBlocks.EIGHT_IMMORTALS_TABLE.get(), properties.useBlockDescriptionPrefix()));

    // 蔬菜食材
    public static DeferredItem<Item> TOMATO = ITEMS.registerSimpleItem("tomato", properties -> ModFoods.TOMATO.applyTo(properties.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM)));
    public static DeferredItem<Item> RED_CHILI = ITEMS.registerItem("red_chili", properties -> new ChiliItem(2, properties.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM)));
    public static DeferredItem<Item> GREEN_CHILI = ITEMS.registerItem("green_chili", properties -> new ChiliItem(1, properties.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM)));
    public static DeferredItem<Item> LETTUCE = ITEMS.registerSimpleItem("lettuce", properties -> ModFoods.LETTUCE.applyTo(properties.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM)));
    public static DeferredItem<Item> RICE_PANICLE = ITEMS.registerSimpleItem("rice_panicle", properties -> properties.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM));
    public static DeferredItem<Item> FRESH_TEA_LEAVES = ITEMS.registerSimpleItem("fresh_tea_leaves", properties -> properties.compostable(ContextIntProviders.COMPOSTABLE_LOW));
    public static DeferredItem<Item> DRIED_TEA_LEAVES = ITEMS.registerSimpleItem("dried_tea_leaves", properties -> properties.compostable(ContextIntProviders.COMPOSTABLE_LOW));
    public static DeferredItem<Item> CATERPILLAR = ITEMS.registerItem("caterpillar",
            properties -> new WithTooltipsItem(ModFoods.CATERPILLAR.applyTo(properties.compostable(ContextIntProviders.COMPOSTABLE_ALWAYS_ADD_ONE)), "caterpillar"));

    // 果串
    public static DeferredItem<Item> GLOW_BERRY_SKEWER = ITEMS.registerItem("glow_berry_skewer", properties -> new FruitSkewerItem(properties, ModFoods.BERRY_SKEWER));
    public static DeferredItem<Item> SWEET_BERRY_SKEWER = ITEMS.registerItem("sweet_berry_skewer", properties -> new FruitSkewerItem(properties, ModFoods.BERRY_SKEWER));
    public static DeferredItem<Item> CHORUS_FRUIT_SKEWER = ITEMS.registerItem("chorus_fruit_skewer", properties -> new FruitSkewerItem(properties, ModFoods.FRUIT_SKEWER));
    public static DeferredItem<Item> APPLE_SKEWER = ITEMS.registerItem("apple_skewer", properties -> new FruitSkewerItem(properties, ModFoods.FRUIT_SKEWER));
    public static DeferredItem<Item> CATERPILLAR_SKEWER = ITEMS.registerItem("caterpillar_skewer", properties -> new FruitSkewerItem(properties, ModFoods.CATERPILLAR_SKEWER));

    // 裹糖果串
    public static DeferredItem<Item> CANDIED_GLOW_BERRY_SKEWER = ITEMS.registerItem("candied_glow_berry_skewer",
            properties -> new CandiedSkewerItem(properties.overrideDescription(ModBlocks.CANDIED_GLOW_BERRY_SKEWER_UPRIGHT.get().getDescriptionId()),
                    ModBlocks.CANDIED_GLOW_BERRY_SKEWER_UPRIGHT, ModBlocks.CANDIED_GLOW_BERRY_SKEWER_SIDE, ModFoods.CANDIED_GLOW_BERRY_SKEWER, MobEffects.GLOWING, 5 * 20));
    public static DeferredItem<Item> CANDIED_SWEET_BERRY_SKEWER = ITEMS.registerItem("candied_sweet_berry_skewer",
            properties -> new CandiedSkewerItem(properties.overrideDescription(ModBlocks.CANDIED_SWEET_BERRY_SKEWER_UPRIGHT.get().getDescriptionId()),
                    ModBlocks.CANDIED_SWEET_BERRY_SKEWER_UPRIGHT, ModBlocks.CANDIED_SWEET_BERRY_SKEWER_SIDE, ModFoods.CANDIED_SWEET_BERRY_SKEWER));
    public static DeferredItem<Item> CANDIED_CHORUS_FRUIT_SKEWER = ITEMS.registerItem("candied_chorus_fruit_skewer",
            properties -> new CandiedSkewerItem(properties.overrideDescription(ModBlocks.CANDIED_CHORUS_FRUIT_SKEWER_UPRIGHT.get().getDescriptionId()),
                    ModBlocks.CANDIED_CHORUS_FRUIT_SKEWER_UPRIGHT, ModBlocks.CANDIED_CHORUS_FRUIT_SKEWER_SIDE, ModFoods.CANDIED_FRUIT_SKEWER));
    public static DeferredItem<Item> CANDIED_APPLE_SKEWER = ITEMS.registerItem("candied_apple_skewer",
            properties -> new CandiedSkewerItem(properties.overrideDescription(ModBlocks.CANDIED_APPLE_SKEWER_UPRIGHT.get().getDescriptionId()),
                    ModBlocks.CANDIED_APPLE_SKEWER_UPRIGHT, ModBlocks.CANDIED_APPLE_SKEWER_SIDE, ModFoods.CANDIED_FRUIT_SKEWER));
    public static DeferredItem<Item> CANDIED_CATERPILLAR_SKEWER = ITEMS.registerItem("candied_caterpillar_skewer",
            properties -> new CandiedSkewerItem(properties.overrideDescription(ModBlocks.CANDIED_CATERPILLAR_SKEWER_UPRIGHT.get().getDescriptionId()),
                    ModBlocks.CANDIED_CATERPILLAR_SKEWER_UPRIGHT, ModBlocks.CANDIED_CATERPILLAR_SKEWER_SIDE, ModFoods.CANDIED_CATERPILLAR_SKEWER, MobEffects.NAUSEA, 15 * 20));

    // 面类食材
    public static DeferredItem<Item> FLOUR = ITEMS.registerItem("flour", FlourItem::new);
    public static DeferredItem<Item> RAW_DOUGH = ITEMS.registerItem("raw_dough", RawDoughItem::new);
    public static DeferredItem<Item> RAW_NOODLES = ITEMS.registerSimpleItem("raw_noodles");
    public static DeferredItem<Item> STUFFED_DOUGH_FOOD = ITEMS.registerSimpleItem("stuffed_dough_food");
    public static DeferredItem<Item> RAW_ZONGZI = ITEMS.registerSimpleItem("raw_zongzi");
    public static DeferredItem<Item> RAW_BAMBOO_TUBE_RICE = ITEMS.registerSimpleItem("raw_bamboo_tube_rice");

    // 基础食物
    public static DeferredItem<Item> FRIED_EGG = ITEMS.registerSimpleItem("fried_egg", properties -> ModFoods.FRIED_EGG.applyTo(properties));
    public static DeferredItem<Item> TEA_EGG = ITEMS.registerItem("tea_egg", properties -> new FoodWithEffectsItem(properties, ModFoods.TEA_EGG));
    public static DeferredItem<Item> DONKEY_BURGER = ITEMS.registerItem("donkey_burger", properties -> new FoodWithEffectsItem(properties, ModFoods.DONKEY_BURGER));
    public static DeferredItem<Item> BAOZI = ITEMS.registerItem("baozi", properties -> new FoodWithEffectsItem(properties, ModFoods.BAOZI));
    public static DeferredItem<Item> SHENGJIAN_MANTOU = ITEMS.registerItem("shengjian_mantou", properties -> new FoodWithEffectsItem(properties, ModFoods.SHENGJIAN_MANTOU_ITEM));
    public static DeferredItem<Item> DUMPLING = ITEMS.registerSimpleItem("dumpling", properties -> ModFoods.DUMPLING.applyTo(properties));
    public static DeferredItem<Item> SAMSA = ITEMS.registerItem("samsa", properties -> new FoodWithEffectsItem(properties, ModFoods.SAMSA));
    public static DeferredItem<Item> MANTOU = ITEMS.registerItem("mantou", properties -> new FoodWithEffectsItem(properties, ModFoods.MANTOU));
    public static DeferredItem<Item> MEAT_PIE = ITEMS.registerItem("meat_pie", properties -> new FoodWithEffectsItem(properties, ModFoods.MEAT_PIE));
    public static DeferredItem<Item> QINGTUAN = ITEMS.registerItem("qingtuan", properties -> new FoodWithEffectsItem(properties, ModFoods.QINGTUAN));
    public static DeferredItem<Item> STICKY_CANDY = ITEMS.registerItem("sticky_candy", properties -> new FoodWithEffectsItem(properties, ModFoods.STICKY_CANDY));
    public static DeferredItem<Item> STICKY_RICE_CAKE = ITEMS.registerItem("sticky_rice_cake", properties -> new FoodWithEffectsItem(properties, ModFoods.STICKY_RICE_CAKE));
    public static DeferredItem<Item> ZONGZI = ITEMS.registerItem("zongzi", properties -> new FoodWithEffectsItem(properties, ModFoods.ZONGZI));
    public static DeferredItem<Item> BAMBOO_TUBE_RICE = ITEMS.registerItem("bamboo_tube_rice", properties -> new BambooTubeRiceBlockItem(properties.useBlockDescriptionPrefix(), ModBlocks.BAMBOO_TUBE_RICE.get(), ModFoods.BAMBOO_TUBE_RICE));

    // 小碗菜和盖饭
    public static DeferredItem<Item> COOKED_RICE = ITEMS.registerItem("cooked_rice",
            properties -> new BowlFoodOnlyItem(properties.usingConvertsTo(Items.BOWL), ModFoods.COOKED_RICE, Items.BOWL));
    public static DeferredItem<Item> EGG_FRIED_RICE = ITEMS.registerItem("egg_fried_rice", properties -> new BowlFoodOnlyItem(properties, ModFoods.EGG_FRIED_RICE));
    public static DeferredItem<Item> SCRAMBLE_EGG_WITH_TOMATOES = ITEMS.registerItem("scramble_egg_with_tomatoes", properties -> new BowlFoodOnlyItem(properties, ModFoods.SCRAMBLE_EGG_WITH_TOMATOES));
    public static DeferredItem<Item> SCRAMBLE_EGG_WITH_TOMATOES_RICE_BOWL = ITEMS.registerItem("scramble_egg_with_tomatoes_rice_bowl", properties -> new BowlFoodOnlyItem(properties, ModFoods.SCRAMBLE_EGG_WITH_TOMATOES_RICE_BOWL));
    public static DeferredItem<Item> BRAISED_BEEF = ITEMS.registerItem("braised_beef", properties -> new BowlFoodOnlyItem(properties, ModFoods.BRAISED_BEEF));
    public static DeferredItem<Item> BRAISED_BEEF_RICE_BOWL = ITEMS.registerItem("braised_beef_rice_bowl", properties -> new BowlFoodOnlyItem(properties, ModFoods.BRAISED_BEEF_RICE_BOWL));
    public static DeferredItem<Item> STIR_FRIED_PORK_WITH_PEPPERS = ITEMS.registerItem("stir_fried_pork_with_peppers", properties -> new BowlFoodOnlyItem(properties, ModFoods.STIR_FRIED_PORK_WITH_PEPPERS));
    public static DeferredItem<Item> STIR_FRIED_PORK_WITH_PEPPERS_RICE_BOWL = ITEMS.registerItem("stir_fried_pork_with_peppers_rice_bowl", properties -> new BowlFoodOnlyItem(properties, ModFoods.STIR_FRIED_PORK_WITH_PEPPERS_RICE_BOWL));
    public static DeferredItem<Item> SWEET_AND_SOUR_PORK = ITEMS.registerItem("sweet_and_sour_pork", properties -> new BowlFoodOnlyItem(properties, ModFoods.SWEET_AND_SOUR_PORK));
    public static DeferredItem<Item> SWEET_AND_SOUR_PORK_RICE_BOWL = ITEMS.registerItem("sweet_and_sour_pork_rice_bowl", properties -> new BowlFoodOnlyItem(properties, ModFoods.SWEET_AND_SOUR_PORK_RICE_BOWL));
    public static DeferredItem<Item> FISH_FLAVORED_SHREDDED_PORK = ITEMS.registerItem("fish_flavored_shredded_pork", properties -> new BowlFoodOnlyItem(properties, ModFoods.FISH_FLAVORED_SHREDDED_PORK));
    public static DeferredItem<Item> FISH_FLAVORED_SHREDDED_PORK_RICE_BOWL = ITEMS.registerItem("fish_flavored_shredded_pork_rice_bowl", properties -> new BowlFoodOnlyItem(properties, ModFoods.FISH_FLAVORED_SHREDDED_PORK_RICE_BOWL));

    // 汤类
    public static DeferredItem<Item> PORK_BONE_SOUP = ITEMS.registerItem("pork_bone_soup", properties -> new BowlFoodOnlyItem(properties, ModFoods.PORK_BONE_SOUP));
    public static DeferredItem<Item> SEAFOOD_MISO_SOUP = ITEMS.registerItem("seafood_miso_soup", properties -> new BowlFoodOnlyItem(properties, ModFoods.SEAFOOD_MISO_SOUP));
    public static DeferredItem<Item> FEARSOME_THICK_SOUP = ITEMS.registerItem("fearsome_thick_soup", properties -> new BowlFoodOnlyItem(properties, ModFoods.FEARSOME_THICK_SOUP));
    public static DeferredItem<Item> LAMB_AND_RADISH_SOUP = ITEMS.registerItem("lamb_and_radish_soup", properties -> new BowlFoodOnlyItem(properties, ModFoods.LAMB_AND_RADISH_SOUP));
    public static DeferredItem<Item> BRAISED_BEEF_WITH_POTATOES = ITEMS.registerItem("braised_beef_with_potatoes", properties -> new BowlFoodOnlyItem(properties, ModFoods.BRAISED_BEEF_WITH_POTATOES));
    public static DeferredItem<Item> WILD_MUSHROOM_RABBIT_SOUP = ITEMS.registerItem("wild_mushroom_rabbit_soup", properties -> new BowlFoodOnlyItem(properties, ModFoods.WILD_MUSHROOM_RABBIT_SOUP));
    public static DeferredItem<Item> PUFFERFISH_SOUP = ITEMS.registerItem("pufferfish_soup", properties -> new BowlFoodOnlyItem(properties, ModFoods.PUFFERFISH_SOUP));
    public static DeferredItem<Item> BORSCHT = ITEMS.registerItem("borscht", properties -> new BowlFoodOnlyItem(properties, ModFoods.BORSCHT));
    public static DeferredItem<Item> BEEF_MEATBALL_SOUP = ITEMS.registerItem("beef_meatball_soup", properties -> new BowlFoodOnlyItem(properties, ModFoods.BEEF_MEATBALL_SOUP));
    public static DeferredItem<Item> CHICKEN_AND_MUSHROOM_STEW = ITEMS.registerItem("chicken_and_mushroom_stew", properties -> new BowlFoodOnlyItem(properties, ModFoods.CHICKEN_AND_MUSHROOM_STEW));
    public static DeferredItem<Item> LABA_CONGEE = ITEMS.registerItem("laba_congee", properties -> new BowlFoodOnlyItem(properties, ModFoods.LABA_CONGEE));

    // 面条类
    public static DeferredItem<Item> BEEF_NOODLE = ITEMS.registerItem("beef_noodle", properties -> new BowlFoodOnlyItem(properties, ModFoods.BEEF_NOODLE));
    public static DeferredItem<Item> HUI_NOODLE = ITEMS.registerItem("hui_noodle", properties -> new BowlFoodOnlyItem(properties, ModFoods.HUI_NOODLE));
    public static DeferredItem<Item> UDON_NOODLE = ITEMS.registerItem("udon_noodle", properties -> new BowlFoodOnlyItem(properties, ModFoods.UDON_NOODLE));
    public static DeferredItem<Item> HOT_DRY_NOODLES = ITEMS.registerItem("hot_dry_noodles", properties -> new BowlFoodOnlyItem(properties, ModFoods.HOT_DRY_NOODLES));

    // 生肉类
    public static DeferredItem<Item> SASHIMI = ITEMS.registerSimpleItem("sashimi", properties -> ModFoods.SASHIMI.applyTo(properties));
    public static DeferredItem<Item> RAW_LAMB_CHOPS = ITEMS.registerSimpleItem("raw_lamb_chops", properties -> ModFoods.RAW_LAMB_CHOPS.applyTo(properties));
    public static DeferredItem<Item> RAW_COW_OFFAL = ITEMS.registerSimpleItem("raw_cow_offal", properties -> ModFoods.RAW_COW_OFFAL.applyTo(properties));
    public static DeferredItem<Item> RAW_PORK_BELLY = ITEMS.registerSimpleItem("raw_pork_belly", properties -> ModFoods.RAW_PORK_BELLY.applyTo(properties));
    public static DeferredItem<Item> RAW_CUT_SMALL_MEATS = ITEMS.registerSimpleItem("raw_cut_small_meats", properties -> ModFoods.RAW_CUT_SMALL_MEATS.applyTo(properties));
    public static DeferredItem<Item> RAW_MEATBALL = ITEMS.registerSimpleItem("raw_meatball", properties -> ModFoods.RAW_MEATBALL.applyTo(properties));

    // 熟肉类
    public static DeferredItem<Item> COOKED_LAMB_CHOPS = ITEMS.registerSimpleItem("cooked_lamb_chops", properties -> ModFoods.COOKED_LAMB_CHOPS.applyTo(properties));
    public static DeferredItem<Item> COOKED_COW_OFFAL = ITEMS.registerSimpleItem("cooked_cow_offal", properties -> ModFoods.COOKED_COW_OFFAL.applyTo(properties));
    public static DeferredItem<Item> COOKED_PORK_BELLY = ITEMS.registerSimpleItem("cooked_pork_belly", properties -> ModFoods.COOKED_PORK_BELLY.applyTo(properties));
    public static DeferredItem<Item> COOKED_CUT_SMALL_MEATS = ITEMS.registerSimpleItem("cooked_cut_small_meats", properties -> ModFoods.COOKED_CUT_SMALL_MEATS.applyTo(properties));
    public static DeferredItem<Item> COOKED_MEATBALL = ITEMS.registerSimpleItem("cooked_meatball", properties -> ModFoods.COOKED_MEATBALL.applyTo(properties));

    // 特殊
    public static DeferredItem<Item> COLD_CUT_HAM_SLICES = ITEMS.registerItem("cold_cut_ham_slices",
            properties -> new LiftBlockItem(ModBlocks.COLD_CUT_HAM_SLICES.get(), properties.useBlockDescriptionPrefix(), "cold_cut_ham_slices"));
    public static DeferredItem<Item> HERCULES_HAM_BAT = ITEMS.registerItem("hercules_ham_bat",
            properties -> new HerculesHamBatItem(ModBlocks.HERCULES_HAM_BAT.get(), properties.useBlockDescriptionPrefix(), "hercules_ham_bat"));
}
