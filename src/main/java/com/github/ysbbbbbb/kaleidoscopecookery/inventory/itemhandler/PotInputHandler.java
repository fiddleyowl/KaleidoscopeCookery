package com.github.ysbbbbbb.kaleidoscopecookery.inventory.itemhandler;

import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.PotBlockEntity;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.PotRecipe;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class PotInputHandler extends ItemStacksResourceHandler {
    private final PotBlockEntity pot;

    public PotInputHandler(PotBlockEntity pot) {
        super(PotRecipe.RECIPES_SIZE);
        this.pot = pot;
    }

    // 事务提交前，新增的物品暂存在 stacks 中，避免模拟投料时返还容器。
    private ItemStack getStackInSlot(int slot) {
        ItemStack pending = this.stacks.get(slot);
        return pending.isEmpty() ? this.pot.getInputs().get(slot) : pending;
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
        if (this.pot.canInsertOil(stack)) {
            // 所有槽位共用一份油。
            return this.stacks.stream().allMatch(ItemStack::isEmpty);
        }
        return this.pot.canInsertIngredient(stack);
    }

    @Override
    public int insert(int slot, ItemResource resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        if (!this.pot.getInputs().get(slot).isEmpty()) {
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
        if (this.pot.canInsertOil(stack) && this.pot.getLevel() != null) {
            this.pot.insertOilByAutomation(this.pot.getLevel());
            return;
        }
        this.pot.insertIngredient(slot, stack);
    }
}
