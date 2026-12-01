package com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe;

import com.github.ysbbbbbb.kaleidoscopecookery.init.ModRecipes;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;

public class ChoppingBoardRecipe implements BaseRecipe<SingleRecipeInput> {
    private final Ingredient ingredient;
    private final int cutCount;
    private final Identifier modelId;
    // 读取配方时物品的默认组件尚未绑定，产物使用模板保存。
    private final List<Optional<ItemStackTemplate>> results;

    public ChoppingBoardRecipe(Ingredient ingredient, List<ItemStack> results, int cutCount, Identifier modelId) {
        this(ingredient, cutCount, modelId, results.stream().map(ChoppingBoardRecipe::toTemplate).toList());
    }

    private ChoppingBoardRecipe(Ingredient ingredient, int cutCount, Identifier modelId,
                                List<Optional<ItemStackTemplate>> results) {
        this.ingredient = ingredient;
        this.cutCount = Math.max(cutCount, 1);
        this.modelId = modelId;
        this.results = List.copyOf(results);
    }

    public static ChoppingBoardRecipe fromTemplates(Ingredient ingredient, List<ItemStackTemplate> results,
                                                    int cutCount, Identifier modelId) {
        return new ChoppingBoardRecipe(ingredient, cutCount, modelId, results.stream().map(Optional::of).toList());
    }

    @Override
    public boolean matches(SingleRecipeInput inv, Level level) {
        return this.ingredient.test(inv.getItem(0));
    }

    @Override
    public RecipeSerializer<ChoppingBoardRecipe> getSerializer() {
        return ModRecipes.CHOPPING_BOARD_SERIALIZER.get();
    }

    @Override
    public RecipeType<ChoppingBoardRecipe> getType() {
        return ModRecipes.CHOPPING_BOARD_RECIPE;
    }

    public Ingredient getIngredient() {
        return this.ingredient;
    }

    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> ingredients = NonNullList.create();
        ingredients.add(this.ingredient);
        return ingredients;
    }

    public ItemStack getResult() {
        return this.result();
    }

    @Override
    public ItemStack result() {
        if (this.results.isEmpty()) {
            return ItemStack.EMPTY;
        }
        return createResult(this.results.getFirst());
    }

    public List<ItemStack> getResults() {
        return this.results.stream().map(ChoppingBoardRecipe::createResult).toList();
    }

    public List<ItemStackTemplate> getResultTemplates() {
        return this.results.stream().map(Optional::orElseThrow).toList();
    }

    private static Optional<ItemStackTemplate> toTemplate(ItemStack stack) {
        if (stack.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(ItemStackTemplate.fromNonEmptyStack(stack));
    }

    private static ItemStack createResult(Optional<ItemStackTemplate> result) {
        if (result.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStackTemplate template = result.get();
        return new ItemStack(template.item(), template.count(), template.components());
    }

    public int getCutCount() {
        return cutCount;
    }

    public Identifier getModelId() {
        return modelId;
    }
}
