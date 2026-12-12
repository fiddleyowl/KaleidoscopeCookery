package com.github.ysbbbbbb.kaleidoscopecookery.block.food;

import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.food.ColdCutHamSlicesBlockEntity;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModFoods.Food;
import com.github.ysbbbbbb.kaleidoscopecookery.init.registry.FoodBiteAnimateTicks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * 冷切火腿片，占地 3x3，使用自定义实体模型渲染
 */
public class ColdCutHamSlicesBlock extends FoodBiteThreeByThreeBlock implements EntityBlock {
    public ColdCutHamSlicesBlock(Properties properties, Food foodProperties, int maxBites,
                                 FoodBiteAnimateTicks.@Nullable AnimateTick animateTick) {
        super(properties, foodProperties, maxBites, animateTick);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        if (state.getValue(PART).isCenter()) {
            return new ColdCutHamSlicesBlockEntity(pos, state);
        }
        return null;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }
}
