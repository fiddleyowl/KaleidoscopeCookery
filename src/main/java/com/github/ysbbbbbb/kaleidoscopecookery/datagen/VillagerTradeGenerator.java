package com.github.ysbbbbbb.kaleidoscopecookery.datagen;

import com.github.ysbbbbbb.kaleidoscopecookery.init.ModDataComponents;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModVillager;
import com.github.ysbbbbbb.kaleidoscopecookery.init.registry.FoodBiteRegistry;
import com.github.ysbbbbbb.kaleidoscopecookery.item.RecipeItem;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.trading.TradeCost;
import net.minecraft.world.item.trading.TradeSet;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.functions.EnchantWithLevelsFunction;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import static com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems.*;
import static net.minecraft.world.item.Items.*;

public class VillagerTradeGenerator {
    public static void create(GatherDataRegistryEntriesEvent event) {
        List<List<VillagerTrade>> trades = List.of(noviceTrades(), apprenticeTrades(), journeymanTrades(), expertTrades());
        event
                .add(Registries.VILLAGER_TRADE, context -> {
                    for (int level = 1; level <= trades.size(); level++) {
                        List<VillagerTrade> levelTrades = trades.get(level - 1);
                        for (int index = 0; index < levelTrades.size(); index++) {
                            context.register(tradeKey(level, index + 1), levelTrades.get(index));
                        }
                    }
                    context.register(tradeKey(5, 1), masterTrade(context));
                })
                .add(Registries.TRADE_SET, context -> {
                    for (int level = 1; level <= trades.size(); level++) {
                        registerTradeSet(context, level, trades.get(level - 1).size());
                    }
                    registerTradeSet(context, 5, 1);
                });
    }

    private static ResourceKey<VillagerTrade> tradeKey(int level, int index) {
        var setId = ModVillager.tradeSet(level).identifier();
        return ResourceKey.create(Registries.VILLAGER_TRADE,
                setId.withSuffix(String.format(Locale.ROOT, "/trade_%02d", index)));
    }

    private static void registerTradeSet(BootstrapContext<TradeSet> context, int level, int size) {
        var registry = context.lookup(Registries.VILLAGER_TRADE);
        List<Holder<VillagerTrade>> trades = new ArrayList<>();
        for (int index = 1; index <= size; index++) {
            trades.add(registry.getOrThrow(tradeKey(level, index)));
        }
        TradeSet tradeSet = new TradeSet(HolderSet.direct(trades), ContextIntProviders.exactly(Math.min(2, size)), false, Optional.empty());
        context.register(ModVillager.tradeSet(level), tradeSet);
    }

    // 新手交易（等级1）
    private static List<VillagerTrade> noviceTrades() {
        return List.of(
            trade(TOMATO.get(), 12, EMERALD, 1, 16, 2, 0.05f),
            trade(LETTUCE.get(), 16, EMERALD, 1, 16, 2, 0.05f),
            trade(RICE_SEED.get(), 20, EMERALD, 1, 16, 2, 0.05f),
            trade(RED_CHILI.get(), 12, EMERALD, 1, 16, 2, 0.05f),
            trade(GREEN_CHILI.get(), 8, EMERALD, 1, 12, 2, 0.1f),
            trade(CATERPILLAR.get(), 1, EMERALD, 1, 12, 2, 0.1f)
        );
    }

    // 学徒交易（等级2）
    private static List<VillagerTrade> apprenticeTrades() {
        return List.of(
            trade(EMERALD, 4, KITCHEN_SHOVEL.get(), 1, 12, 4, 0.1f),
            trade(EMERALD, 8, IRON_KITCHEN_KNIFE.get(), 1, 12, 4, 0.2f),
            trade(EMERALD, 3, STOCKPOT_LID.get(), 1, 16, 4, 0.1f),

            trade(EMERALD, 3,
                    recipe(RecipeItem.POT, SCRAMBLE_EGG_WITH_TOMATOES, FRIED_EGG, FRIED_EGG, FRIED_EGG, TOMATO, TOMATO, TOMATO),
                    16, 4, 0.1f),

            trade(EMERALD, 3,
                    recipe(RecipeItem.POT, BRAISED_BEEF, RAW_COW_OFFAL, RAW_COW_OFFAL, GREEN_CHILI, GREEN_CHILI),
                    16, 4, 0.1f),

            trade(EMERALD, 3,
                    recipe(RecipeItem.POT, SWEET_AND_SOUR_PORK.get(), SUGAR, SUGAR, SUGAR, PORKCHOP, PORKCHOP, PORKCHOP),
                    16, 4, 0.1f),

            trade(EMERALD, 3,
                    recipe(RecipeItem.POT, FISH_FLAVORED_SHREDDED_PORK.get(), BROWN_MUSHROOM, BROWN_MUSHROOM,
                            PORKCHOP, PORKCHOP, PORKCHOP, GREEN_CHILI.get()),
                    16, 4, 0.1f)
        );
    }

    // 老手交易（等级3）
    private static List<VillagerTrade> journeymanTrades() {
        return List.of(
            trade(FoodBiteRegistry.getItem(FoodBiteRegistry.DARK_CUISINE), 5, EMERALD, 2, 16, 5, 0.1f),

            trade(EMERALD, 3,
                    recipe(RecipeItem.STOCKPOT, PUFFERFISH_SOUP.get(), PUFFERFISH, PUFFERFISH, PUFFERFISH, SEAGRASS, SEAGRASS),
                    16, 4, 0.1f),

            trade(EMERALD, 3,
                    recipe(RecipeItem.STOCKPOT, BORSCHT.get(), BEEF, BEEF, TOMATO.get(), TOMATO.get(), LETTUCE.get()),
                    16, 4, 0.1f),

            trade(EMERALD, 3,
                    recipe(RecipeItem.STOCKPOT, BRAISED_BEEF_WITH_POTATOES.get(), BEEF, BEEF, BEEF, POTATO, POTATO, POTATO, POTATO),
                    16, 4, 0.1f)
        );
    }

