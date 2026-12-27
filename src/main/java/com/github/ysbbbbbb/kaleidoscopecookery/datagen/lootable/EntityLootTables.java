package com.github.ysbbbbbb.kaleidoscopecookery.datagen.lootable;

import com.github.ysbbbbbb.kaleidoscopecookery.KaleidoscopeCookery;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems;
import com.github.ysbbbbbb.kaleidoscopecookery.init.tag.TagMod;
import com.github.ysbbbbbb.kaleidoscopecookery.loot.AdvanceEntityMatchTool;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.EnchantedCountIncreaseFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

public record EntityLootTables(LootTableSubProvider.Context output) implements LootTableSubProvider {
    @Override
    public void run() {
        // 厨具刀杀猪掉油
        ItemPredicate hasKnife = ItemPredicate.Builder.item().of(output.lookup(Registries.ITEM), TagMod.KITCHEN_KNIFE).build();
        LootItemCondition.Builder toolMatches = AdvanceEntityMatchTool.toolMatches(EquipmentSlot.MAINHAND, hasKnife);
        var count = SetItemCountFunction.setCount(ContextIntProviders.between(1, 2));
        var looting = EnchantedCountIncreaseFunction.lootingMultiplier(output.lookup(Registries.ENCHANTMENT), ContextFloatProviders.between(0.0F, 1.0F));
        var oil = LootItem.lootTableItem(ModItems.OIL.get()).apply(count).apply(looting);

        LootTable.Builder lessOil = LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).add(oil).when(toolMatches));
        LootTable.Builder moreOil = LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(2)).add(oil).when(toolMatches));

        output.accept(modLoc("pig"), lessOil);
        output.accept(modLoc("zombified_piglin"), lessOil);
        output.accept(modLoc("piglin"), moreOil);
        output.accept(modLoc("piglin_brute"), moreOil);
        output.accept(modLoc("hoglin"), moreOil);
        output.accept(modLoc("zoglin"), moreOil);
    }

    public ResourceKey<LootTable> modLoc(String name) {
        return ResourceKey.create(Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath(KaleidoscopeCookery.MOD_ID, name));
    }
}
