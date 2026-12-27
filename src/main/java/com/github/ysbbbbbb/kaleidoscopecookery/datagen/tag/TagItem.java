package com.github.ysbbbbbb.kaleidoscopecookery.datagen.tag;

import com.github.ysbbbbbb.kaleidoscopecookery.KaleidoscopeCookery;
import com.github.ysbbbbbb.kaleidoscopecookery.compat.everycomp.KaleidoscopeCookeryModule;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems;
import com.github.ysbbbbbb.kaleidoscopecookery.init.tag.TagCommon;
import com.github.ysbbbbbb.kaleidoscopecookery.init.tag.TagMod;
import com.github.ysbbbbbb.kaleidoscopecookery.item.BowlFoodBlockItem;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagAppender;
import net.minecraft.references.BlockItemId;
import net.minecraft.references.BlockItemIds;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagEntry;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ItemTagsProvider;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

import static com.github.ysbbbbbb.kaleidoscopecookery.init.tag.TagCommon.FD_KNIVES;
import static com.github.ysbbbbbb.kaleidoscopecookery.init.tag.TagCommon.KNIVES;
import static com.github.ysbbbbbb.kaleidoscopecookery.init.tag.TagMod.*;
import static net.minecraft.references.ItemIds.*;
import static net.minecraft.tags.ItemTags.VILLAGER_PLANTABLE_SEEDS;

public class TagItem extends ItemTagsProvider {
    public TagItem(PackOutput pOutput, CompletableFuture<HolderLookup.Provider> pLookupProvider, ResourceManager resources) {
        super(pOutput, pLookupProvider.thenCompose(provider -> {
            // 旗帜图案组件直接引用标签，数据生成的占位标签不能作为组件值。
            var lookups = provider.listRegistries().filter(registry -> !registry.key().equals(Registries.BANNER_PATTERN)).toList();
            var patterns = RegistryDataLoader.WORLD_REGISTRIES.stream().filter(registry -> registry.key().equals(Registries.BANNER_PATTERN)).toList();
            return RegistryDataLoader.load(resources, lookups, patterns, Runnable::run)
                    .thenApply(loaded -> HolderLookup.Provider.create(Stream.concat(lookups.stream(), loaded.listRegistries())));
        }));
    }

