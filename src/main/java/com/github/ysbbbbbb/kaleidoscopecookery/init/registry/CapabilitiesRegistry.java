package com.github.ysbbbbbb.kaleidoscopecookery.init.registry;

import com.github.ysbbbbbb.kaleidoscopecookery.KaleidoscopeCookery;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModBlocks;
import net.minecraft.core.Direction;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.item.WorldlyContainerWrapper;

@EventBusSubscriber(modid = KaleidoscopeCookery.MOD_ID)
public class CapabilitiesRegistry {
    @SubscribeEvent
    public static void registerGenericItemHandlers(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlocks.POT_BE.get(), (b, side) -> b.getInputResourceHandler());
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlocks.STOCKPOT_BE.get(), (b, side) -> b.getInputResourceHandler());
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlocks.FRUIT_BASKET_BE.get(), (b, side) -> b.getItemResourceHandler());
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlocks.OIL_POT_BE.get(), (b, side) -> b.getItemResourceHandler());
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlocks.TEAPOT_BE.get(), (b, side) -> b.getInputResourceHandler());
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlocks.KITCHEN_SHELF_BE.get(), (b, side) -> b.getItemResourceHandler());
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlocks.MILLSTONE_BE.get(),
                (b, side) -> side == Direction.UP ? b.getInputResourceHandler() : null);
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlocks.BAMBOO_TRAY_BE.get(),
                (b, side) -> side == null ? null : new WorldlyContainerWrapper(b, side));
    }
}
