package com.github.ysbbbbbb.kaleidoscopecookery.inventory.itemhandler;

import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.decoration.FruitBasketBlockEntity;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.transfer.CombinedResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStackResourceHandler;
import org.jetbrains.annotations.NotNull;

import java.util.stream.IntStream;

public class FruitBasketHandler extends ItemStackHandler {
    private final FruitBasketBlockEntity blockEntity;
    private final ResourceHandler<ItemResource> resourceHandler;

    public FruitBasketHandler(FruitBasketBlockEntity blockEntity) {
        super(8);
        this.blockEntity = blockEntity;
        this.resourceHandler = new CombinedResourceHandler<>(IntStream.range(0, getSlots())
                .mapToObj(this::createSlotHandler).toList());
    }

    public ResourceHandler<ItemResource> getResourceHandler() {
        return resourceHandler;
    }

    private ItemStackResourceHandler createSlotHandler(int slot) {
        return new ItemStackResourceHandler() {
            @Override
            protected ItemStack getStack() {
                return stacks.get(slot);
            }

            @Override
            protected void setStack(ItemStack stack) {
                stacks.set(slot, stack);
            }

            @Override
            protected boolean isValid(ItemResource resource) {
                return isItemValid(slot, resource.toStack());
            }

            @Override
            protected void onRootCommit(ItemStack original) {
                onContentsChanged(slot);
            }
        };
    }

    @Override
    public boolean isItemValid(int slot, @NotNull ItemStack stack) {
        return stack.canFitInsideContainerItems() && !stack.is(ModItems.TRANSMUTATION_LUNCH_BAG.get());
    }

    @Override
    protected void onContentsChanged(int slot) {
        this.blockEntity.refresh();
    }
}
