package com.github.ysbbbbbb.kaleidoscopecookery.block.dispenser;

import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.StockpotBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DropItemDispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import org.jetbrains.annotations.NotNull;

public class StockpotLidBehavior extends CookeryDispenseBehavior {
    @Override
    public @NotNull DispenseResult execute(BlockSource source, @NotNull ItemStack stack) {
        Direction facing = source.state().getValue(DispenserBlock.FACING);
        BlockPos potPos = source.pos().relative(facing);
        ServerLevel level = source.level();

        if (level.getBlockEntity(potPos) instanceof StockpotBlockEntity stockpot
                && stockpot.putLidByDispenser(level, stack)) {
            return DispenseResult.success(stack);
        }

        return DropItemDispenseBehavior.INSTANCE.execute(source, stack);
    }
}
