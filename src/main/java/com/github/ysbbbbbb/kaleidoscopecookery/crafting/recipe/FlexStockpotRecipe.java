package com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe;

import com.github.ysbbbbbb.kaleidoscopecookery.crafting.container.StockpotInput;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModRecipes;
import com.google.common.collect.Sets;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.util.RecipeMatcher;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static com.github.ysbbbbbb.kaleidoscopecookery.crafting.serializer.StockpotRecipeSerializer.DEFAULT_SOUP_BASE;

public record FlexStockpotRecipe(NonNullList<Ingredient> ingredients,
                                 Identifier soupBase, Optional<ItemStackTemplate> resultTemplate, int time,
                                 Optional<Ingredient> carrier, StockpotVisuals visuals,
                                 boolean fillEmptySlots) implements BaseRecipe<StockpotInput> {
    public FlexStockpotRecipe(NonNullList<Ingredient> ingredients,
                              Identifier soupBase, ItemStack result, int time,
                              Optional<Ingredient> carrier, StockpotVisuals visuals, boolean fillEmptySlots) {
        this(ingredients, soupBase, toTemplate(result), time, carrier, visuals, fillEmptySlots);
    }

    public FlexStockpotRecipe(NonNullList<Ingredient> ingredients,
                              Identifier soupBase, ItemStack result,
                              int time, Optional<Ingredient> carrier, StockpotVisuals visuals) {
        this(ingredients, soupBase, result, time, carrier, visuals, false);
    }

    public FlexStockpotRecipe(List<Ingredient> ingredients,
                              Identifier soupBase, ItemStack result,
                              int time, Optional<Ingredient> carrier, StockpotVisuals visuals
    ) {
        this(ingredients, soupBase, toTemplate(result), time, carrier, visuals);
    }

    public FlexStockpotRecipe(List<Ingredient> ingredients,
                              Identifier soupBase, Optional<ItemStackTemplate> resultTemplate, int time,
                              Optional<Ingredient> carrier, StockpotVisuals visuals) {
        this(NonNullList.copyOf(ingredients.subList(0, Math.min(ingredients.size(), RECIPES_SIZE))),
                soupBase, resultTemplate, time, carrier, visuals, true);
    }

    public FlexStockpotRecipe(NonNullList<Ingredient> ingredients,
                              ItemStack result, int time, ItemStack container) {
        this(ingredients, DEFAULT_SOUP_BASE, result, time,
                container.isEmpty()
                        ? Optional.empty()
                        : Optional.of(Ingredient.of(container.getItem())),
                StockpotVisuals.DEFAULT
        );
    }

    public Identifier cookingTexture() {
        return this.visuals.cookingTexture();
    }

    public Identifier finishedTexture() {
        return this.visuals.finishedTexture();
    }

    public int cookingBubbleColor() {
        return this.visuals.cookingBubbleColor();
    }

    public int finishedBubbleColor() {
        return this.visuals.finishedBubbleColor();
    }

    @Override
    public boolean matches(StockpotInput container, Level level) {
        if (!container.getSoupBase().equals(this.soupBase)) {
            return false;
        }
        NonNullList<ItemStack> merged = NonNullList.withSize(FlexStockpotRecipe.RECIPES_SIZE, ItemStack.EMPTY);
        Set<Item> record = Sets.newHashSet();
        int index = 0;
        for (int i = 0; i < container.size(); i++) {
            ItemStack stack = container.getItem(i);
            Item item = stack.getItem();
            if (!stack.isEmpty() && !record.contains(item)) {
                merged.set(index, stack);
                record.add(item);
                index++;
                if (index >= merged.size()) {
                    break;
                }
            }
        }
        return RecipeMatcher.findMatches(merged, BaseRecipe.fillInputs(ingredients, fillEmptySlots)) != null;
    }

    @Override
    public ItemStack result() {
        if (resultTemplate.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStackTemplate template = resultTemplate.get();
        return new ItemStack(template.item(), template.count(), template.components());
    }

    private static Optional<ItemStackTemplate> toTemplate(ItemStack result) {
        if (result.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(ItemStackTemplate.fromNonEmptyStack(result));
    }

    public NonNullList<Ingredient> getIngredients() {
        return ingredients;
    }

    @Override
    public RecipeSerializer<FlexStockpotRecipe> getSerializer() {
        return ModRecipes.FLEX_STOCKPOT_SERIALIZER.get();
    }

    @Override
    public RecipeType<FlexStockpotRecipe> getType() {
        return ModRecipes.FLEX_STOCKPOT_RECIPE;
    }
}
