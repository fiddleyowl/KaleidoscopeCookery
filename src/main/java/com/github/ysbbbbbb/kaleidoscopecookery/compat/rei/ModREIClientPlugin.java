package com.github.ysbbbbbb.kaleidoscopecookery.compat.rei;

import com.github.ysbbbbbb.kaleidoscopecookery.compat.rei.category.*;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.RiceBowlRecipeMaker;
import me.shedaniel.rei.RoughlyEnoughItemsCoreClient;
import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.registry.ReloadStage;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import me.shedaniel.rei.forge.REIPluginClient;
import me.shedaniel.rei.plugin.common.displays.crafting.DefaultCustomShapelessDisplay;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.List;
import java.util.Optional;

@REIPluginClient
public class ModREIClientPlugin implements REIClientPlugin {

    public static void onRecipesReceived() {
        // 厨具配方在原版配方更新之后到达，需要用新配方重新生成展示。
        RoughlyEnoughItemsCoreClient.reloadPlugins(null, ReloadStage.END);
    }

    @Override
    public void registerCategories(CategoryRegistry registry) {
        ReiChoppingBoardRecipeCategory.registerCategories(registry);
        ReiMillstoneRecipeCategory.registerCategories(registry);
        ReiPotRecipeCategory.registerCategories(registry);
        ReiFlexPotRecipeCategory.registerCategories(registry);
        ReiStockpotRecipeCategory.registerCategories(registry);
        ReiFlexStockpotRecipeCategory.registerCategories(registry);
        ReiSteamerRecipeCategory.registerCategories(registry);
        ReiTeapotRecipeCategory.registerCategories(registry);
        ReiBambooTrayRecipeCategory.registerCategories(registry);
    }

    @Override
    public void registerDisplays(DisplayRegistry registry) {
        ReiChoppingBoardRecipeCategory.registerDisplays(registry);
        ReiMillstoneRecipeCategory.registerDisplays(registry);
        ReiPotRecipeCategory.registerDisplays(registry);
        ReiFlexPotRecipeCategory.registerDisplays(registry);
        ReiStockpotRecipeCategory.registerDisplays(registry);
        ReiFlexStockpotRecipeCategory.registerDisplays(registry);
        ReiSteamerRecipeCategory.registerDisplays(registry);
        ReiTeapotRecipeCategory.registerDisplays(registry);
        ReiBambooTrayRecipeCategory.registerDisplays(registry);

        for (RecipeHolder<CraftingRecipe> recipe : RiceBowlRecipeMaker.createRecipes()) {
            CraftingRecipe crafting = recipe.value();
            List<EntryIngredient> inputs = ReiUtil.ofIngredients(crafting.placementInfo().ingredients());
            EntryIngredient output = EntryIngredients.ofSlotDisplay(crafting.display().getFirst().result());
            registry.add(new DefaultCustomShapelessDisplay(inputs, List.of(output), Optional.of(recipe.id().identifier())));
        }
    }
}
