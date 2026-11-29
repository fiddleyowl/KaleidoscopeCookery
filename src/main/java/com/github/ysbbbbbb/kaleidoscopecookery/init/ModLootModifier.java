package com.github.ysbbbbbb.kaleidoscopecookery.init;


import com.github.ysbbbbbb.kaleidoscopecookery.loot.AdvanceBlockMatchTool;
import com.github.ysbbbbbb.kaleidoscopecookery.loot.AdvanceEntityMatchTool;
import com.github.ysbbbbbb.kaleidoscopecookery.loot.RecipeRandomlyFunction;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;

@EventBusSubscriber
public final class ModLootModifier {
    public static final MapCodec<AdvanceEntityMatchTool> ADVANCE_ENTITY_MATCH_TOOL = AdvanceEntityMatchTool.CODEC;
    public static final MapCodec<AdvanceBlockMatchTool> ADVANCE_BLOCK_MATCH_TOOL = AdvanceBlockMatchTool.CODEC;
    public static final MapCodec<RecipeRandomlyFunction> RECIPE_RANDOMLY = RecipeRandomlyFunction.CODEC;

    @SubscribeEvent
    public static void register(RegisterEvent evt) {
        evt.register(Registries.LOOT_CONDITION_TYPE, helper -> {
            helper.register(AdvanceEntityMatchTool.ID, ADVANCE_ENTITY_MATCH_TOOL);
            helper.register(AdvanceBlockMatchTool.ID, ADVANCE_BLOCK_MATCH_TOOL);
        });
        evt.register(Registries.LOOT_FUNCTION_TYPE, RecipeRandomlyFunction.ID, () -> RECIPE_RANDOMLY);
    }
}
