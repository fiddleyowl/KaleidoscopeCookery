package com.github.ysbbbbbb.kaleidoscopecookery.client.init;

import com.github.ysbbbbbb.kaleidoscopecookery.KaleidoscopeCookery;
import com.github.ysbbbbbb.kaleidoscopecookery.client.particle.CookingParticle;
import com.github.ysbbbbbb.kaleidoscopecookery.client.particle.StockpotParticle;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModParticles;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.particle.ParticleResources;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;

@EventBusSubscriber(modid = KaleidoscopeCookery.MOD_ID, value = Dist.CLIENT)
public class ParticleFactoryRegistry {
    @SubscribeEvent
    public static void onRegisterParticleFactory(RegisterEvent event) {
        event.register(ClientRegistries.PARTICLE_PROVIDER, ModParticles.COOKING.getId(), () ->
                ParticleResources.instantiateSpriteParticleRegistration(ModParticles.COOKING.get(), CookingParticle.Provider::new));
        event.register(ClientRegistries.PARTICLE_PROVIDER, ModParticles.STOCKPOT.getId(), () ->
                ParticleResources.instantiateSpriteParticleRegistration(ModParticles.STOCKPOT.get(), StockpotParticle.Provider::new));
    }
}
