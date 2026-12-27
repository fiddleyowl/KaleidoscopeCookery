package com.github.ysbbbbbb.kaleidoscopecookery.mixin;

import com.github.ysbbbbbb.kaleidoscopecookery.block.dispenser.CookeryDispenseBehavior;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(DispenserBlock.class)
public class DispenserBlockMixin {
    // 附属模组的汤底要等默认组件绑定后才能识别，保留物品自身的数据包行为作为回退。
    @ModifyReturnValue(method = "getDispenseMethods", at = @At("RETURN"))
    private List<DispenseBehavior> addCookeryBehaviors(List<DispenseBehavior> original, ServerLevel level, ItemStack stack) {
        if (!stack.isItemEnabled(level.enabledFeatures())) {
            return original;
        }
        return CookeryDispenseBehavior.prepend(stack.getItem(), original);
    }
}