    // 专家交易（等级4）
    private static List<VillagerTrade> expertTrades() {
        return List.of(
            // 汤类交易
            trade(PORK_BONE_SOUP.get(), 1, EMERALD, 1, 16, 10, 0.1f),
            trade(PUFFERFISH_SOUP.get(), 1, EMERALD, 4, 16, 10, 0.1f),
            trade(SEAFOOD_MISO_SOUP.get(), 1, EMERALD, 1, 16, 10, 0.1f),
            trade(LAMB_AND_RADISH_SOUP.get(), 1, EMERALD, 2, 16, 10, 0.1f),
            trade(BRAISED_BEEF_WITH_POTATOES.get(), 1, EMERALD, 2, 16, 10, 0.1f),
            trade(WILD_MUSHROOM_RABBIT_SOUP.get(), 1, EMERALD, 3, 16, 10, 0.1f),
            trade(BORSCHT.get(), 1, EMERALD, 2, 16, 10, 0.1f),
            trade(BEEF_MEATBALL_SOUP.get(), 1, EMERALD, 3, 16, 10, 0.1f),
            trade(FEARSOME_THICK_SOUP.get(), 1, EMERALD, 5, 16, 10, 0.1f),

            trade(EMERALD, 5,
                    recipe(RecipeItem.POT, FoodBiteRegistry.getItem(FoodBiteRegistry.DONGPO_PORK),
                            BAMBOO, BAMBOO,
                            PORKCHOP, PORKCHOP, PORKCHOP,
                            PORKCHOP, PORKCHOP, PORKCHOP),
                    16, 4, 0.1f),

            trade(EMERALD, 5,
                    recipe(RecipeItem.POT, FoodBiteRegistry.getItem(FoodBiteRegistry.STARGAZY_PIE),
                            COD, COD, COD, COD, COD,
                            PUMPKIN_PIE),
                    16, 4, 0.1f),

            trade(EMERALD, 5,
                    recipe(RecipeItem.POT, FoodBiteRegistry.getItem(FoodBiteRegistry.NETHER_STYLE_SASHIMI),
                            CRIMSON_FUNGUS, CRIMSON_FUNGUS,
                            WARPED_FUNGUS, WARPED_FUNGUS,
                            TROPICAL_FISH, TROPICAL_FISH,
                            TROPICAL_FISH, TROPICAL_FISH),
                    16, 4, 0.1f),

            trade(EMERALD, 5,
                    recipe(RecipeItem.POT, FoodBiteRegistry.getItem(FoodBiteRegistry.SLIME_BALL_MEAL),
                            SLIME_BALL, SLIME_BALL, SLIME_BALL, SLIME_BALL),
                    16, 4, 0.1f),

            trade(EMERALD, 5,
                    recipe(RecipeItem.POT, FoodBiteRegistry.getItem(FoodBiteRegistry.SPICY_CHICKEN),
                            RED_CHILI.get(), RED_CHILI.get(), RED_CHILI.get(),
                            RED_CHILI.get(), RED_CHILI.get(),
                            CHICKEN, CHICKEN, CHICKEN, CHICKEN),
                    16, 4, 0.1f)
        );
    }

    // 大师交易（等级5）
    private static VillagerTrade masterTrade(BootstrapContext<VillagerTrade> context) {
        var enchantments = context.lookup(Registries.ENCHANTMENT).getOrThrow(EnchantmentTags.ON_TRADED_EQUIPMENT);
        // 附魔等级同时计入交易价格。
        var enchant = new EnchantWithLevelsFunction.Builder(ContextIntProviders.between(5, 19))
                .withOptions(enchantments)
                .includeAdditionalCostComponent();
        return VillagerTrade.builder(new TradeCost(EMERALD, 8), new ItemStackTemplate(DIAMOND_KITCHEN_KNIFE),
                3, 30, 0.2F).addModifier(enchant).build();
    }

    // 普通物品交易
    private static VillagerTrade trade(ItemLike inputItem, int inputCount, ItemLike outputItem, int outputCount,
                                       int maxUses, int villagerXp, float priceMultiplier) {
        return VillagerTrade.builder(new TradeCost(inputItem, inputCount), new ItemStackTemplate(outputItem.asItem(), outputCount),
                maxUses, villagerXp, priceMultiplier).build();
    }

    // 注册表收集先于默认组件绑定，不能在这里创建 ItemStack。
    private static RecipeItem.RecipeRecord recipe(Identifier type, ItemLike output, ItemLike... input) {
        var ingredients = Arrays.stream(input).map(item -> Optional.of(new ItemStackTemplate(item.asItem()))).toList();
        return new RecipeItem.RecipeRecord(ingredients, new ItemStackTemplate(output.asItem()), type, false);
    }

    // 带有指定合成菜谱的交易
    private static VillagerTrade trade(ItemLike inputItem, int inputCount, RecipeItem.RecipeRecord record,
                                       int maxUses, int villagerXp, float priceMultiplier) {
        var components = DataComponentPatch.builder().set(ModDataComponents.RECIPE_RECORD.get(), record).build();
        return VillagerTrade.builder(new TradeCost(inputItem, inputCount), new ItemStackTemplate(RECIPE_ITEM, components),
                maxUses, villagerXp, priceMultiplier).build();
    }
}
