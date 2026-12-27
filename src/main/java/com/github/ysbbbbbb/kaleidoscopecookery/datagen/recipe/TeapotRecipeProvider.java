package com.github.ysbbbbbb.kaleidoscopecookery.datagen.recipe;

import com.github.ysbbbbbb.kaleidoscopecookery.datagen.builder.TeapotBuilder;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems;
import com.github.ysbbbbbb.kaleidoscopecookery.init.registry.TeacupRegistry;
import com.github.ysbbbbbb.kaleidoscopecookery.init.tag.TagMod;
import net.minecraft.advancements.Advancement;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.NeoForgeMod;

public class TeapotRecipeProvider extends ModRecipeProvider {
    public TeapotRecipeProvider(BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
        super(recipes, advancements);
    }

    @Override
    public void buildRecipes(RecipeOutput consumer) {
        TeapotBuilder.builder(this.items)
                .setTeaFluid(Fluids.WATER)
                .setIngredient(TagMod.FLOWER_TEA_INGREDIENTS)
                .setIngredientCount(1)
                .setResult(TeacupRegistry.getItem(TeacupRegistry.FLOWER_TEA))
                .setTime(240)
                .save(consumer);

        TeapotBuilder.builder(this.items)
                .setTeaFluid(Fluids.WATER)
                .setIngredient(ModItems.BARLEY_TEA_BAG)
                .setIngredientCount(1)
                .setResult(TeacupRegistry.getItem(TeacupRegistry.BARLEY_TEA))
                .setTime(240)
                .save(consumer);

        TeapotBuilder.builder(this.items)
                .setTeaFluid(Fluids.WATER)
                .setIngredient(ModItems.TIEGUANYIN_TEA_BAG)
                .setIngredientCount(1)
                .setResult(TeacupRegistry.getItem(TeacupRegistry.TIEGUANYIN))
                .setTime(240)
                .save(consumer);

        TeapotBuilder.builder(this.items)
                .setTeaFluid(Fluids.WATER)
                .setIngredient(ModItems.BILUOCHUN_TEA_BAG)
                .setIngredientCount(1)
                .setResult(TeacupRegistry.getItem(TeacupRegistry.BILUOCHUN))
                .setTime(240)
                .save(consumer);

        TeapotBuilder.builder(this.items)
                .setTeaFluid(Fluids.WATER)
                .setIngredient(ModItems.OOLONG_TEA_BAG)
                .setIngredientCount(1)
                .setResult(TeacupRegistry.getItem(TeacupRegistry.OOLONG))
                .setTime(240)
                .save(consumer);

        TeapotBuilder.builder(this.items)
                .setTeaFluid(Fluids.WATER)
                .setIngredient(ModItems.SAKURA_FUBUKI_TEA_BAG)
                .setIngredientCount(1)
                .setResult(TeacupRegistry.getItem(TeacupRegistry.SAKURA_FUBUKI))
                .setTime(240)
                .save(consumer);

        TeapotBuilder.builder(this.items)
                .setTeaFluid(NeoForgeMod.MILK.get())
                .setIngredient(ModItems.BUTTER_TEA_BAG)
                .setIngredientCount(1)
                .setResult(TeacupRegistry.getItem(TeacupRegistry.BUTTER_TEA))
                .setTime(240)
                .save(consumer);
    }
}
