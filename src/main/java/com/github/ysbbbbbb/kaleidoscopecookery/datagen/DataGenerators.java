package com.github.ysbbbbbb.kaleidoscopecookery.datagen;

import com.github.ysbbbbbb.kaleidoscopecookery.KaleidoscopeCookery;
import com.github.ysbbbbbb.kaleidoscopecookery.datagen.model.ItemModelGenerator;
import com.github.ysbbbbbb.kaleidoscopecookery.datagen.tag.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.packs.PackType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;

@EventBusSubscriber
public class DataGenerators {
    @SubscribeEvent
    public static void gatherData(GatherDataEvent.Client event) {
        event.addProvider(TagBlock::new);
        event.addProvider((output, provider) -> new TagItem(output, provider, event.getResourceManager(PackType.SERVER_DATA)));
        event.addProvider(TagPoiType::new);
        event.addProvider(TagEntityType::new);
        event.addProvider(TagDamage::new);

        event.addProvider(DataMapGenerator::new);
        event.addProvider(GlobalLootModifier::new);
        event.addProvider(ParticleDescriptionGenerator::new);
        event.addProvider(ItemModelGenerator::new);
        event.addProvider(SoundDefinitionsGenerator::new);
    }

    @SubscribeEvent
    public static void gatherRegistries(GatherDataRegistryEntriesEvent event) {
        VillagerTradeGenerator.create(event);
        event.add(Registries.LOOT_TABLE, LootTableGenerator.create());
        event.advancement(AdvancementGenerator::new);
        event.gatherFor(KaleidoscopeCookery.MOD_ID, "minecraft").recipe(ModRecipeGenerator::new);
    }
}
