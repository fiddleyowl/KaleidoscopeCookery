package com.github.ysbbbbbb.kaleidoscopecookery.datagen;

import com.github.ysbbbbbb.kaleidoscopecookery.datagen.recipe.*;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems;
import com.google.common.collect.Lists;
import net.minecraft.advancements.Advancement;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.SmithingTransformRecipeBuilder;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;

import java.util.List;

public class ModRecipeGenerator extends ModRecipeProvider {
    private final List<ModRecipeProvider> providers = Lists.newArrayList();

    public ModRecipeGenerator(BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
        super(recipes, advancements);
        providers.add(new ChoppingBoardRecipeProvider(recipes, advancements));
        providers.add(new DecorationRecipeProvider(recipes, advancements));
        providers.add(new FoodBiteRecipeProvider(recipes, advancements));
        providers.add(new PotRecipeProvider(recipes, advancements));
        providers.add(new ShapedRecipeProvider(recipes, advancements));
        providers.add(new ShapelessRecipeProvider(recipes, advancements));
        providers.add(new SimpleCookingRecipeProvider(recipes, advancements));
        providers.add(new SimplePotRecipeProvider(recipes, advancements));
        providers.add(new StockpotRecipeProvider(recipes, advancements));
        providers.add(new MillstoneRecipeProvider(recipes, advancements));
        providers.add(new SteamerRecipeProvider(recipes, advancements));
        providers.add(new TeapotRecipeProvider(recipes, advancements));
        providers.add(new BambooTrayRecipeProvider(recipes, advancements));
    }

    @Override
    public void buildRecipes(RecipeOutput consumer) {
        SmithingTransformRecipeBuilder.smithing(Ingredient.of(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE),
                        Ingredient.of(ModItems.DIAMOND_KITCHEN_KNIFE.get()), Ingredient.of(Items.NETHERITE_INGOT),
                        RecipeCategory.TOOLS, ModItems.NETHERITE_KITCHEN_KNIFE.get())
                .unlocks("has_netherite_ingot", has(Items.NETHERITE_INGOT))
                .save(consumer, "netherite_kitchen_knife_smithing");
        for (ModRecipeProvider provider : providers) {
            provider.buildRecipes(consumer);
        }
    }
}
