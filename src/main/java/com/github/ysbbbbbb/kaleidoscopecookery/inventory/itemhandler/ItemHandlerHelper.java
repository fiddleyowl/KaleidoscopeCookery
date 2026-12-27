package com.github.ysbbbbbb.kaleidoscopecookery.inventory.itemhandler;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.PlayerInventoryWrapper;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public final class ItemHandlerHelper {
    // 26.4 的 ResourceHandlerUtil 只对非空槽取平均，旧果篮需要按全部槽位计算。
    public static int calcRedstoneFromInventory(ItemStackHandler inventory) {
        float fullness = 0;
        for (int slot = 0; slot < inventory.getSlots(); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (!stack.isEmpty()) {
                fullness += (float) stack.getCount() / Math.min(inventory.getSlotLimit(slot), stack.getMaxStackSize());
            }
        }
        return fullness == 0 ? 0 : 1 + (int) (fullness / inventory.getSlots() * 14);
    }

    public static ItemStack insertItemStacked(ItemStackHandler inventory, ItemStack stack, boolean simulate) {
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        try (Transaction tx = Transaction.openRoot()) {
            int inserted = ResourceHandlerUtil.insertStacking(inventory, ItemResource.of(stack), stack.getCount(), tx);
            if (!simulate) {
                tx.commit();
            }
            return stack.copyWithCount(stack.getCount() - inserted);
        }
    }

    public static void giveItemToPlayer(Player player, ItemStack stack) {
        giveItemToPlayer(player, stack, -1);
    }

    public static void giveItemToPlayer(Player player, ItemStack stack, int preferredSlot) {
        if (stack.isEmpty()) {
            return;
        }
        var inventory = PlayerInventoryWrapper.of(player).getMainSlots();
        var resource = ItemResource.of(stack);
        int remaining = stack.getCount();
        try (Transaction tx = Transaction.openRoot()) {
            if (preferredSlot >= 0 && preferredSlot < inventory.size()) {
                remaining -= inventory.insert(preferredSlot, resource, remaining, tx);
            }
            remaining -= ResourceHandlerUtil.insertStacking(inventory, resource, remaining, tx);
            tx.commit();
        }

        var level = player.level();
        if (remaining < stack.getCount()) {
            level.playSound(null, player.getX(), player.getY() + 0.5, player.getZ(), SoundEvents.ITEM_PICKUP,
                    SoundSource.PLAYERS, 0.2F, level.getRandom().triangle(2.0F, 0.8F));
        }
        if (remaining > 0 && !level.isClientSide()) {
            var drop = new ItemEntity(level, player.getX(), player.getY() + 0.5, player.getZ(), stack.copyWithCount(remaining));
            drop.setPickUpDelay(40);
            drop.setDeltaMovement(drop.getDeltaMovement().multiply(0, 1, 0));
            level.addFreshEntity(drop);
        }
    }
}
