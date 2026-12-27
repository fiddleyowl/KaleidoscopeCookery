package com.github.ysbbbbbb.kaleidoscopecookery.block.dispenser;

import com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems;
import net.minecraft.world.item.Item;

public final class PotDispenseBehavior {
    public static void register() {
        Item kitchenShovel = ModItems.KITCHEN_SHOVEL.get();
        CookeryDispenseBehavior.registerBehavior(kitchenShovel, new TakeoutBehavior());
    }
}
