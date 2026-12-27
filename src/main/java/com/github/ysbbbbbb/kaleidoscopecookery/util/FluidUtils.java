package com.github.ysbbbbbb.kaleidoscopecookery.util;

import net.minecraft.core.NonNullList;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidUtil;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;

public class FluidUtils {
    /**
     * 类似于 forge 提供的 FluidUtil 里的方法，但不限于玩家实体
     * <p>
     * 该方法尝试将流体从物品容器转移到流体容器里，成功返回 true，失败返回 false
     *
     * @param user    任意实体，通常是玩家，但也可以是其他生物
     * @param bucket  物品形态的容器，一般是桶，但也可以是其他模组的容器
     * @param handler 流体容器的能力接口，一般由方块实体提供
     * @param amount  要转移的流体量，单位为毫桶（mB）
     * @return 如果成功转移了流体，返回 true；如果没有转移任何流体，返回 false
     */
    public static boolean emptyItem(LivingEntity user, ItemStack bucket, ResourceHandler<FluidResource> handler, int amount) {
        return transfer(user, bucket, handler, amount, false);
    }

    /**
     * 类似于 forge 提供的 FluidUtil 里的方法，但不限于玩家实体
     * <p>
     * 该方法尝试将流体从流体容器转移到物品容器里，成功返回 true，失败返回 false
     *
     * @param user    任意实体，通常是玩家，但也可以是其他生物
     * @param bucket  物品形态的容器，一般是桶，但也可以是其他模组的容器
     * @param handler 流体容器的能力接口，一般由方块实体提供
     * @param amount  要转移的流体量，单位为毫桶（mB）
     * @return 如果成功转移了流体，返回 true；如果没有转移任何流体，返回 false
     */
    public static boolean fillItem(LivingEntity user, ItemStack bucket, ResourceHandler<FluidResource> handler, int amount) {
        return transfer(user, bucket, handler, amount, true);
    }

    private static boolean transfer(LivingEntity user, ItemStack bucket, ResourceHandler<FluidResource> handler, int amount, boolean fill) {
        // 复制一份物品，允许转移后容器的物品类型发生变化。
        var containers = new ItemStacksResourceHandler(NonNullList.of(ItemStack.EMPTY, bucket.copyWithCount(1)));
        ItemAccess container = ItemAccess.forHandlerIndexStrict(containers, 0);
        var stackFluid = container.getCapability(Capabilities.Fluid.ITEM);
        if (stackFluid == null) {
            return false;
        }
        // 只转移最先可抽取的流体，目标不接受时不尝试其它流体。
        var source = fill ? handler : stackFluid;
        var target = fill ? stackFluid : handler;
        FluidResource fluid = ResourceHandlerUtil.findExtractableResource(source, resource -> true, null);
        if (fluid == null || ResourceHandlerUtil.move(source, target, fluid::equals, amount, null) == 0) {
            return false;
        }
        // 扣除实体物品
        if (!(user instanceof Player player) || !player.isCreative()) {
            bucket.shrink(1);
        }
        // 给实体物品
        ItemUtils.getItemToLivingEntity(user, container.getResource().toStack(container.getAmount()));
        // 播放音效
        SoundEvent sound = fill ? fluid.getFluid().getPickupSound().orElse(null) : fluid.getFluid().getSound(SoundActions.BUCKET_EMPTY);
        if (sound != null) {
            user.playSound(sound);
        }
        return true;
    }

    public static boolean hasFluid(ItemStack stack) {
        return !FluidUtil.getFirstStackContained(stack).isEmpty();
    }
}
