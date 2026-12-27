package com.github.ysbbbbbb.kaleidoscopecookery.compat.farmersdelight;

import com.github.ysbbbbbb.kaleidoscopecookery.api.event.StockpotMatchRecipeEvent;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.StockpotRecipe;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.serializer.StockpotRecipeSerializer;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModRecipes;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import vectorwing.farmersdelight.common.crafting.CookingPotRecipe;
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;

import java.util.List;

public class CookingPotCompat {
    static void getTransformRecipeForJei(Level level, List<RecipeHolder<StockpotRecipe>> recipes) {
        if (level == null) {
            return;
        }
        ModRecipes.getRecipeMap(level).byType(ModRecipeTypes.COOKING.get()).forEach(recipe -> {
            recipes.add(transformRecipe(recipe));
        });
    }

    static RecipeHolder<StockpotRecipe> transformRecipe(RecipeHolder<CookingPotRecipe> holder) {
        CookingPotRecipe cookingPotRecipe = holder.value();
        // 默认全部使用水作为汤底
        StockpotRecipe recipe = new StockpotRecipe(
                cookingPotRecipe.getIngredients(),
                cookingPotRecipe.assemble(CraftingInput.EMPTY),
                cookingPotRecipe.getCookTime(),
                cookingPotRecipe.getOutputContainer()
        );
        return new RecipeHolder<>(holder.id(), recipe);
    }

    @SubscribeEvent
    static void afterStockpotRecipeMatch(StockpotMatchRecipeEvent.Post event) {
        if (!event.getRawOutput().equals(StockpotRecipeSerializer.EMPTY_ID)) {
            return;
        }

        Level level = event.getLevel();
        ModRecipes.getRecipeMap(level).getRecipesFor(ModRecipeTypes.COOKING.get(), event.getInput(), level)
                .findFirst().ifPresent(recipe -> {
                    // 如果找到匹配的农夫乐事厨锅配方，则将其转换为本模组汤锅配方
                    event.setOutput(transformRecipe(recipe));
                });
    }
}
