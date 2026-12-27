package com.github.ysbbbbbb.kaleidoscopecookery.blockentity.decoration;

import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.BaseBlockEntity;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModBlocks;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems;
import com.github.ysbbbbbb.kaleidoscopecookery.inventory.itemhandler.FruitBasketHandler;
import com.github.ysbbbbbb.kaleidoscopecookery.item.FruitBasketItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import com.github.ysbbbbbb.kaleidoscopecookery.inventory.itemhandler.ItemHandlerHelper;
import com.github.ysbbbbbb.kaleidoscopecookery.inventory.itemhandler.ItemStackHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;

public class FruitBasketBlockEntity extends BaseBlockEntity {
    public static final String ITEMS = "BasketItems";
    private final FruitBasketHandler items = new FruitBasketHandler(this);

    public FruitBasketBlockEntity(BlockPos pPos, BlockState pBlockState) {
        super(ModBlocks.FRUIT_BASKET_BE.get(), pPos, pBlockState);
    }

    public boolean putOn(ItemStack stack) {
        if (stack.isEmpty() || !stack.canFitInsideContainerItems() || stack.is(ModItems.TRANSMUTATION_LUNCH_BAG.get())) {
            return false;
        }
        ItemStack reminder = ItemHandlerHelper.insertItemStacked(this.items, stack.copy(), false);
        if (stack.getCount() != reminder.getCount()) {
            stack.shrink(stack.getCount() - reminder.getCount());
            if (this.level != null) {
                this.level.playSound(null, this.worldPosition, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS);
            }
            return true;
        }
        return false;
    }

    public boolean takeOut(Player player) {
        for (int i = 0; i < items.getSlots(); i++) {
            ItemStack stack = items.getStackInSlot(i);
            if (!stack.isEmpty()) {
                ItemStack extractItem = items.extractItem(i, items.getSlotLimit(i), false);
                ItemHandlerHelper.giveItemToPlayer(player, extractItem);
                if (this.level != null) {
                    this.level.playSound(null, this.worldPosition, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS);
                }
                return true;
            }
        }
        return false;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putChild(ITEMS, this.items);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.items.deserialize(input.childOrEmpty(ITEMS));
    }

    public ItemStackHandler getItems() {
        return items;
    }

    public ResourceHandler<ItemResource> getItemResourceHandler() {
        return items.getResourceHandler();
    }

    public void saveItemsTo(ItemStack stack) {
        // 掉落物只保存内容，不能持有引用方块实体的 FruitBasketHandler。
        ItemStackHandler copy = new ItemStackHandler(items.getSlots());
        for (int slot = 0; slot < items.getSlots(); slot++) {
            copy.setStackInSlot(slot, items.getStackInSlot(slot).copy());
        }
        FruitBasketItem.saveItems(stack, copy);
    }

    public void setItems(ItemStackHandler items, RegistryAccess access) {
        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, access);
        items.serialize(output);
        this.items.deserialize(TagValueInput.create(ProblemReporter.DISCARDING, access, output.buildResult()));
        this.refresh();
    }
}
