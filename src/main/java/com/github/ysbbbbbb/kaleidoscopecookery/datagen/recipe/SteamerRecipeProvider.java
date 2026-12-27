package com.github.ysbbbbbb.kaleidoscopecookery.datagen.recipe;

import com.github.ysbbbbbb.kaleidoscopecookery.datagen.builder.SteamerBuilder;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems;
import com.github.ysbbbbbb.kaleidoscopecookery.init.tag.TagCommon;
import net.minecraft.advancements.Advancement;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;

public class SteamerRecipeProvider extends ModRecipeProvider {
    public SteamerRecipeProvider(BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
        super(recipes, advancements);
    }

    @Override
    public void buildRecipes(RecipeOutput consumer) {
        SteamerBuilder.builder()
                .setIngredient(ModItems.STUFFED_DOUGH_FOOD.get())
                .setResult(ModItems.BAOZI.get())
                .save(consumer);

        SteamerBuilder.builder()
                .setIngredient(TagCommon.DOUGH, this.items)
                .setResult(ModItems.MANTOU.get())
                .save(consumer);

        SteamerBuilder.builder()
                .setIngredient(Items.SLIME_BALL)
                .setResult(ModItems.QINGTUAN.get())
                .save(consumer);

        SteamerBuilder.builder()
                .setIngredient(ModItems.RAW_BAMBOO_TUBE_RICE.get())
                .setResult(ModItems.BAMBOO_TUBE_RICE.get())
                .save(consumer);
    }
}
