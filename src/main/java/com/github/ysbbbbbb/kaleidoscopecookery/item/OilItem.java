package com.github.ysbbbbbb.kaleidoscopecookery.item;

import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

public class OilItem extends WithTooltipsItem {
    public OilItem(Properties properties) {
        // 热值同煤炭
        super(properties.cookingFuel(ContextIntProviders.COOKING_TIME_COAL), "oil");
    }
}
