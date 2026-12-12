package com.github.ysbbbbbb.kaleidoscopecookery.crafting.serializer;

import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.ShapelessRemainderRecipe;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.ShapelessRecipe;

public class ShapelessRemainderRecipeSerializer {
    public static final MapCodec<ShapelessRemainderRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ShapelessRecipe.MAP_CODEC.forGetter(ShapelessRemainderRecipe::getRecipe),
            ItemStackTemplate.CODEC.fieldOf("remainder").forGetter(ShapelessRemainderRecipe::getRemainder),
            Codec.INT.optionalFieldOf("remainder_count", 1).forGetter(ShapelessRemainderRecipe::getRemainderCount)
    ).apply(instance, ShapelessRemainderRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ShapelessRemainderRecipe> STREAM_CODEC = StreamCodec.composite(
            ShapelessRecipe.STREAM_CODEC, ShapelessRemainderRecipe::getRecipe,
            ItemStackTemplate.STREAM_CODEC, ShapelessRemainderRecipe::getRemainder,
            ByteBufCodecs.VAR_INT, ShapelessRemainderRecipe::getRemainderCount,
            ShapelessRemainderRecipe::new
    );
}
