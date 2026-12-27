package com.github.ysbbbbbb.kaleidoscopecookery.datagen;

import com.github.ysbbbbbb.kaleidoscopecookery.datagen.lootable.GiftLootTables;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModVillager;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.data.DataMapProvider;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;
import net.neoforged.neoforge.registries.datamaps.builtin.RaidHeroGift;
import net.neoforged.neoforge.registries.datamaps.builtin.VillagerCompostable;

import java.util.concurrent.CompletableFuture;

public class DataMapGenerator extends DataMapProvider {
    private final Builder<VillagerCompostable, Item> compostableBuilder;
    private final Builder<RaidHeroGift, VillagerProfession> heroGiftBuilder;

    public DataMapGenerator(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(packOutput, lookupProvider);
        this.compostableBuilder = builder(NeoForgeDataMaps.VILLAGER_COMPOSTABLES);
        this.heroGiftBuilder = builder(NeoForgeDataMaps.RAID_HERO_GIFTS);
    }

    @Override
    protected void gather(HolderLookup.Provider provider) {
        addCompostable(ModItems.TOMATO_SEED);
        addCompostable(ModItems.CHILI_SEED);
        addCompostable(ModItems.LETTUCE_SEED);
        addCompostable(ModItems.WILD_RICE_SEED);
        addCompostable(ModItems.RICE_SEED);
        addCompostable(ModItems.TEA_SEED);
        addCompostable(ModItems.FRESH_TEA_LEAVES);
        addCompostable(ModItems.DRIED_TEA_LEAVES);
        addCompostable(ModItems.TOMATO);
        addCompostable(ModItems.RED_CHILI);
        addCompostable(ModItems.GREEN_CHILI);
        addCompostable(ModItems.LETTUCE);
        addCompostable(ModItems.RICE_PANICLE);
        addCompostable(ModItems.CATERPILLAR);

        RaidHeroGift gift = new RaidHeroGift(ResourceKey.create(Registries.LOOT_TABLE, GiftLootTables.CHEF_GIFT));
        heroGiftBuilder.add(ModVillager.CHEF, gift, false);
    }

    private void addCompostable(DeferredItem<Item> item) {
        compostableBuilder.add(item, new VillagerCompostable(true), false);
    }
}
