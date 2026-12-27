package com.github.ysbbbbbb.kaleidoscopecookery.item;

import com.github.ysbbbbbb.kaleidoscopecookery.KaleidoscopeCookery;
import com.github.ysbbbbbb.kaleidoscopecookery.client.gui.overlay.RecipeBinderOverlay;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModDataComponents;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems;
import com.github.ysbbbbbb.kaleidoscopecookery.inventory.tooltip.RecipeBinderTooltip;
import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import com.github.ysbbbbbb.kaleidoscopecookery.inventory.itemhandler.ItemHandlerHelper;
import com.github.ysbbbbbb.kaleidoscopecookery.inventory.itemhandler.ItemStackHandler;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

public class RecipeBinderItem extends Item {
    public static final Identifier RECIPE_BINDER_STATE_PROPERTY = Identifier.fromNamespaceAndPath(KaleidoscopeCookery.MOD_ID, "recipe_binder_state");
    public static final int NORMAL = 0;
    public static final int OPEN = 1;
    public static final int SELECTED = 2;

    private static final int MAX_SIZE = 32;

    public RecipeBinderItem(Properties properties) {
        super(properties.stacksTo(1).component(DataComponents.TOOLTIP_DISPLAY,
                TooltipDisplay.DEFAULT.withHidden(DataComponents.CONTAINER, true)));
    }

    public static float getTexture(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed) {
        if (RecipeBinderOverlay.isOpenFor(stack, entity)) {
            return OPEN;
        }
        if (getSelectedIndex(stack) >= 0) {
            return SELECTED;
        }
        return NORMAL;
    }

    public static boolean hasRecipes(ItemStack binder) {
        return binder.has(DataComponents.CONTAINER);
    }

    public static ItemStackHandler getRecipes(ItemStack binder) {
        NonNullList<ItemStack> items = NonNullList.withSize(MAX_SIZE, ItemStack.EMPTY);
        binder.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(items);
        return new ItemStackHandler(items);
    }

    public static void setRecipes(ItemStack binder, ItemStackHandler items) {
        List<ItemStack> stacks = new ArrayList<>(items.getSlots());
        for (int i = 0; i < items.getSlots(); i++) {
            stacks.add(items.getStackInSlot(i));
        }
        ItemContainerContents contents = ItemContainerContents.fromItems(stacks);
        if (contents.getSlots() == 0) {
            binder.remove(DataComponents.CONTAINER);
        } else {
            binder.set(DataComponents.CONTAINER, contents);
        }
        if (getSelectedIndex(binder) < 0) {
            binder.remove(ModDataComponents.RECIPE_BINDER_SELECTED);
        }
    }

    private static ItemStack getRecipeAt(ItemStack binder, int index) {
        ItemContainerContents items = binder.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
        if (index < 0 || index >= MAX_SIZE || index >= items.getSlots()) {
            return ItemStack.EMPTY;
        }
        ItemStack recipe = items.getTemplateInSlot(index).map(template -> template.create()).orElse(ItemStack.EMPTY);
        return canAdd(recipe) ? recipe : ItemStack.EMPTY;
    }

    public static int getSelectedIndex(ItemStack binder) {
        int index = binder.getOrDefault(ModDataComponents.RECIPE_BINDER_SELECTED, -1);
        return getRecipeAt(binder, index).isEmpty() ? -1 : index;
    }

    public static void setSelectedIndex(ItemStack binder, int index) {
        if (!getRecipeAt(binder, index).isEmpty()) {
            binder.set(ModDataComponents.RECIPE_BINDER_SELECTED, index);
        } else {
            binder.remove(ModDataComponents.RECIPE_BINDER_SELECTED);
        }
    }

