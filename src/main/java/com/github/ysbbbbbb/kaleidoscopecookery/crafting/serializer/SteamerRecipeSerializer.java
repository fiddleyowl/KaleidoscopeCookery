package com.github.ysbbbbbb.kaleidoscopecookery.crafting.serializer;

import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.SteamerRecipe;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;

public class SteamerRecipeSerializer {
    public static final MapCodec<SteamerRecipe> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Ingredient.CODEC.fieldOf("ingredient").forGetter(SteamerRecipe::getIngredient),
                    ItemStackTemplate.CODEC.fieldOf("result").forGetter(SteamerRecipe::resultTemplate),
                    Codec.INT.optionalFieldOf("cook_tick", 60 * 20).forGetter(SteamerRecipe::getCookTick)
            ).apply(instance, SteamerRecipe::new)
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, SteamerRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, SteamerRecipe::getIngredient,
            ItemStack.STREAM_CODEC, SteamerRecipe::getResult,
            ByteBufCodecs.INT, SteamerRecipe::getCookTick,
            SteamerRecipe::new);
}
