package com.github.ysbbbbbb.kaleidoscopecookery.datagen;


import com.github.ysbbbbbb.kaleidoscopecookery.KaleidoscopeCookery;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.data.GlobalLootModifierProvider;
import net.neoforged.neoforge.common.loot.AddTableLootModifier;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootTableIdCondition;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public class GlobalLootModifier extends GlobalLootModifierProvider {
    public GlobalLootModifier(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    public void start() {
        addEntityLootModifier("pig", EntityTypes.PIG);
        addEntityLootModifier("zombified_piglin", EntityTypes.ZOMBIFIED_PIGLIN);
        addEntityLootModifier("piglin", EntityTypes.PIGLIN);
        addEntityLootModifier("piglin_brute", EntityTypes.PIGLIN_BRUTE);
        addEntityLootModifier("hoglin", EntityTypes.HOGLIN);
        addEntityLootModifier("zoglin", EntityTypes.ZOGLIN);
        addEntityLootModifier("donkey", EntityTypes.DONKEY);

        addBlockLootModifier("straw_hat_seed_drop", Blocks.SHORT_GRASS);
    }

    private void addEntityLootModifier(String name, EntityType<?> type) {
        LootItemCondition condition = LootTableIdCondition.builder(type.getDefaultLootTable().orElseThrow().identifier()).build();
        var conditions = Optional.of(Holder.direct(condition));
        this.add(name, new AddTableLootModifier(conditions, IGlobalLootModifier.DEFAULT_PRIORITY, modLoc(name)));
    }

    private void addBlockLootModifier(String name, Block block) {
        LootItemCondition condition = LootTableIdCondition.builder(block.getLootTable().orElseThrow().identifier()).build();
        var conditions = Optional.of(Holder.direct(condition));
        this.add(name, new AddTableLootModifier(conditions, IGlobalLootModifier.DEFAULT_PRIORITY, modLoc(name)));
    }

    public ResourceKey<LootTable> modLoc(String name) {
        return ResourceKey.create(Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath(KaleidoscopeCookery.MOD_ID, name));
    }
}
