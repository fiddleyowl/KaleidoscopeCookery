package com.github.ysbbbbbb.kaleidoscopecookery.block.dispenser;

import com.github.ysbbbbbb.kaleidoscopecookery.api.recipe.soupbase.ISoupBase;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.soupbase.SoupBaseManager;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems;
import com.google.common.collect.Sets;
import net.minecraft.core.dispenser.DropItemDispenseBehavior;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Set;

public final class StockpotDispenseBehavior {
    /**
     * 容器取出
     */
    private static final Item[] CARRIERS = new Item[]{
            Items.BOWL,
            Items.FLOWER_POT
    };
    /**
     * 五种糖葫芦取出
     */
    private static final Item[] SKEWERS = new Item[]{
            ModItems.GLOW_BERRY_SKEWER.get(),
            ModItems.SWEET_BERRY_SKEWER.get(),
            ModItems.CHORUS_FRUIT_SKEWER.get(),
            ModItems.APPLE_SKEWER.get(),
            ModItems.CATERPILLAR_SKEWER.get()
    };

    public static void register() {
        // 所有已注册汤底的物品
        Set<Item> registeredSoupItems = Sets.newHashSet();
        for (ISoupBase soupBase : SoupBaseManager.getAllSoupBases().values()) {
            ItemStack displayStack = soupBase.getDisplayStack();
            if (displayStack.isEmpty()) {
                continue;
            }
            Item item = displayStack.getItem();
            if (registeredSoupItems.add(item)) {
                CookeryDispenseBehavior.registerBehavior(item, new SoupBaseBehavior());
            }
        }

        // 碗、花盆等容器取出
        for (Item carrier : CARRIERS) {
            CookeryDispenseBehavior.registerBehavior(carrier, new TakeoutBehavior());
        }

        // 锅盖盖上
        Item stockpotLid = ModItems.STOCKPOT_LID.get();
        CookeryDispenseBehavior.registerBehavior(stockpotLid, new StockpotLidBehavior());

        // 糖葫芦果串
        TakeoutBehavior skewerBehavior = new TakeoutBehavior();
        for (Item skewer : SKEWERS) {
            // 果串取餐失败时直接弹出，不再尝试其它行为。
            CookeryDispenseBehavior.registerBehavior(skewer, DropItemDispenseBehavior.INSTANCE);
            CookeryDispenseBehavior.registerBehavior(skewer, skewerBehavior);
        }
    }
}
