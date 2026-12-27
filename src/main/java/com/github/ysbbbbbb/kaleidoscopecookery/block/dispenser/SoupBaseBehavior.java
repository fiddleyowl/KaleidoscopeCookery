package com.github.ysbbbbbb.kaleidoscopecookery.block.dispenser;

import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.StockpotBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import org.jetbrains.annotations.NotNull;

public class SoupBaseBehavior extends CookeryDispenseBehavior {
    @Override
    public @NotNull DispenseResult execute(BlockSource source, @NotNull ItemStack stack) {
        Direction facing = source.state().getValue(DispenserBlock.FACING);
        BlockPos potPos = source.pos().relative(facing);
        ServerLevel level = source.level();

        if (!(level.getBlockEntity(potPos) instanceof StockpotBlockEntity stockpot)) {
            return DispenseResult.failure();
        }

        ItemStack returnContainer = stockpot.addSoupBaseByDispenser(level, stack);
        if (returnContainer == null) {
            return DispenseResult.failure();
        }
        if (returnContainer.isEmpty()) {
            stack.shrink(1);
            return DispenseResult.success(stack);
        }
        return DispenseBehavior.consumeWithRemainder(source, stack, returnContainer.copy());
    }
}
