package com.github.ysbbbbbb.kaleidoscopecookery.item;

import com.github.ysbbbbbb.kaleidoscopecookery.init.ModBlocks;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.UseOnContext;

public class EmptyCupItem extends BlockItem {
    public EmptyCupItem(Properties properties) {
        super(ModBlocks.EMPTY_CUP.get(),
                properties.overrideDescription(ModBlocks.EMPTY_CUP.get().getDescriptionId()).stacksTo(16));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        return super.useOn(context);
    }
}
