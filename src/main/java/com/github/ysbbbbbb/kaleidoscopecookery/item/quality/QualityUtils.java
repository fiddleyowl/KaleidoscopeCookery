package com.github.ysbbbbbb.kaleidoscopecookery.item.quality;

import com.github.ysbbbbbb.kaleidoscopecookery.init.ModDataComponents;
import com.github.ysbbbbbb.kaleidoscopecookery.item.BowlFoodBlockItem;
import com.github.ysbbbbbb.kaleidoscopecookery.item.FoodWithEffectsItem;
import com.google.common.collect.Lists;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.ConsumeEffect;

import java.util.List;

public final class QualityUtils {
    public static void setQuality(ItemStack food, Quality quality) {
        food.set(ModDataComponents.QUALITY, quality);
        if (food.getItem() instanceof FoodWithEffectsItem || food.getItem() instanceof BowlFoodBlockItem) {
            var defaults = food.getItem().components();
            FoodProperties rawFood = defaults.get(DataComponents.FOOD);
            if (rawFood != null) {
                food.set(DataComponents.FOOD, modifyFoodProperties(rawFood, quality));
            }
            Consumable rawConsumable = defaults.get(DataComponents.CONSUMABLE);
            if (rawConsumable != null) {
                food.set(DataComponents.CONSUMABLE, modifyConsumable(rawConsumable, quality));
            }
        }
    }

    public static Quality getQuality(ItemStack food) {
        if (food.has(ModDataComponents.QUALITY)) {
            return food.get(ModDataComponents.QUALITY);
        }
        return Quality.STANDARD;
    }

    public static boolean hasQuality(ItemStack food) {
        return food.has(ModDataComponents.QUALITY);
    }

    public static List<MobEffectInstance> modifyEffects(List<MobEffectInstance> effectInstances, Quality quality) {
        List<MobEffectInstance> list = Lists.newArrayList();
        for (MobEffectInstance instance : effectInstances) {
            int duration = (int) Math.round(quality.getRatio() * instance.getDuration());
            if (duration > 0) {
                list.add(new MobEffectInstance(instance.getEffect(), duration, instance.getAmplifier()));
            }
        }
        return list;
    }

    private static Consumable modifyConsumable(Consumable consumable, Quality quality) {
        List<ConsumeEffect> effects = Lists.newArrayList();
        for (ConsumeEffect effect : consumable.onConsumeEffects()) {
            if (effect instanceof ApplyStatusEffectsConsumeEffect statusEffect) {
                if (statusEffect.probability() >= 1F) {
                    List<MobEffectInstance> modified = modifyEffects(statusEffect.effects(), quality);
                    if (!modified.isEmpty()) {
                        effects.add(new ApplyStatusEffectsConsumeEffect(modified, statusEffect.probability()));
                    }
                }
            } else {
                effects.add(effect);
            }
        }
        return new Consumable(consumable.consumeSeconds(), consumable.animation(), consumable.sound(),
                consumable.hasConsumeParticles(), effects);
    }

    public static FoodProperties modifyFoodProperties(FoodProperties raw, Quality quality) {
        double ratio = quality.getRatio();
        return new FoodProperties((int) Math.round(ratio * raw.nutrition()),
                (float) ratio * raw.saturation(), raw.canAlwaysEat());
    }
}
