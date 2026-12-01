package com.github.ysbbbbbb.kaleidoscopecookery.crafting.serializer;

import com.github.ysbbbbbb.kaleidoscopecookery.KaleidoscopeCookery;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.StockpotRecipe;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.StockpotVisuals;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModSoupBases;
import com.google.common.collect.Lists;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.Optional;

import static com.github.ysbbbbbb.kaleidoscopecookery.crafting.serializer.PotRecipeSerializer.CARRIER_CODEC;

public class StockpotRecipeSerializer {
    public static final int DEFAULT_TIME = 300;
    public static final Ingredient DEFAULT_CARRIER = Ingredient.of(Items.BOWL);
    public static final Identifier DEFAULT_SOUP_BASE = ModSoupBases.WATER;
    public static final Identifier EMPTY_ID = Identifier.fromNamespaceAndPath(KaleidoscopeCookery.MOD_ID, "stockpot/empty");

    public static RecipeHolder<StockpotRecipe> getEmptyRecipe() {
        StockpotRecipe stockpotRecipe = new StockpotRecipe(
                Lists.newArrayList(),
                DEFAULT_SOUP_BASE,
                ItemStack.EMPTY,
                DEFAULT_TIME,
                Optional.of(DEFAULT_CARRIER),
                StockpotVisuals.DEFAULT,
                false
        );
        return new RecipeHolder<>(ResourceKey.create(Registries.RECIPE, EMPTY_ID), stockpotRecipe);
    }

    public static final MapCodec<StockpotRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC.listOf().fieldOf("ingredients").forGetter(StockpotRecipe::getIngredients),
            Identifier.CODEC.optionalFieldOf("soup_base", DEFAULT_SOUP_BASE).forGetter(StockpotRecipe::soupBase),
            ItemStackTemplate.CODEC.xmap(Optional::of, Optional::orElseThrow)
                    .fieldOf("result").forGetter(StockpotRecipe::resultTemplate),
            Codec.INT.optionalFieldOf("time", DEFAULT_TIME).forGetter(StockpotRecipe::time),
            CARRIER_CODEC.optionalFieldOf("carrier", Optional.of(DEFAULT_CARRIER)).forGetter(StockpotRecipe::carrier),
            StockpotVisuals.CODEC.forGetter(StockpotRecipe::visuals),
            Codec.BOOL.optionalFieldOf("syrup", false).forGetter(StockpotRecipe::syrup)
    ).apply(instance, StockpotRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, StockpotRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list()), StockpotRecipe::getIngredients,
            Identifier.STREAM_CODEC, StockpotRecipe::soupBase,
            ItemStack.STREAM_CODEC, StockpotRecipe::result,
            ByteBufCodecs.INT, StockpotRecipe::time,
            // 空标签仍表示需要容器，单独同步是否指定了容器。
            Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs::optional), StockpotRecipe::carrier,
            StockpotVisuals.STREAM_CODEC, StockpotRecipe::visuals,
            ByteBufCodecs.BOOL, StockpotRecipe::syrup,
            StockpotRecipe::new
    );
}
