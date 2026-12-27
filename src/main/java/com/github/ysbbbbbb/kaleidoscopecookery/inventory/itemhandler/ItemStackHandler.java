package com.github.ysbbbbbb.kaleidoscopecookery.inventory.itemhandler;

import net.minecraft.core.NonNullList;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

/** 为厨具和随身容器保留原来的槽位操作及 Size/Items 存档格式。 */
public class ItemStackHandler extends ItemStacksResourceHandler {
    public ItemStackHandler(int size) {
        super(size);
    }

    public ItemStackHandler(NonNullList<ItemStack> stacks) {
        super(stacks);
    }

    public int getSlots() {
        return size();
    }

    public ItemStack getStackInSlot(int slot) {
        return stacks.get(slot);
    }

    public void setStackInSlot(int slot, ItemStack stack) {
        ItemStack previous = stacks.set(slot, stack);
        onContentsChanged(slot, previous);
    }

    public int getSlotLimit(int slot) {
        return Item.ABSOLUTE_MAX_STACK_SIZE;
    }

    protected int getStackLimit(int slot, ItemStack stack) {
        return Math.min(getSlotLimit(slot), stack.getMaxStackSize());
    }

    @Override
    protected int getCapacity(int slot, ItemResource resource) {
        return resource.isEmpty() ? getSlotLimit(slot) : getStackLimit(slot, resource.toStack());
    }

    public boolean isItemValid(int slot, ItemStack stack) {
        return true;
    }

    @Override
    public boolean isValid(int slot, ItemResource resource) {
        return isItemValid(slot, resource.toStack());
    }

    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        try (Transaction tx = Transaction.openRoot()) {
            int inserted = insert(slot, ItemResource.of(stack), stack.getCount(), tx);
            if (!simulate) {
                tx.commit();
            }
            return stack.copyWithCount(stack.getCount() - inserted);
        }
    }

    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        ItemStack stack = getStackInSlot(slot);
        if (stack.isEmpty() || amount <= 0) {
            return ItemStack.EMPTY;
        }
        try (Transaction tx = Transaction.openRoot()) {
            int extracted = extract(slot, ItemResource.of(stack), Math.min(amount, stack.getMaxStackSize()), tx);
            if (!simulate) {
                tx.commit();
            }
            return stack.copyWithCount(extracted);
        }
    }

    @Override
    protected void onContentsChanged(int slot, ItemStack previous) {
        onContentsChanged(slot);
    }

    protected void onContentsChanged(int slot) {
    }

    @Override
    public void serialize(ValueOutput output) {
        output.putInt("Size", size());
        ContainerHelper.saveAllItems(output, stacks);
    }

    @Override
    public void deserialize(ValueInput input) {
        stacks.clear();
        ContainerHelper.loadAllItems(input, stacks);
    }
}
