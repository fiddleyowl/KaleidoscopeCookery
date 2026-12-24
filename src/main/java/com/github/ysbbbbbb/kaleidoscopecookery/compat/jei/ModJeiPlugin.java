package com.github.ysbbbbbb.kaleidoscopecookery.compat.jei;

import com.github.ysbbbbbb.kaleidoscopecookery.KaleidoscopeCookery;
import com.github.ysbbbbbb.kaleidoscopecookery.compat.jei.category.*;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.RiceBowlRecipeMaker;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems;
import com.github.ysbbbbbb.kaleidoscopecookery.item.OilPotItem;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.minecraft.resources.Identifier;

@JeiPlugin
public class ModJeiPlugin implements IModPlugin {
    private static final Identifier UID = Identifier.fromNamespaceAndPath(KaleidoscopeCookery.MOD_ID, "jei");

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        registration.registerSubtypeInterpreter(ModItems.OIL_POT.get(),
                (stack, context) -> context == UidContext.Ingredient ? OilPotItem.hasOil(stack) : null);
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new PotRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new FlexPotRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new ChoppingBoardRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new StockpotRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new FlexStockpotRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new MillstoneRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new SteamerRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new TeapotRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new BambooTrayRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(PotRecipeCategory.TYPE, PotRecipeCategory.getRecipes());
        registration.addRecipes(FlexPotRecipeCategory.TYPE, FlexPotRecipeCategory.getRecipes());
        registration.addRecipes(ChoppingBoardRecipeCategory.TYPE, ChoppingBoardRecipeCategory.getRecipes());
        registration.addRecipes(StockpotRecipeCategory.TYPE, StockpotRecipeCategory.getRecipes());
        registration.addRecipes(FlexStockpotRecipeCategory.TYPE, FlexStockpotRecipeCategory.getRecipes());
        registration.addRecipes(MillstoneRecipeCategory.TYPE, MillstoneRecipeCategory.getRecipes());
        registration.addRecipes(SteamerRecipeCategory.TYPE, SteamerRecipeCategory.getRecipes());
        registration.addRecipes(TeapotRecipeCategory.TYPE, TeapotRecipeCategory.getRecipes());
        registration.addRecipes(BambooTrayRecipeCategory.TYPE, BambooTrayRecipeCategory.getRecipes());

        registration.addRecipes(RecipeTypes.CRAFTING, RiceBowlRecipeMaker.createRecipes());
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(ModItems.POT.get(), PotRecipeCategory.TYPE);
        registration.addRecipeCatalyst(ModItems.POT.get(), FlexPotRecipeCategory.TYPE);
        registration.addRecipeCatalyst(ModItems.CHOPPING_BOARD.get(), ChoppingBoardRecipeCategory.TYPE);
        registration.addRecipeCatalyst(ModItems.STOCKPOT.get(), StockpotRecipeCategory.TYPE);
        registration.addRecipeCatalyst(ModItems.STOCKPOT.get(), FlexStockpotRecipeCategory.TYPE);
        registration.addRecipeCatalyst(ModItems.MILLSTONE.get(), MillstoneRecipeCategory.TYPE);
        registration.addRecipeCatalyst(ModItems.STEAMER.get(), SteamerRecipeCategory.TYPE);
        registration.addRecipeCatalyst(ModItems.TEAPOT.get(), TeapotRecipeCategory.TYPE);
        registration.addRecipeCatalyst(ModItems.BAMBOO_TRAY.get(), BambooTrayRecipeCategory.TYPE);
    }

    @Override
    public Identifier getPluginUid() {
        return UID;
    }
}