    @Override
    @SuppressWarnings("all")
    protected void addTags(HolderLookup.Provider provider) {
        // 模组 tag
        tag(OIL).add(ModItems.OIL.key());
        tag(LIT_STOVE).add(FLINT_AND_STEEL, FIRE_CHARGE);
        tag(STRAW_HAT).add(ModItems.STRAW_HAT.key(),
                ModItems.STRAW_HAT_FLOWER.key());

        tag(KITCHEN_SHOVELS).add(ModItems.KITCHEN_SHOVEL.key());

        tag(KITCHEN_KNIFE).add(ModItems.IRON_KITCHEN_KNIFE.key(),
                        ModItems.GOLD_KITCHEN_KNIFE.key(),
                        ModItems.DIAMOND_KITCHEN_KNIFE.key(),
                        ModItems.NETHERITE_KITCHEN_KNIFE.key())
                .add(TagEntry.optionalTag(Identifier.parse("farmersdelight:tools/knives")));

        tag(KITCHEN_SHOVEL).add(ModItems.KITCHEN_SHOVEL.key());

        tag(CATERPILLARS).add(ModItems.CATERPILLAR.key());
        tag(FLOWER_TEA_INGREDIENTS).add(BlockItemIds.LILAC.item(), BlockItemIds.ROSE_BUSH.item(),
                BlockItemIds.PEONY.item(), BlockItemIds.PITCHER_PLANT.item(), BlockItemIds.SUNFLOWER.item());
        tag(TEA_BAGS).add(
                ModItems.TIEGUANYIN_TEA_BAG.key(),
                ModItems.BILUOCHUN_TEA_BAG.key(),
                ModItems.OOLONG_TEA_BAG.key(),
                ModItems.SAKURA_FUBUKI_TEA_BAG.key(),
                ModItems.BARLEY_TEA_BAG.key(),
                ModItems.BUTTER_TEA_BAG.key()
        );

        tag(KNIVES).add(ModItems.IRON_KITCHEN_KNIFE.key(),
                ModItems.GOLD_KITCHEN_KNIFE.key(),
                ModItems.DIAMOND_KITCHEN_KNIFE.key(),
                ModItems.NETHERITE_KITCHEN_KNIFE.key());

        // 农夫乐事
        tag(FD_KNIVES).add(ModItems.IRON_KITCHEN_KNIFE.key(),
                ModItems.GOLD_KITCHEN_KNIFE.key(),
                ModItems.DIAMOND_KITCHEN_KNIFE.key(),
                ModItems.NETHERITE_KITCHEN_KNIFE.key());

        tag(FARMER_ARMOR).add(ModItems.FARMER_CHEST_PLATE.key(),
                        ModItems.FARMER_LEGGINGS.key(),
                        ModItems.FARMER_BOOTS.key())
                .addTag(STRAW_HAT);
        this.tag(TagMod.STRAW_BALE).add(BlockItemIds.HAY_BLOCK.item(), ModItems.STRAW_BLOCK.key());

        this.tag(COOKERY_MOD_SEEDS).add(
                ModItems.TOMATO_SEED.key(), ModItems.CHILI_SEED.key(),
                ModItems.WILD_RICE_SEED.key(), ModItems.LETTUCE_SEED.key(),
                ModItems.TEA_SEED.key()
        );

        this.tag(INGREDIENT_CONTAINER).add(BUCKET, BOWL, GLASS_BOTTLE);
        this.tag(GLASS_BOTTLE_CONTAINER).add(HONEY_BOTTLE);
        this.tag(BUCKET_CONTAINER).add(WATER_BUCKET, LAVA_BUCKET, MILK_BUCKET,
                SALMON_BUCKET, COD_BUCKET, TROPICAL_FISH_BUCKET, PUFFERFISH_BUCKET,
                AXOLOTL_BUCKET, TADPOLE_BUCKET, BlockItemIds.POWDER_SNOW.item());

        // 给食物分类，简单分为食物和可放置食物
        TagAppender<Item> meal = this.tag(MEALS);
        TagAppender<Item> feasts = this.tag(FEASTS);
        // 数据生成时默认组件尚未绑定，读取待绑定的组件，仍按物品注册顺序生成标签。
        Set<Item> foods = new HashSet<>();
        for (var pending : BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(provider)) {
            if (pending.key().equals(BuiltInRegistries.ITEM.key())) {
                pending.forEach((holder, components) -> {
                    if (holder.value() instanceof Item item && components.has(DataComponents.FOOD)) {
                        foods.add(item);
                    }
                });
            }
        }
        BuiltInRegistries.ITEM.keySet().stream()
                .filter(id -> id.getNamespace().equals(KaleidoscopeCookery.MOD_ID))
                .forEach(id -> {
                    Item item = BuiltInRegistries.ITEM.getValue(id);
                    if (foods.contains(item)) {
                        meal.add(item.builtInRegistryHolder().key());
                        if (item instanceof BowlFoodBlockItem) {
                            feasts.add(item.builtInRegistryHolder().key());
                        }
                    }
                });

        this.addModItems();

        // 原料黑名单
        tag(INGREDIENT_BLOCKLIST).addTags(
                Tags.Items.TOOLS,
                Tags.Items.ARMORS
        ).add(
                // 可以存储物品的不允许放入
                BlockItemIds.SHULKER_BOX.item()
        ).addAll(BlockItemIds.DYED_SHULKER_BOX.map(BlockItemId::item).asList()).add(
                BUNDLE,
                // 桶类
                BUCKET,
                MILK_BUCKET,
                WATER_BUCKET,
                LAVA_BUCKET,
                BlockItemIds.POWDER_SNOW.item(),
                PUFFERFISH_BUCKET,
                SALMON_BUCKET,
                COD_BUCKET,
                TROPICAL_FISH_BUCKET,
                AXOLOTL_BUCKET,
                TADPOLE_BUCKET,
                // 碗
                BOWL,
                // 玻璃瓶
                GLASS_BOTTLE,
                // 本模组的食谱与菜谱夹
                ModItems.RECIPE_ITEM.key(),
                ModItems.RECIPE_BINDER.key()
        );

        // 原版兼容
        tag(ItemTags.SHOVELS).add(ModItems.KITCHEN_SHOVEL.key());
        tag(ItemTags.SWORDS).addTag(KITCHEN_KNIFE).add(ModItems.SICKLE.key());
        tag(ItemTags.CHICKEN_FOOD).add(
                ModItems.TOMATO_SEED.key(),
                ModItems.CHILI_SEED.key(),
                ModItems.LETTUCE_SEED.key(),
                ModItems.WILD_RICE_SEED.key(),
                ModItems.RICE_SEED.key(),
                ModItems.TEA_SEED.key()
        );
        tag(EXTINGUISH_STOVE).addTag(ItemTags.SHOVELS);
        tag(VILLAGER_PLANTABLE_SEEDS).add(ModItems.TOMATO_SEED.key(),
                ModItems.CHILI_SEED.key(), ModItems.LETTUCE_SEED.key()
        );
        tag(Tags.Items.SEEDS).add(
                ModItems.CHILI_SEED.key(),
                ModItems.TOMATO_SEED.key(),
                ModItems.LETTUCE_SEED.key(),
                ModItems.WILD_RICE_SEED.key(),
                ModItems.RICE_SEED.key(),
                ModItems.TEA_SEED.key()
        );
        tag(Tags.Items.EGGS).add(ModItems.FRIED_EGG.key());

        // 社区兼容
        tag(TagCommon.CROPS_CHILI_PEPPER).add(ModItems.RED_CHILI.key(), ModItems.GREEN_CHILI.key());
        tag(TagCommon.CROPS_TOMATO).add(ModItems.TOMATO.key());
        tag(TagCommon.CROPS_LETTUCE).add(ModItems.LETTUCE.key());
        tag(TagCommon.CROPS_RICE).add(ModItems.RICE_SEED.key());
        tag(TagCommon.CROPS).addTag(TagCommon.CROPS_CHILI_PEPPER)
                .addTag(TagCommon.CROPS_TOMATO)
                .addTag(TagCommon.CROPS_LETTUCE)
                .addTag(TagCommon.CROPS_RICE);

        tag(TagCommon.VEGETABLES_CHILI_PEPPER).add(ModItems.RED_CHILI.key(), ModItems.GREEN_CHILI.key());
        tag(TagCommon.VEGETABLES_TOMATO).add(ModItems.TOMATO.key());
        tag(TagCommon.VEGETABLES_LETTUCE).add(ModItems.LETTUCE.key());
        tag(TagCommon.VEGETABLES).addTag(TagCommon.VEGETABLES_CHILI_PEPPER)
                .addTag(TagCommon.VEGETABLES_TOMATO)
                .addTag(TagCommon.VEGETABLES_LETTUCE)
                .addOptionalTag(TagCommon.CROPS_CABBAGE); // 兼容农夫乐事卷心菜

        tag(TagCommon.SEEDS_CHILI_PEPPER).add(ModItems.CHILI_SEED.key());
        tag(TagCommon.SEEDS_TOMATO).add(ModItems.TOMATO_SEED.key());
        tag(TagCommon.SEEDS_LETTUCE).add(ModItems.LETTUCE_SEED.key());
        tag(TagCommon.SEEDS_RICE).add(ModItems.RICE_SEED.key());

        tag(TagCommon.GRAIN_RICE).add(ModItems.RICE_SEED.key());

        tag(TagCommon.COOKED_BEEF).add(ModItems.COOKED_COW_OFFAL.key(), COOKED_BEEF);
        tag(TagCommon.COOKED_PORK).add(ModItems.COOKED_PORK_BELLY.key(), COOKED_PORKCHOP);
        tag(TagCommon.COOKED_MUTTON).add(ModItems.COOKED_LAMB_CHOPS.key(), COOKED_MUTTON);
        tag(TagCommon.COOKED_EGGS).add(ModItems.FRIED_EGG.key());
        tag(TagCommon.COOKED_RICE).add(ModItems.COOKED_RICE.key())
                // 农夫乐事没加此标签，只能我们来主动修正了……
                .add(TagEntry.optionalElement(Identifier.parse("farmersdelight:cooked_rice")));

        tag(TagCommon.RAW_BEEF).add(ModItems.RAW_COW_OFFAL.key(), BEEF);
        tag(TagCommon.RAW_CHICKEN).add(CHICKEN);
        tag(TagCommon.RAW_PORK).add(ModItems.RAW_PORK_BELLY.key(), PORKCHOP);
        tag(TagCommon.RAW_MUTTON).add(ModItems.RAW_LAMB_CHOPS.key(), MUTTON);
        tag(Tags.Items.EGGS).add(EGG, BlockItemIds.TURTLE_EGG.item());
        tag(TagCommon.RAW_FISHES_TROPICAL).add(ModItems.SASHIMI.key());
        tag(TagCommon.RAW_FISHES_COD).add(COD);
        tag(TagCommon.RAW_FISHES_SALMON).add(SALMON);

        tag(TagCommon.RAW_FISHES).addTag(TagCommon.RAW_FISHES_COD)
                .addTag(TagCommon.RAW_FISHES_SALMON)
                .addTag(TagCommon.RAW_FISHES_TROPICAL);

        tag(TagCommon.RAW_MEATS).addTag(TagCommon.RAW_BEEF)
                .addTag(TagCommon.RAW_CHICKEN)
                .addTag(TagCommon.RAW_PORK)
                .addTag(TagCommon.RAW_MUTTON)
                .addTag(TagCommon.RAW_FISHES_COD)
                .addTag(TagCommon.RAW_FISHES_SALMON)
                .addTag(TagCommon.RAW_FISHES_TROPICAL)
                .add(ModItems.RAW_CUT_SMALL_MEATS.key());

        tag(TagCommon.FLOUR).add(ModItems.FLOUR.key());
        tag(TagCommon.DOUGHS);
        tag(TagCommon.FOODS_DOUGH);
        tag(TagCommon.DOUGH).add(ModItems.RAW_DOUGH.key()).addTags(TagCommon.DOUGHS, TagCommon.FOODS_DOUGH);

        // 均衡饮食兼容
        tag(TagCommon.GRAINS).add(ModItems.RICE_SEED.key(), ModItems.RICE_PANICLE.key());
        tag(TagCommon.PROTEINS).add(ModItems.RAW_CUT_SMALL_MEATS.key())
                .addTag(CATERPILLARS);
        tag(TagCommon.DIET_VEGETABLES).addTag(TagCommon.VEGETABLES);

        // 兼容静谧四季
        tag(TagCommon.SPRING_CROPS).add(ModItems.LETTUCE_SEED.key(), ModItems.TEA_SEED.key());
        tag(TagCommon.SUMMER_CROPS).add(ModItems.TOMATO_SEED.key(), ModItems.CHILI_SEED.key(),
                ModItems.RICE_SEED.key(), ModItems.WILD_RICE_SEED.key(), ModItems.TEA_SEED.key());
        tag(TagCommon.AUTUMN_CROPS).add(ModItems.TOMATO_SEED.key(), ModItems.CHILI_SEED.key(),
                ModItems.LETTUCE_SEED.key(), ModItems.RICE_SEED.key(), ModItems.WILD_RICE_SEED.key(),
                ModItems.TEA_SEED.key());
    }

    private void addModItems() {
        TagAppender<Item> modTags = tag(COOKERY_MOD_ITEMS);
        for (Item item : BuiltInRegistries.ITEM) {
            Identifier itemId = BuiltInRegistries.ITEM.getKey(item);
            // 联动家具由 Every Compat 按已加载的木种添加。
            if (itemId.getNamespace().equals(KaleidoscopeCookery.MOD_ID)
                    && !itemId.getPath().startsWith(KaleidoscopeCookeryModule.SHORT_ID + "/")) {
                modTags.add(item.builtInRegistryHolder().key());
            }
        }
    }
}
