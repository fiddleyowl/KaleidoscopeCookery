package com.github.ysbbbbbb.kaleidoscopecookery.block.dispenser;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.world.item.Item;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

public abstract class CookeryDispenseBehavior implements DispenseBehavior {
    private static final Map<Item, List<DispenseBehavior>> BEHAVIORS = new IdentityHashMap<>();

    public static void registerBehavior(Item item, CookeryDispenseBehavior behavior) {
        // 后注册的汤底、容器优先尝试，失败后仍能调用同一物品先前的行为。
        BEHAVIORS.computeIfAbsent(item, key -> new ArrayList<>()).addFirst(behavior);
    }

    public static List<DispenseBehavior> prepend(Item item, List<DispenseBehavior> original) {
        List<DispenseBehavior> behaviors = BEHAVIORS.get(item);
        if (behaviors == null) {
            return original;
        }
        List<DispenseBehavior> result = new ArrayList<>(behaviors.size() + original.size());
        result.addAll(behaviors);
        result.addAll(original);
        return result;
    }

    @Override
    public MapCodec<? extends DispenseBehavior> codec() {
        // 仅在发射时加入行为列表，不写入物品组件或数据包。
        return MapCodec.unit(this);
    }
}
