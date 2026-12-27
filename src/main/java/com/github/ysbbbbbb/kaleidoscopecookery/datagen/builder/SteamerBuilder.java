package com.github.ysbbbbbb.kaleidoscopecookery.datagen.builder;

import com.github.ysbbbbbb.kaleidoscopecookery.KaleidoscopeCookery;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.SteamerRecipe;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

public class SteamerBuilder implements RecipeBuilder {
    private static final String NAME = "steamer";

    private @Nullable Ingredient ingredient;
    private ItemStackTemplate result;
    private int cookTick = 60 * 20;

    public static SteamerBuilder builder() {
        return new SteamerBuilder();
    }

    public SteamerBuilder setIngredient(ItemLike itemLike) {
        this.ingredient = Ingredient.of(itemLike);
        return this;
    }

    public SteamerBuilder setIngredient(TagKey<Item> itemLike, HolderGetter<Item> items) {
        this.ingredient = Ingredient.of(items.getOrThrow(itemLike));
        return this;
    }

    public SteamerBuilder setResult(ItemStack stack) {
        this.result = ItemStackTemplate.fromNonEmptyStack(stack);
        return this;
    }

    public SteamerBuilder setResult(ItemLike itemLike) {
        this.result = new ItemStackTemplate(itemLike.asItem());
        return this;
    }

    public SteamerBuilder setResult(ItemLike itemLike, int count) {
        this.result = new ItemStackTemplate(itemLike.asItem(), count);
        return this;
    }

    public SteamerBuilder setCookTick(int cookTick) {
        this.cookTick = Math.max(cookTick, 1);
        return this;
    }

    @Override
    public RecipeBuilder unlockedBy(String name, Criterion<?> criterion) {
        return this;
    }

    @Override
    public RecipeBuilder group(@Nullable String groupName) {
        return this;
    }

    public Item getResult() {
        return this.result.item().value();
    }

    @Override
    public ResourceKey<Recipe<?>> defaultId() {
        String path = BuiltInRegistries.ITEM.getKey(this.getResult()).getPath();
        Identifier filePath = Identifier.fromNamespaceAndPath(KaleidoscopeCookery.MOD_ID, NAME + "/" + path);
        return ResourceKey.create(Registries.RECIPE, filePath);
    }

    @Override
    public void save(RecipeOutput output, String recipeId) {
        Identifier filePath = Identifier.fromNamespaceAndPath(KaleidoscopeCookery.MOD_ID, NAME + "/" + recipeId);
        this.save(output, ResourceKey.create(Registries.RECIPE, filePath));
    }

    @Override
    public void save(RecipeOutput recipeOutput, ResourceKey<Recipe<?>> id) {
        SteamerRecipe recipe = new SteamerRecipe(Objects.requireNonNull(this.ingredient), this.result, this.cookTick);
        recipeOutput.accept(id, recipe, null);
    }
}
