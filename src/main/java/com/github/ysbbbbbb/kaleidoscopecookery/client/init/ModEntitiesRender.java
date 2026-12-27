package com.github.ysbbbbbb.kaleidoscopecookery.client.init;

import com.github.ysbbbbbb.kaleidoscopecookery.client.model.*;
import com.github.ysbbbbbb.kaleidoscopecookery.client.model.banner.LeftBannerModel;
import com.github.ysbbbbbb.kaleidoscopecookery.client.model.banner.NormalBannerModel;
import com.github.ysbbbbbb.kaleidoscopecookery.client.model.banner.PatternModel;
import com.github.ysbbbbbb.kaleidoscopecookery.client.render.entity.ScarecrowRender;
import com.github.ysbbbbbb.kaleidoscopecookery.client.render.entity.SitRenderer;
import com.github.ysbbbbbb.kaleidoscopecookery.entity.ScarecrowEntity;
import com.github.ysbbbbbb.kaleidoscopecookery.entity.SitEntity;
import com.github.ysbbbbbb.kaleidoscopecookery.entity.ThrowableBaoziEntity;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

@EventBusSubscriber(value = Dist.CLIENT)
public class ModEntitiesRender {
    @SubscribeEvent
    public static void onEntityRenderers(RegisterEvent event) {
        if (!event.getRegistryKey().equals(ClientRegistries.ENTITY_RENDERER)) {
            return;
        }
        register(event, SitEntity.TYPE, SitRenderer::new);
        register(event, ScarecrowEntity.TYPE, ScarecrowRender::new);
        register(event, ThrowableBaoziEntity.TYPE, ThrownItemRenderer::new);
    }

    private static <T extends Entity> void register(RegisterEvent event, EntityType<T> type, EntityRendererProvider<T> provider) {
        event.register(ClientRegistries.ENTITY_RENDERER, BuiltInRegistries.ENTITY_TYPE.getKey(type), () -> provider);
    }

    @SubscribeEvent
    public static void onRegisterLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ScarecrowModel.LAYER_LOCATION, ScarecrowModel::createBodyLayer);
        event.registerLayerDefinition(StrawHatModel.LAYER_LOCATION, StrawHatModel::createBodyLayer);
        event.registerLayerDefinition(MillstoneModel.LAYER_LOCATION, MillstoneModel::createBodyLayer);
        event.registerLayerDefinition(ColdCutHamSlicesModel.LAYER_LOCATION, ColdCutHamSlicesModel::createBodyLayer);
        event.registerLayerDefinition(TeapotModel.LAYER_LOCATION, TeapotModel::createBodyLayer);
        event.registerLayerDefinition(TrashCanModel.LAYER_LOCATION, TrashCanModel::createBodyLayer);
        event.registerLayerDefinition(NormalBannerModel.LAYER_LOCATION, NormalBannerModel::createBodyLayer);
        event.registerLayerDefinition(LeftBannerModel.LAYER_LOCATION, LeftBannerModel::createBodyLayer);
        event.registerLayerDefinition(PatternModel.LAYER_LOCATION, PatternModel::createBodyLayer);
        event.registerLayerDefinition(RedLanternModel.LAYER_LOCATION, RedLanternModel::createBodyLayer);
    }
}
