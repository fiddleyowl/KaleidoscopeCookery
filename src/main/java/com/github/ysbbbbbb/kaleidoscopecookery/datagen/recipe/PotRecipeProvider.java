package com.github.ysbbbbbb.kaleidoscopecookery.datagen.recipe;

import com.github.ysbbbbbb.kaleidoscopecookery.datagen.builder.FlexPotRecipeBuilder;
import com.github.ysbbbbbb.kaleidoscopecookery.datagen.builder.PotRecipeBuilder;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems;
import com.github.ysbbbbbb.kaleidoscopecookery.init.tag.TagCommon;
import net.minecraft.advancements.Advancement;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.neoforged.neoforge.common.Tags;

public class PotRecipeProvider extends ModRecipeProvider {
    public PotRecipeProvider(BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
        super(recipes, advancements);
    }

    @Override
    public void buildRecipes(RecipeOutput consumer) {
        PotRecipeBuilder.builder(this.items)
                .addInput(TagCommon.CROPS_CHILI_PEPPER, TagCommon.CROPS_CHILI_PEPPER,
                        TagCommon.DOUGH, TagCommon.DOUGH,
                        ModItems.RAW_CUT_SMALL_MEATS.get(), ModItems.RAW_CUT_SMALL_MEATS.get())
                .setResult(ModItems.DONKEY_BURGER.get())
                .save(consumer);

        PotRecipeBuilder.builder(this.items)
                .addInput(TagCommon.EGGS, TagCommon.EGGS, TagCommon.COOKED_RICE)
                .setBowlCarrier()
                .setResult(ModItems.EGG_FRIED_RICE.get())
                .save(consumer);

        PotRecipeBuilder.builder(this.items)
                .addInput(TagCommon.EGGS, TagCommon.EGGS, TagCommon.EGGS,
                        TagCommon.CROPS_TOMATO, TagCommon.CROPS_TOMATO, TagCommon.CROPS_TOMATO)
                .setBowlCarrier()
                .setResult(ModItems.SCRAMBLE_EGG_WITH_TOMATOES.get())
                .save(consumer);

        PotRecipeBuilder.builder(this.items)
                .addInput(TagCommon.RAW_BEEF, TagCommon.RAW_BEEF, TagCommon.RAW_BEEF,
                        ModItems.RED_CHILI.get(), ModItems.RED_CHILI.get(), ModItems.RED_CHILI.get())
                .setBowlCarrier()
                .setResult(ModItems.BRAISED_BEEF.get())
                .save(consumer);

        PotRecipeBuilder.builder(this.items)
                .addInput(ModItems.GREEN_CHILI.get(), ModItems.GREEN_CHILI.get(), ModItems.GREEN_CHILI.get())
                .addInput(TagCommon.RAW_PORK, TagCommon.RAW_PORK, TagCommon.RAW_PORK)
                .setBowlCarrier()
                .setResult(ModItems.STIR_FRIED_PORK_WITH_PEPPERS.get())
                .save(consumer);

        PotRecipeBuilder.builder(this.items)
                .addInput(Items.SUGAR, Items.SUGAR, Items.SUGAR)
                .addInput(TagCommon.RAW_PORK, TagCommon.RAW_PORK, TagCommon.RAW_PORK)
                .setBowlCarrier()
                .setResult(ModItems.SWEET_AND_SOUR_PORK.get())
                .save(consumer);

        PotRecipeBuilder.builder(this.items)
                .addInput(Tags.Items.MUSHROOMS, Tags.Items.MUSHROOMS, TagCommon.RAW_PORK,
                        TagCommon.RAW_PORK, TagCommon.CROPS_CHILI_PEPPER, TagCommon.CROPS_CHILI_PEPPER)
                .setBowlCarrier()
                .setResult(ModItems.FISH_FLAVORED_SHREDDED_PORK.get())
                .save(consumer);

        PotRecipeBuilder.builder(this.items)
                .addInput(Items.LEATHER, Items.SUGAR, Items.SUGAR, Items.SUGAR, Items.SUGAR)
                .setResult(ModItems.STICKY_CANDY.get())
                .save(consumer);

        // 模糊配方
        FlexPotRecipeBuilder.builder(this.items)
                .addInput(TagCommon.CROPS_CHILI_PEPPER, TagCommon.DOUGH, ModItems.RAW_CUT_SMALL_MEATS.get())
                .setResult(ModItems.DONKEY_BURGER.get())
                .save(consumer);

        FlexPotRecipeBuilder.builder(this.items)
                .addInput(TagCommon.EGGS, TagCommon.COOKED_RICE)
                .setBowlCarrier()
                .setResult(ModItems.EGG_FRIED_RICE.get())
                .save(consumer);

        FlexPotRecipeBuilder.builder(this.items)
                .addInput(TagCommon.EGGS, TagCommon.CROPS_TOMATO)
                .setBowlCarrier()
                .setResult(ModItems.SCRAMBLE_EGG_WITH_TOMATOES.get())
                .save(consumer);

        FlexPotRecipeBuilder.builder(this.items)
                .addInput(TagCommon.RAW_BEEF, TagCommon.CROPS_CHILI_PEPPER)
                .setBowlCarrier()
                .setResult(ModItems.BRAISED_BEEF.get())
                .save(consumer);

        FlexPotRecipeBuilder.builder(this.items)
                .addInput(TagCommon.RAW_PORK, TagCommon.CROPS_CHILI_PEPPER)
                .setBowlCarrier()
                .setResult(ModItems.STIR_FRIED_PORK_WITH_PEPPERS.get())
                .save(consumer);

        FlexPotRecipeBuilder.builder(this.items)
                .addInput(TagCommon.RAW_PORK, Items.SUGAR)
                .setBowlCarrier()
                .setResult(ModItems.SWEET_AND_SOUR_PORK.get())
                .save(consumer);

        FlexPotRecipeBuilder.builder(this.items)
                .addInput(TagCommon.RAW_PORK, TagCommon.CROPS_CHILI_PEPPER, Tags.Items.MUSHROOMS)
                .setBowlCarrier()
                .setResult(ModItems.FISH_FLAVORED_SHREDDED_PORK.get())
                .save(consumer);

        FlexPotRecipeBuilder.builder(this.items)
                .addInput(Items.LEATHER, Items.SUGAR)
                .setResult(ModItems.STICKY_CANDY.get())
                .save(consumer);
    }
}
