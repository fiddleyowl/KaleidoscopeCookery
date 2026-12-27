package com.github.ysbbbbbb.kaleidoscopecookery.inventory.itemhandler;

import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.TeapotBlockEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class TeapotInputHandler {
    private final TeapotBlockEntity teapot;

    public TeapotInputHandler(TeapotBlockEntity teapot) {
        this.teapot = teapot;
    }

    public int getSlots() {
        return 1;
    }

    public @NotNull ItemStack getStackInSlot(int slot) {
        return slot == 0 ? this.teapot.getInput() : ItemStack.EMPTY;
    }

    public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
        if (slot != 0 || !this.teapot.canInsertIngredient(stack)) {
            return stack;
        }
        if (!simulate) {
            this.teapot.insertIngredient(stack);
        }
        ItemStack remainder = stack.copy();
        remainder.shrink(1);
        return remainder;
    }

    public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
        return ItemStack.EMPTY;
    }

    public int getSlotLimit(int slot) {
        return 1;
    }

    public boolean isItemValid(int slot, @NotNull ItemStack stack) {
        return slot == 0 && this.teapot.canInsertIngredient(stack);
    }
}
