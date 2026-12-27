package com.github.ysbbbbbb.kaleidoscopecookery.block.dispenser;

import com.github.ysbbbbbb.kaleidoscopecookery.api.blockentity.IChoppingBoard;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.NotNull;

public class ChoppingBoardDispenseBehavior extends CookeryDispenseBehavior {
    private final boolean knife;

    public ChoppingBoardDispenseBehavior(boolean knife) {
        this.knife = knife;
    }

    @Override
    public @NotNull DispenseResult execute(BlockSource source, ItemStack stack) {
        Direction facing = source.state().getValue(DispenserBlock.FACING);
        BlockPos boardPos = source.pos().relative(facing);
        BlockEntity blockEntity = source.level().getBlockEntity(boardPos);
        if (blockEntity instanceof IChoppingBoard board) {
            boolean success = knife
                    ? board.onCutItem(source.level(), null, stack)
                    : board.onPutItem(source.level(), null, stack);
            if (success) {
                if (!knife) {
                    stack.shrink(1);
                }
                return DispenseResult.success(stack);
            }
        }
        return DispenseResult.stoppingFailure();
    }

    public static void register() {
        CookeryDispenseBehavior.registerBehavior(ModItems.IRON_KITCHEN_KNIFE.get(), new ChoppingBoardDispenseBehavior(true));
        CookeryDispenseBehavior.registerBehavior(ModItems.GOLD_KITCHEN_KNIFE.get(), new ChoppingBoardDispenseBehavior(true));
        CookeryDispenseBehavior.registerBehavior(ModItems.DIAMOND_KITCHEN_KNIFE.get(), new ChoppingBoardDispenseBehavior(true));
        CookeryDispenseBehavior.registerBehavior(ModItems.NETHERITE_KITCHEN_KNIFE.get(), new ChoppingBoardDispenseBehavior(true));

        // 因为原版的 shit 设计，必须手动枚举所有能够摆放的食物
        ChoppingBoardDispenseBehavior foodBehavior = new ChoppingBoardDispenseBehavior(false);
        Item[] choppingIngredients = {
                Items.TROPICAL_FISH,
                Items.COD, Items.COOKED_COD,
                Items.SALMON, Items.COOKED_SALMON,
                Items.MUTTON, Items.COOKED_MUTTON,
                Items.BEEF, Items.COOKED_BEEF,
                Items.PORKCHOP, Items.COOKED_PORKCHOP,
                Items.CHICKEN, Items.COOKED_CHICKEN,
                Items.RABBIT, Items.COOKED_RABBIT,
                ModItems.RAW_DOUGH.get()
        };
        for (Item item : choppingIngredients) {
            CookeryDispenseBehavior.registerBehavior(item, foodBehavior);
        }
    }
}
