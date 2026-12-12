package com.github.ysbbbbbb.kaleidoscopecookery.inventory.itemhandler;

import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.StockpotBlockEntity;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.StockpotRecipe;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class StockpotInputHandler extends ItemStacksResourceHandler {
    private final StockpotBlockEntity stockpot;

    public StockpotInputHandler(StockpotBlockEntity stockpot) {
        super(StockpotRecipe.RECIPES_SIZE);
        this.stockpot = stockpot;
    }

    // 事务提交前，新增的物品暂存在 stacks 中，避免模拟投料时返还容器。
    private ItemStack getStackInSlot(int slot) {
        ItemStack pending = this.stacks.get(slot);
        return pending.isEmpty() ? this.stockpot.getInputs().get(slot) : pending;
    }

    @Override
    public ItemResource getResource(int slot) {
        return ItemResource.of(this.getStackInSlot(slot));
    }

    @Override
    public long getAmountAsLong(int slot) {
        return this.getStackInSlot(slot).getCount();
    }

    @Override
    protected int getCapacity(int slot, ItemResource resource) {
        return 1;
    }

    @Override
    public boolean isValid(int slot, ItemResource resource) {
        ItemStack stack = resource.toStack();
        return this.stockpot.canInsertIngredient(stack);
    }

    @Override
    public int insert(int slot, ItemResource resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        if (!this.stockpot.getInputs().get(slot).isEmpty()) {
            return 0;
        }
        return super.insert(slot, resource, amount, transaction);
    }

    @Override
    public int extract(int slot, ItemResource resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        return 0;
    }

    @Override
    protected void onContentsChanged(int slot, ItemStack previousContents) {
        ItemStack stack = this.stacks.set(slot, ItemStack.EMPTY);
        this.stockpot.insertIngredient(slot, stack);
    }
}
