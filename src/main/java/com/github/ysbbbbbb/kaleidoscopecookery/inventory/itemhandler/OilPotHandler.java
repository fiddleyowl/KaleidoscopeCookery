package com.github.ysbbbbbb.kaleidoscopecookery.inventory.itemhandler;

import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.decoration.OilPotBlockEntity;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStackResourceHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.NotNull;

public class OilPotHandler extends ItemStackHandler {
    private final OilPotBlockEntity oilPot;
    private final ItemStackResourceHandler resourceHandler = new ItemStackResourceHandler() {
        @Override
        protected ItemStack getStack() {
            return stacks.getFirst();
        }

        @Override
        protected void setStack(ItemStack stack) {
            stacks.set(0, stack);
        }

        @Override
        protected boolean isValid(ItemResource resource) {
            return resource.is(ModItems.OIL.get());
        }

        @Override
        protected int getCapacity(ItemResource resource) {
            return OilPotBlockEntity.MAX_OIL_COUNT;
        }

        @Override
        public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
            return super.extract(index, resource, Math.min(amount, resource.getMaxStackSize()), transaction);
        }

        @Override
        protected void onRootCommit(ItemStack original) {
            onContentsChanged(0);
        }
    };

    public OilPotHandler(OilPotBlockEntity oilPot) {
        super(1);
        this.oilPot = oilPot;
        int count = oilPot.getOilCount();
        if (count > 0) {
            this.setStackInSlot(0, new ItemStack(ModItems.OIL.get(), count));
        }
    }

    public ResourceHandler<ItemResource> getResourceHandler() {
        return resourceHandler;
    }

    public void setOilCount(int count) {
        setStackInSlot(0, new ItemStack(ModItems.OIL.get(), count));
    }

    @Override
    public boolean isItemValid(int slot, @NotNull ItemStack stack) {
        return stack.is(ModItems.OIL.get());
    }

    @Override
    public int getSlotLimit(int slot) {
        return OilPotBlockEntity.MAX_OIL_COUNT;
    }

    @Override
    protected int getStackLimit(int slot, @NotNull ItemStack stack) {
        return OilPotBlockEntity.MAX_OIL_COUNT;
    }

    @Override
    protected void onContentsChanged(int slot) {
        ItemStack stackInSlot = getStackInSlot(slot);
        oilPot.setOilCountWithoutCapUpdate(stackInSlot.getCount());
    }
}
