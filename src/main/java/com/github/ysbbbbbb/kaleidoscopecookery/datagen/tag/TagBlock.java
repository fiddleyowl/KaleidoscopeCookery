package com.github.ysbbbbbb.kaleidoscopecookery.datagen.tag;

import com.github.ysbbbbbb.kaleidoscopecookery.KaleidoscopeCookery;
import com.github.ysbbbbbb.kaleidoscopecookery.compat.everycomp.KaleidoscopeCookeryModule;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModBlocks;
import com.github.ysbbbbbb.kaleidoscopecookery.init.tag.TagCommon;
import com.github.ysbbbbbb.kaleidoscopecookery.init.tag.TagMod;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagAppender;
import net.minecraft.references.BlockIds;
import net.minecraft.references.BlockItemIds;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagEntry;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.BlockTagsProvider;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import static com.github.ysbbbbbb.kaleidoscopecookery.init.tag.TagCommon.FD_HEAT_SOURCES;

public class TagBlock extends BlockTagsProvider {
    public TagBlock(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(ModBlocks.STOVE.key(), ModBlocks.POT.key(), ModBlocks.MILLSTONE.key());
        this.tag(BlockTags.MINEABLE_WITH_AXE).add(
                ModBlocks.COOK_STOOL_OAK.key(), ModBlocks.COOK_STOOL_SPRUCE.key(),
                ModBlocks.COOK_STOOL_ACACIA.key(), ModBlocks.COOK_STOOL_BAMBOO.key(),
                ModBlocks.COOK_STOOL_BIRCH.key(), ModBlocks.COOK_STOOL_CHERRY.key(),
                ModBlocks.COOK_STOOL_CRIMSON.key(), ModBlocks.COOK_STOOL_DARK_OAK.key(),
                ModBlocks.COOK_STOOL_JUNGLE.key(), ModBlocks.COOK_STOOL_MANGROVE.key(),
                ModBlocks.COOK_STOOL_WARPED.key(),

                ModBlocks.CHAIR_OAK.key(), ModBlocks.CHAIR_SPRUCE.key(),
                ModBlocks.CHAIR_ACACIA.key(), ModBlocks.CHAIR_BAMBOO.key(),
                ModBlocks.CHAIR_BIRCH.key(), ModBlocks.CHAIR_CHERRY.key(),
                ModBlocks.CHAIR_CRIMSON.key(), ModBlocks.CHAIR_DARK_OAK.key(),
                ModBlocks.CHAIR_JUNGLE.key(), ModBlocks.CHAIR_MANGROVE.key(),
                ModBlocks.CHAIR_WARPED.key(),

                ModBlocks.TABLE_OAK.key(), ModBlocks.TABLE_SPRUCE.key(),
                ModBlocks.TABLE_ACACIA.key(), ModBlocks.TABLE_BAMBOO.key(),
                ModBlocks.TABLE_BIRCH.key(), ModBlocks.TABLE_CHERRY.key(),
                ModBlocks.TABLE_CRIMSON.key(), ModBlocks.TABLE_DARK_OAK.key(),
                ModBlocks.TABLE_JUNGLE.key(), ModBlocks.TABLE_MANGROVE.key(),
                ModBlocks.TABLE_WARPED.key(),

                ModBlocks.EIGHT_IMMORTALS_TABLE.key(), ModBlocks.LONG_BENCH.key(),

                ModBlocks.KITCHENWARE_RACKS.key(), ModBlocks.BAMBOO_TRAY.key(),
                ModBlocks.CHOPPING_BOARD.key()
        );
        this.tag(BlockTags.MINEABLE_WITH_HOE).add(ModBlocks.STRAW_BLOCK.key());
        this.tag(TagMod.TUNDRA_STRIDER_SPEED_BLOCKS).add(
                BlockItemIds.SNOW.block(), BlockItemIds.SNOW_BLOCK.block(), BlockItemIds.POWDER_SNOW.block(),
                BlockItemIds.PACKED_ICE.block(), BlockItemIds.ICE.block(), BlockIds.FROSTED_ICE, BlockItemIds.BLUE_ICE.block()
        );
        this.tag(TagMod.WARMTH_HEAT_SOURCE_BLOCKS).add(BlockIds.FIRE, BlockIds.SOUL_FIRE, BlockIds.LAVA, BlockItemIds.MAGMA_BLOCK.block());
        this.tag(TagMod.CAT_LIE_ON_BLOCKS).add(ModBlocks.FRUIT_BASKET.key(),
                ModBlocks.CHAIR_OAK.key(), ModBlocks.CHAIR_SPRUCE.key(),
                ModBlocks.CHAIR_ACACIA.key(), ModBlocks.CHAIR_BAMBOO.key(),
                ModBlocks.CHAIR_BIRCH.key(), ModBlocks.CHAIR_CHERRY.key(),
                ModBlocks.CHAIR_CRIMSON.key(), ModBlocks.CHAIR_DARK_OAK.key(),
                ModBlocks.CHAIR_JUNGLE.key(), ModBlocks.CHAIR_MANGROVE.key(),
                ModBlocks.CHAIR_WARPED.key());
        this.tag(FD_HEAT_SOURCES).add(ModBlocks.STOVE.key());
        this.tag(TagMod.HEAT_SOURCE_BLOCKS_WITHOUT_LIT)
                .add(BlockIds.FIRE, BlockIds.SOUL_FIRE, BlockIds.LAVA, BlockItemIds.MAGMA_BLOCK.block())
                .addTag(FD_HEAT_SOURCES);
        this.tag(BlockTags.CROPS).add(ModBlocks.TOMATO_CROP.key(),
                ModBlocks.RICE_CROP.key(), ModBlocks.CHILI_CROP.key(),
                ModBlocks.LETTUCE_CROP.key(), ModBlocks.TEA_TREE.key());

        this.tag(TagMod.COOK_STOOL).add(
                ModBlocks.COOK_STOOL_OAK.key(), ModBlocks.COOK_STOOL_SPRUCE.key(),
                ModBlocks.COOK_STOOL_ACACIA.key(), ModBlocks.COOK_STOOL_BAMBOO.key(),
                ModBlocks.COOK_STOOL_BIRCH.key(), ModBlocks.COOK_STOOL_CHERRY.key(),
                ModBlocks.COOK_STOOL_CRIMSON.key(), ModBlocks.COOK_STOOL_DARK_OAK.key(),
                ModBlocks.COOK_STOOL_JUNGLE.key(), ModBlocks.COOK_STOOL_MANGROVE.key(),
                ModBlocks.COOK_STOOL_WARPED.key()
        );

        this.tag(TagMod.CHAIR).add(
                ModBlocks.CHAIR_OAK.key(), ModBlocks.CHAIR_SPRUCE.key(),
                ModBlocks.CHAIR_ACACIA.key(), ModBlocks.CHAIR_BAMBOO.key(),
                ModBlocks.CHAIR_BIRCH.key(), ModBlocks.CHAIR_CHERRY.key(),
                ModBlocks.CHAIR_CRIMSON.key(), ModBlocks.CHAIR_DARK_OAK.key(),
                ModBlocks.CHAIR_JUNGLE.key(), ModBlocks.CHAIR_MANGROVE.key(),
                ModBlocks.CHAIR_WARPED.key()
        );

        this.tag(TagMod.TABLE).add(
                ModBlocks.TABLE_OAK.key(), ModBlocks.TABLE_SPRUCE.key(),
                ModBlocks.TABLE_ACACIA.key(), ModBlocks.TABLE_BAMBOO.key(),
                ModBlocks.TABLE_BIRCH.key(), ModBlocks.TABLE_CHERRY.key(),
                ModBlocks.TABLE_CRIMSON.key(), ModBlocks.TABLE_DARK_OAK.key(),
                ModBlocks.TABLE_JUNGLE.key(), ModBlocks.TABLE_MANGROVE.key(),
                ModBlocks.TABLE_WARPED.key(), ModBlocks.EIGHT_IMMORTALS_TABLE.key()
        );

        this.tag(TagMod.SITTABLE).addTag(TagMod.COOK_STOOL).addTag(TagMod.CHAIR)
                .add(ModBlocks.LONG_BENCH.key(), ModBlocks.TRASH_CAN.key());

        this.tag(TagMod.RICE_PLANTABLE).add(TagEntry.optionalElement(Identifier.parse("farmersdelight:rich_soil_farmland")));

        this.tag(TagMod.SICKLE_HARVEST_BLACKLIST)
                .add(BlockItemIds.MELON_CROP.block(), BlockItemIds.PUMPKIN_CROP.block())
                .add(BlockIds.ATTACHED_MELON_STEM, BlockIds.ATTACHED_PUMPKIN_STEM);

        // 兼容静谧四季模组
        this.tag(TagCommon.SPRING_CROPS_BLOCK).add(
                ModBlocks.LETTUCE_CROP.key(), ModBlocks.TEA_TREE.key()
        );
        this.tag(TagCommon.SUMMER_CROPS_BLOCK).add(
                ModBlocks.TOMATO_CROP.key(), ModBlocks.RICE_CROP.key(),
                ModBlocks.CHILI_CROP.key(), ModBlocks.TEA_TREE.key()
        );
        this.tag(TagCommon.AUTUMN_CROPS_BLOCK).add(
                ModBlocks.TOMATO_CROP.key(), ModBlocks.RICE_CROP.key(),
                ModBlocks.LETTUCE_CROP.key(), ModBlocks.CHILI_CROP.key(),
                ModBlocks.TEA_TREE.key()
        );

        // 节气模组：湿度
        this.tag(TagCommon.DRY_AVERAGE).add(
                ModBlocks.TOMATO_CROP.key(),
                ModBlocks.CHILI_CROP.key()
        );
        this.tag(TagCommon.AVERAGE_MOIST).add(
                ModBlocks.TOMATO_CROP.key(),
                ModBlocks.LETTUCE_CROP.key(),
                ModBlocks.TEA_TREE.key(),
                ModBlocks.CHILI_CROP.key()
        );
        this.tag(TagCommon.MOIST_HUMID).add(
                ModBlocks.LETTUCE_CROP.key(),
                ModBlocks.RICE_CROP.key()
        );
        this.tag(TagCommon.HUMID_HUMID).add(
                ModBlocks.RICE_CROP.key()
        );

        // carry on 模组黑名单
        TagAppender<Block> carryOn = this.tag(TagCommon.CARRYON_BLOCK_BLACKLIST);
        BuiltInRegistries.BLOCK.keySet().stream()
                .filter(id -> id.getNamespace().equals(KaleidoscopeCookery.MOD_ID))
                .filter(id -> !id.getPath().startsWith(KaleidoscopeCookeryModule.SHORT_ID + "/"))
                .forEach(id -> carryOn.add(ResourceKey.create(BuiltInRegistries.BLOCK.key(), id)));
        // 保留旧版夸克联动家具的搬运限制，未注册时跳过。
        String quarkFurniturePath = KaleidoscopeCookeryModule.SHORT_ID + "/quark/";
        for (String wood : List.of("azalea", "ancient", "blossom")) {
            for (String furniture : List.of("cook_stool", "chair", "table")) {
                carryOn.add(TagEntry.optionalElement(Identifier.fromNamespaceAndPath(
                        KaleidoscopeCookery.MOD_ID, quarkFurniturePath + furniture + "_" + wood)));
            }
        }

        // FTB 连锁模组黑名单
        this.tag(TagCommon.FTB_SINGLE_CROP_HARVESTING_BLACKLIST).add(ModBlocks.RICE_CROP.key());
        this.tag(TagCommon.FTB_EXCLUDED_BLOCKS).add(ModBlocks.RICE_CROP.key());

        // 排除蜜蜂催熟水稻
        tag(BlockTags.BEE_GROWABLES).remove(ModBlocks.RICE_CROP.key());
    }
}