    public static ItemStack getSelectedRecipeStack(ItemStack binder) {
        return getRecipeAt(binder, binder.getOrDefault(ModDataComponents.RECIPE_BINDER_SELECTED, -1));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        ItemStack binder = context.getItemInHand();
        ItemStack selectedRecipe = getSelectedRecipeStack(binder);
        if (!selectedRecipe.isEmpty()) {
            InteractionResult result = RecipeItem.useRecipeOn(context, selectedRecipe);
            if (result != InteractionResult.PASS) {
                return result;
            }
        }
        return super.useOn(context);
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack binder, Slot slot, ClickAction action, Player player) {
        if (binder.getCount() != 1 || action != ClickAction.SECONDARY) {
            return false;
        }
        ItemStack clickItem = slot.getItem();
        if (clickItem.isEmpty()) {
            // 当点击的地方为空，那么取出物品
            removeOne(binder).ifPresent(stack -> {
                this.playRemoveOneSound(player);
                add(binder, slot.safeInsert(stack));
            });
        } else if (clickItem.canFitInsideContainerItems() && canAdd(clickItem)) {
            // 否则，放入菜谱
            int addCount = add(binder, clickItem, true);
            if (addCount > 0) {
                ItemStack takeout = slot.safeTake(clickItem.getCount(), addCount, player);
                if (!takeout.isEmpty()) {
                    add(binder, takeout);
                }
                this.playInsertSound(player);
            }
        }
        return true;
    }

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack binder, ItemStack other, Slot slot, ClickAction action,
                                            Player player, SlotAccess access) {
        if (binder.getCount() != 1) {
            return false;
        }
        if (action != ClickAction.SECONDARY || !slot.allowModification(player)) {
            return false;
        }
        if (other.isEmpty()) {
            removeOne(binder).ifPresent(stack -> {
                this.playRemoveOneSound(player);
                access.set(stack);
            });
        } else {
            int added = add(binder, other);
            if (added > 0) {
                this.playInsertSound(player);
                other.shrink(added);
            }
        }
        return true;
    }

    public static boolean canAdd(ItemStack recipe) {
        if (recipe.isEmpty()) {
            return false;
        }
        if (!recipe.is(ModItems.RECIPE_ITEM.get())) {
            return false;
        }
        return RecipeItem.hasRecipe(recipe);
    }

    private static Optional<ItemStack> removeOne(ItemStack binder) {
        if (!hasRecipes(binder)) {
            return Optional.empty();
        }
        ItemStackHandler items = getRecipes(binder);
        for (int i = 0; i < items.getSlots(); i++) {
            ItemStack extractItem = items.extractItem(i, items.getSlotLimit(i), false);
            if (!extractItem.isEmpty()) {
                setRecipes(binder, items);
                return Optional.of(extractItem);
            }
        }
        return Optional.empty();
    }

    private static int add(ItemStack binder, ItemStack recipe) {
        return add(binder, recipe, false);
    }

    private static int add(ItemStack binder, ItemStack recipe, boolean simulate) {
        if (recipe.isEmpty() || !recipe.canFitInsideContainerItems() || !canAdd(recipe)) {
            return 0;
        }
        int totalCount = recipe.getCount();

        ItemStackHandler items = getRecipes(binder);
        ItemStack remaining = ItemHandlerHelper.insertItemStacked(items, recipe, simulate);

        int addCount = totalCount - (remaining.isEmpty() ? 0 : remaining.getCount());
        if (!simulate && addCount > 0) {
            setRecipes(binder, items);
        }
        return addCount;
    }

    private void playRemoveOneSound(Entity entity) {
        entity.playSound(SoundEvents.BUNDLE_REMOVE_ONE, 0.8F, 0.8F + entity.level().getRandom().nextFloat() * 0.4F);
    }

    private void playInsertSound(Entity entity) {
        entity.playSound(SoundEvents.BUNDLE_INSERT, 0.8F, 0.8F + entity.level().getRandom().nextFloat() * 0.4F);
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        if (!hasRecipes(stack)) {
            return Optional.empty();
        }
        RecipeBinderTooltip value = new RecipeBinderTooltip(getRecipes(stack), getSelectedIndex(stack));
        return Optional.of(value);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        ItemStack selected = getSelectedRecipeStack(stack);
        if (!selected.isEmpty()) {
            tooltip.accept(Component.translatable("tooltip.kaleidoscope_cookery.recipe_binder.selected", selected.getHoverName())
                    .withStyle(ChatFormatting.GOLD));
        }
        tooltip.accept(Component.translatable("tooltip.kaleidoscope_cookery.recipe_binder")
                .withStyle(ChatFormatting.GRAY));
    }
}
