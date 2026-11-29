package com.github.ysbbbbbb.kaleidoscopecookery.event;

import com.github.ysbbbbbb.kaleidoscopecookery.KaleidoscopeCookery;
import com.github.ysbbbbbb.kaleidoscopecookery.api.event.RecipeItemEvent;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems;
import com.github.ysbbbbbb.kaleidoscopecookery.item.FruitBasketItem;
import com.github.ysbbbbbb.kaleidoscopecookery.item.TransmutationLunchBagItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

@EventBusSubscriber(modid = KaleidoscopeCookery.MOD_ID)
public class SpecialRecipeItemEvent {
    @SubscribeEvent
    public static void onCheckItemEvent(RecipeItemEvent.CheckItem event) {
        ItemStack stack = event.getStack();

        // 果篮和饭袋，懒得写 cap 了
        if (stack.is(ModItems.FRUIT_BASKET.get())) {
            ItemStackHandler items = FruitBasketItem.getItems(stack);
            addItems(event, items);
            FruitBasketItem.saveItems(stack, items);
            return;
        }
        if (stack.is(ModItems.TRANSMUTATION_LUNCH_BAG.get())) {
            ItemStackHandler items = TransmutationLunchBagItem.getItems(stack);
            addItems(event, items);
            TransmutationLunchBagItem.setItems(stack, items);
            return;
        }

        // 最后检查 cap
        if (stack.isEmpty()) {
            return;
        }
        ResourceHandler<ItemResource> handler = ItemAccess.forStack(stack).getCapability(Capabilities.Item.ITEM);
        if (handler != null) {
            for (int i = 0; i < handler.size(); i++) {
                ItemResource resource = handler.getResource(i);
                if (!resource.isEmpty()) {
                    event.addItem(resource.getItem(), handler.getAmountAsInt(i));
                }
            }
        }
    }

    @SubscribeEvent
    public static void onDeductItemEvent(RecipeItemEvent.DeductItem event) {
        ItemStack stack = event.getStack();

        // 果篮和饭袋，懒得写 cap 了
        if (stack.is(ModItems.FRUIT_BASKET.get())) {
            ItemStackHandler items = FruitBasketItem.getItems(stack);
            deductItems(event, items);
            FruitBasketItem.saveItems(stack, items);
            return;
        }
        if (stack.is(ModItems.TRANSMUTATION_LUNCH_BAG.get())) {
            ItemStackHandler items = TransmutationLunchBagItem.getItems(stack);
            deductItems(event, items);
            TransmutationLunchBagItem.setItems(stack, items);
            return;
        }

        // 最后检查 cap
        if (stack.isEmpty() || event.getNeedCount() <= 0) {
            return;
        }
        ItemAccess access = event.getItemAccess();
        if (access == null) {
            access = ItemAccess.forStack(stack);
        } else {
            // 从真实槽位逐个扣料，避免叠放的容器把所需数量向下取整。
            access = access.oneByOne();
        }
        ResourceHandler<ItemResource> handler = access.getCapability(Capabilities.Item.ITEM);
        if (handler != null) {
            deductItems(event, handler);
        }
    }

    private static void addItems(RecipeItemEvent.CheckItem event, IItemHandler items) {
        for (int i = 0; i < items.getSlots(); i++) {
            ItemStack slotStack = items.getStackInSlot(i);
            if (!slotStack.isEmpty()) {
                event.addItem(slotStack.getItem(), slotStack.getCount());
            }
        }
    }

    private static void deductItems(RecipeItemEvent.DeductItem event, IItemHandler items) {
        Item needItem = event.getNeedItem();
        for (int i = 0; i < items.getSlots(); i++) {
            int needCount = event.getNeedCount();
            if (needCount <= 0) {
                return;
            }
            ItemStack slotStack = items.getStackInSlot(i);
            if (slotStack.is(needItem)) {
                ItemStack extractItem = items.extractItem(i, needCount, false);
                event.deduct(extractItem.getCount());
            }
        }
    }

    private static void deductItems(RecipeItemEvent.DeductItem event, ResourceHandler<ItemResource> items) {
        Item needItem = event.getNeedItem();
        int needCount = event.getNeedCount();
        int remaining = needCount;
        try (Transaction transaction = Transaction.openRoot()) {
            int index = 0;
            while (index < items.size() && remaining > 0) {
                ItemResource resource = items.getResource(index);
                if (!resource.isEmpty() && resource.is(needItem)) {
                    int available = items.getAmountAsInt(index);
                    int extracted = items.extract(index, resource, remaining, transaction);
                    remaining -= extracted;
                    // 收纳袋取空一个条目时，下一项可能移到同一位置。
                    if (extracted > 0 && extracted == available) {
                        continue;
                    }
                }
                index++;
            }
            transaction.commit();
        }
        event.deduct(needCount - remaining);
    }
}
