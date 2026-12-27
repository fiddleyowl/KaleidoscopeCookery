package com.github.ysbbbbbb.kaleidoscopecookery.loot;

import com.github.ysbbbbbb.kaleidoscopecookery.KaleidoscopeCookery;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModLootModifier;
import com.google.common.collect.ImmutableSet;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.Set;

public class AdvanceEntityMatchTool implements LootItemCondition.ContextUser {
    public static final Identifier ID = Identifier.fromNamespaceAndPath(KaleidoscopeCookery.MOD_ID, "advance_entity_match_tool");
    public static final MapCodec<AdvanceEntityMatchTool> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            EquipmentSlot.CODEC.fieldOf("slot").forGetter(tool -> tool.slot),
            ItemPredicate.CODEC.fieldOf("predicate").forGetter(tool -> tool.predicate)
    ).apply(instance, AdvanceEntityMatchTool::new));

    private final EquipmentSlot slot;
    private final ItemPredicate predicate;

    public AdvanceEntityMatchTool(EquipmentSlot slot, ItemPredicate predicate) {
        this.slot = slot;
        this.predicate = predicate;
    }

    @Override
    public MapCodec<? extends LootItemCondition.ContextUser> codec() {
        return ModLootModifier.ADVANCE_ENTITY_MATCH_TOOL;
    }

    @Override
    public Set<ContextKey<?>> requiredContextParams() {
        return ImmutableSet.of(LootContextParams.ATTACKING_ENTITY);
    }

    @Override
    public void validate(ValidationContext context) {
    }

    @Override
    public boolean test(LootContext context) {
        if (context.hasParameter(LootContextParams.ATTACKING_ENTITY)) {
            Entity entity = context.getOptional(LootContextParams.ATTACKING_ENTITY);
            if (entity instanceof LivingEntity livingEntity) {
                ItemStack stack = livingEntity.getItemBySlot(this.slot);
                return this.predicate.test(stack);
            }
        }
        return false;
    }

    public static LootItemCondition.Builder toolMatches(EquipmentSlot slot, ItemPredicate builder) {
        return () -> new AdvanceEntityMatchTool(slot, builder);
    }
}
