package com.github.ysbbbbbb.kaleidoscopecookery.compat.farmersdelight;

import com.github.ysbbbbbb.kaleidoscopecookery.api.event.StockpotMatchRecipeEvent;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.StockpotRecipe;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.serializer.StockpotRecipeSerializer;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModRecipes;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;
import vectorwing.farmersdelight.common.crafting.CookingPotRecipe;
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;

import java.util.List;

public class CookingPotCompat {
    static void getTransformRecipeForJei(Level level, List<RecipeHolder<StockpotRecipe>> recipes) {
        if (level == null) {
            return;
        }
        // fix8 会在数据包同步时发送 COOKING 配方，配方查看器可以直接使用客户端缓存。
        ModRecipes.getRecipeMap(level).byType(ModRecipeTypes.COOKING.get()).forEach(recipe -> {
            recipes.add(transformRecipe(recipe));
        });
    }

    static RecipeHolder<StockpotRecipe> transformRecipe(RecipeHolder<CookingPotRecipe> holder) {
        CookingPotRecipe cookingPotRecipe = holder.value();
        // fix8 的 CookingPotRecipe 提供配料、产物、烹饪时间和容器，其中 getResultItem() 为无参方法。
        // 默认全部使用水作为汤底
        StockpotRecipe recipe = new StockpotRecipe(
                cookingPotRecipe.getIngredients(),
                cookingPotRecipe.getResultItem(),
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

        // fix8 的厨锅配方使用 RecipeWrapper 匹配输入。
        List<ItemStack> items = event.getInput().getInputs();
        RecipeWrapper wrapper = new RecipeWrapper(new ItemStackHandler(NonNullList.copyOf(items)));
        Level level = event.getLevel();
        ModRecipes.getRecipeMap(level).getRecipesFor(ModRecipeTypes.COOKING.get(), wrapper, level)
                .findFirst().ifPresent(recipe -> {
                    // 如果找到匹配的农夫乐事厨锅配方，则将其转换为本模组汤锅配方
                    event.setOutput(transformRecipe(recipe));
                });
    }
}
