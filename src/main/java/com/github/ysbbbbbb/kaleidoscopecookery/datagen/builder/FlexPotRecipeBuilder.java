package com.github.ysbbbbbb.kaleidoscopecookery.datagen.builder;

import com.github.ysbbbbbb.kaleidoscopecookery.KaleidoscopeCookery;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.FlexPotRecipe;
import com.google.common.collect.Lists;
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
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.registries.DeferredItem;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public class FlexPotRecipeBuilder implements RecipeBuilder {
    private static final String NAME = "flex_pot";

    private final HolderGetter<Item> items;
    private int time = 200;
    private int stirFryCount = 3;
    private Optional<Ingredient> carrier = Optional.empty();
    private List<Ingredient> ingredients = Lists.newArrayList();
    private ItemStackTemplate result;

    public FlexPotRecipeBuilder(HolderGetter<Item> items) {
        this.items = items;
    }

    public static FlexPotRecipeBuilder builder(HolderGetter<Item> items) {
        return new FlexPotRecipeBuilder(items);
    }

    public FlexPotRecipeBuilder setTime(int time) {
        this.time = time;
        return this;
    }

    public FlexPotRecipeBuilder setStirFryCount(int stirFryCount) {
        this.stirFryCount = stirFryCount;
        return this;
    }

    public FlexPotRecipeBuilder setCarrier(@Nullable Ingredient ingredient) {
        this.carrier = Optional.ofNullable(ingredient);
        return this;
    }

    public FlexPotRecipeBuilder setCarrier(TagKey<Item> tagKey) {
        this.carrier = Optional.of(Ingredient.of(this.items.getOrThrow(tagKey)));
        return this;
    }

    public FlexPotRecipeBuilder setCarrier(ItemLike itemLike) {
        Item item = itemLike.asItem();
        this.carrier = item == Items.AIR ? Optional.empty() : Optional.of(Ingredient.of(item));
        return this;
    }

    public FlexPotRecipeBuilder setBowlCarrier() {
        this.carrier = Optional.of(Ingredient.of(Items.BOWL));
        return this;
    }

    @SuppressWarnings({"varargs", "all"})
    public FlexPotRecipeBuilder addInput(Object... ingredients) {
        for (Object ingredient : ingredients) {
            if (ingredient instanceof ItemLike itemLike) {
                Item item = itemLike.asItem();
                if (item != Items.AIR) {
                    this.ingredients.add(Ingredient.of(item));
                }
            } else if (ingredient instanceof ItemStack stack) {
                if (!stack.isEmpty()) {
                    this.ingredients.add(Ingredient.of(stack.getItem()));
                }
            } else if (ingredient instanceof TagKey tagKey) {
                this.ingredients.add(Ingredient.of(this.items.getOrThrow(tagKey)));
            } else if (ingredient instanceof Ingredient ingredientObj) {
                this.ingredients.add(ingredientObj);
            } else if (ingredient instanceof DeferredItem registryObject) {
                this.ingredients.add(Ingredient.of(((DeferredItem<Item>) registryObject).get()));
            }
        }
        return this;
    }

    public FlexPotRecipeBuilder setResult(Item result) {
        this.result = new ItemStackTemplate(result);
        return this;
    }

    public FlexPotRecipeBuilder setResult(Identifier result) {
        this.result = new ItemStackTemplate(BuiltInRegistries.ITEM.getValue(result));
        return this;
    }

    public FlexPotRecipeBuilder setResult(Item result, int count) {
        this.result = new ItemStackTemplate(result, count);
        return this;
    }

    public FlexPotRecipeBuilder setResult(Identifier result, int count) {
        this.result = new ItemStackTemplate(BuiltInRegistries.ITEM.getValue(result), count);
        return this;
    }

    public FlexPotRecipeBuilder setResult(ItemStack result) {
        this.result = ItemStackTemplate.fromNonEmptyStack(result);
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
        FlexPotRecipe recipe = new FlexPotRecipe(this.time, this.stirFryCount, this.carrier, this.ingredients, Optional.of(this.result));
        recipeOutput.accept(id, recipe, null);
    }
}
