package com.github.ysbbbbbb.kaleidoscopecookery.block.dispenser;

import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.PotBlockEntity;
import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.StockpotBlockEntity;
import com.github.ysbbbbbb.kaleidoscopecookery.init.tag.TagMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jetbrains.annotations.NotNull;

public class TakeoutBehavior extends CookeryDispenseBehavior {
    @Override
    public @NotNull DispenseResult execute(BlockSource source, @NotNull ItemStack stack) {
        Direction facing = source.state().getValue(DispenserBlock.FACING);
        BlockPos potPos = source.pos().relative(facing);

        ServerLevel level = source.level();
        BlockEntity blockEntity = level.getBlockEntity(potPos);

        ItemStack product;
        if (blockEntity instanceof StockpotBlockEntity stockpot) {
            product = stockpot.takeOutProductByDispenser(level, stack);
        } else if (blockEntity instanceof PotBlockEntity pot) {
            product = pot.takeOutProductByDispenser(level, stack);
            if (product.isEmpty() && stack.is(TagMod.KITCHEN_SHOVEL)) {
                return DispenseResult.stoppingFailure();
            }
        } else {
            return DispenseResult.failure();
        }

        if (product.isEmpty()) {
            return DispenseResult.failure();
        }

        BlockPos targetPos = potPos.relative(facing);
        var handler = level.getCapability(Capabilities.Item.BLOCK, targetPos, facing.getOpposite());
        int inserted = ResourceHandlerUtil.insertStacking(handler, ItemResource.of(product), product.getCount(), null);
        ItemStack remaining = product.copyWithCount(product.getCount() - inserted);
        if (!remaining.isEmpty()) {
            Block.popResource(level, targetPos, remaining);
        }
        return DispenseResult.success(stack);
    }

    @Override
    public void playAnimation(BlockSource source, Direction facing) {
        // 锅铲未取到菜时只播放失败音效，烟雾留到成功时播放。
    }

    @Override
    public void playSuccessSound(BlockSource source) {
        super.playSuccessSound(source);
        super.playAnimation(source, source.state().getValue(DispenserBlock.FACING));
    }
}
