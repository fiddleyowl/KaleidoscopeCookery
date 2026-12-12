package com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe;

import com.github.ysbbbbbb.kaleidoscopecookery.init.ModRecipes;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * 合成后按指定数量返还容器物品的无序工作台配方
 */
public class ShapelessRemainderRecipe extends NormalCraftingRecipe {
    private final ShapelessRecipe recipe;
    private final ItemStackTemplate remainder;
    private final int remainderCount;

    public ShapelessRemainderRecipe(ShapelessRecipe recipe, ItemStackTemplate remainder, int remainderCount) {
        super(new CommonInfo(recipe.showNotification()), new CraftingBookInfo(recipe.category(), recipe.group()));
        this.recipe = recipe;
        this.remainder = remainder;
        this.remainderCount = remainderCount;
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return recipe.matches(input, level);
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        return recipe.assemble(input);
    }

    @Override
    protected PlacementInfo createPlacementInfo() {
        return recipe.placementInfo();
    }

    @Override
    public List<RecipeDisplay> display() {
        return recipe.display();
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput container) {
        NonNullList<ItemStack> remaining = recipe.getRemainingItems(container);
        if (this.remainderCount <= 0) {
            return remaining;
        }
        // 将前 n 个空位变成所设置的遗留物
        int left = this.remainderCount;
        for (int i = 0; i < remaining.size() && left > 0; i++) {
            if (remaining.get(i).isEmpty() && !container.getItem(i).isEmpty()) {
                remaining.set(i, this.remainder.create());
                left--;
            }
        }
        return remaining;
    }

    public ShapelessRecipe getRecipe() {
        return recipe;
    }

    public ItemStackTemplate getRemainder() {
        return remainder;
    }

    public int getRemainderCount() {
        return remainderCount;
    }

    @Override
    public RecipeSerializer<ShapelessRemainderRecipe> getSerializer() {
        return ModRecipes.SHAPELESS_REMAINDER_SERIALIZER.get();
    }
}
