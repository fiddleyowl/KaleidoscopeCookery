package com.github.ysbbbbbb.kaleidoscopecookery.init;

import com.github.ysbbbbbb.kaleidoscopecookery.KaleidoscopeCookery;
import com.google.common.collect.ImmutableSet;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.trading.TradeSet;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@SuppressWarnings("all")
public class ModVillager {
    public static final DeferredRegister<VillagerProfession> VILLAGER_PROFESSION = DeferredRegister.create(BuiltInRegistries.VILLAGER_PROFESSION, KaleidoscopeCookery.MOD_ID);

    public static final DeferredHolder<VillagerProfession, VillagerProfession> CHEF = VILLAGER_PROFESSION.register("chef", () -> new VillagerProfession(
            Component.translatable("entity.minecraft.villager.kaleidoscope_cookery.chef"),
            poi -> poi.is(ModPoi.STOVE.getKey()),
            poi -> poi.is(ModPoi.STOVE.getKey()),
            ImmutableSet.of(), ImmutableSet.of(), SoundEvents.VILLAGER_WORK_BUTCHER,
            Int2ObjectMap.ofEntries(
                    Int2ObjectMap.entry(1, tradeSet(1)),
                    Int2ObjectMap.entry(2, tradeSet(2)),
                    Int2ObjectMap.entry(3, tradeSet(3)),
                    Int2ObjectMap.entry(4, tradeSet(4)),
                    Int2ObjectMap.entry(5, tradeSet(5)))));

    public static ResourceKey<TradeSet> tradeSet(int level) {
        return ResourceKey.create(Registries.TRADE_SET,
                Identifier.fromNamespaceAndPath(KaleidoscopeCookery.MOD_ID, "chef/level_" + level));
    }
}
