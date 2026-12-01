package com.github.ysbbbbbb.kaleidoscopecookery.crafting.output;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;

import java.util.Optional;

// 读取配方时物品的默认组件尚未绑定，产物使用模板保存。
public record RandomOutput(Optional<ItemStackTemplate> resultTemplate, float chance) {
    public static final RandomOutput EMPTY = new RandomOutput(ItemStack.EMPTY, 1.0F);

    public static final Codec<RandomOutput> CODEC = Codec.lazyInitialized(
            () -> RecordCodecBuilder.create(instance -> instance.group(
                    Item.CODEC
                            .fieldOf("id")
                            .forGetter(r -> r.resultTemplate.orElseThrow().item()),

                    ExtraCodecs.intRange(1, 99)
                            .optionalFieldOf("count", 1)
                            .forGetter(r -> r.resultTemplate.orElseThrow().count()),

                    DataComponentPatch.CODEC
                            .optionalFieldOf("components", DataComponentPatch.EMPTY)
                            .forGetter(r -> r.resultTemplate.orElseThrow().components()),

                    Codec.FLOAT
                            .optionalFieldOf("chance", 1.0F)
                            .forGetter(RandomOutput::chance)
            ).apply(instance, RandomOutput::new))
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, RandomOutput> STREAM_CODEC = StreamCodec.composite(
            ItemStack.STREAM_CODEC, RandomOutput::stack,
            ByteBufCodecs.FLOAT, RandomOutput::chance,
            RandomOutput::new
    );

    public RandomOutput(ItemStack stack, float chance) {
        this(stack.isEmpty() ? Optional.empty() : Optional.of(ItemStackTemplate.fromNonEmptyStack(stack)), chance);
    }

    public RandomOutput(Holder<Item> tag, int count, DataComponentPatch components, float chance) {
        this(toTemplate(tag, count, components), Mth.clamp(chance, 0.0F, 1.0F));
    }

    private static Optional<ItemStackTemplate> toTemplate(Holder<Item> item, int count, DataComponentPatch components) {
        if (count <= 0 || item.value() == Items.AIR) {
            return Optional.empty();
        }
        return Optional.of(new ItemStackTemplate(item, count, components));
    }

    public ItemStack stack() {
        if (this.resultTemplate.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStackTemplate template = this.resultTemplate.get();
        return new ItemStack(template.item(), template.count(), template.components());
    }

    public boolean isEmpty() {
        return this.resultTemplate.isEmpty();
    }
}
