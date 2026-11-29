package com.github.ysbbbbbb.kaleidoscopecookery.item;

import com.github.ysbbbbbb.kaleidoscopecookery.api.blockentity.ITeapot;
import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.TeapotBlockEntity;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.TeapotRecipe;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.client.fluid.FluidTintSource;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.function.Consumer;
import java.util.function.Function;

import static com.github.ysbbbbbb.kaleidoscopecookery.crafting.serializer.TeapotRecipeSerializer.EMPTY_TEA_FLUID;

public class TeapotItem extends BlockItem {
    public TeapotItem(Properties properties) {
        super(ModBlocks.TEAPOT.get(), properties.overrideDescription(ModBlocks.TEAPOT.get().getDescriptionId()).stacksTo(1));
    }

    /**
     * 获取当前茶壶倾倒出的茶叶
     */
    public static ItemStack getPourOut(ItemStack stack, Level level) {
        TypedEntityData<BlockEntityType<?>> data = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        if (data == null) {
            return ItemStack.EMPTY;
        }
        CompoundTag tag = data.copyTagWithoutId();

        // 先判断状态
        int status = tag.getIntOr(TeapotBlockEntity.STATUS, ITeapot.PUT_INGREDIENT);
        if (status != ITeapot.FINISHED) {
            return ItemStack.EMPTY;
        }

        // 还有茶水剩余么
        ValueInput input = TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), tag);
        return input.read(TeapotBlockEntity.RESULT, ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
    }

    /**
     * 执行倾倒，此时会扣除一数量成品
     */
    public static void pourOut(ItemStack stack, Level level) {
        TypedEntityData<BlockEntityType<?>> data = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        if (data == null) {
            return;
        }
        CompoundTag tag = data.copyTagWithoutId();

        int status = tag.getIntOr(TeapotBlockEntity.STATUS, ITeapot.PUT_INGREDIENT);
        if (status != ITeapot.FINISHED) {
            return;
        }

        ValueInput input = TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), tag);
        ItemStack result = input.read(TeapotBlockEntity.RESULT, ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
        if (result.isEmpty()) {
            return;
        }

        result.shrink(1);
        // 如果倒完了，直接重置所有内容
        if (result.isEmpty()) {
            stack.remove(DataComponents.BLOCK_ENTITY_DATA);
            return;
        }

        // 否则只更新数量
        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, level.registryAccess());
        output.store(tag);
        output.store(TeapotBlockEntity.RESULT, ItemStack.OPTIONAL_CODEC, result);
        BlockItem.setBlockEntityData(stack, ModBlocks.TEAPOT_BE.get(), output);
    }

    public static boolean fillFluid(ItemStack stack, Fluid fluid, LivingEntity user) {
        TypedEntityData<BlockEntityType<?>> data = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        CompoundTag tag = data == null ? new CompoundTag() : data.copyTagWithoutId();
        // 先判断状态
        int status = tag.getIntOr(TeapotBlockEntity.STATUS, ITeapot.PUT_INGREDIENT);
        if (status != ITeapot.PUT_INGREDIENT) {
            return false;
        }
        // 再判断是否存在流体
        String fluidId = StringUtils.defaultIfBlank(tag.getStringOr(TeapotBlockEntity.TEA_FLUID_ID, ""), EMPTY_TEA_FLUID.toString());
        if (!fluidId.equals(EMPTY_TEA_FLUID.toString())) {
            return false;
        }
        // 执行流体添加
        Identifier key = BuiltInRegistries.FLUID.getKey((fluid));
        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, user.registryAccess());
        output.store(tag);
        output.putString(TeapotBlockEntity.TEA_FLUID_ID, key.toString());
        BlockItem.setBlockEntityData(stack, ModBlocks.TEAPOT_BE.get(), output);

        SoundEvent sound = fluid.getFluidType().getSound(user, SoundActions.BUCKET_FILL);
        if (sound != null) {
            user.playSound(sound);
        }
        return true;
    }

    public static void clearAll(ItemStack stack, Player player) {
        stack.remove(DataComponents.BLOCK_ENTITY_DATA);
        player.playSound(SoundEvents.BUCKET_EMPTY, 1.0F, 1.0F);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        // 潜行时只放置方块
        if (player == null || player.isSecondaryUseActive()) {
            return super.useOn(context);
        }
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        TypedEntityData<BlockEntityType<?>> data = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        if (data == null) {
            return InteractionResult.PASS;
        }
        CompoundTag tag = data.copyTagWithoutId();
        Level level = player.level();

        // 先判断状态
        int status = tag.getIntOr(TeapotBlockEntity.STATUS, ITeapot.PUT_INGREDIENT);
        if (status == ITeapot.FINISHED) {
            pourOut(stack, level);
        } else if (status == ITeapot.PUT_INGREDIENT) {
            String fluidId = StringUtils.defaultIfBlank(tag.getStringOr(TeapotBlockEntity.TEA_FLUID_ID, ""), EMPTY_TEA_FLUID.toString());
            if (!"minecraft:lava".equals(fluidId)) {
                // 仅岩浆能烫伤生物
                return InteractionResult.PASS;
            }
            // 概率消耗
            if (player.getRandom().nextFloat() < 0.3F) {
                clearAll(stack, player);
            }
        }


        RandomSource random = level.getRandom();
        target.hurt(level.damageSources().inFire(), 3);

        double x = target.getX();
        double y = target.getY() + target.getEyeHeight() + 0.25;
        double z = target.getZ();

        player.playSound(SoundEvents.FIRE_EXTINGUISH, 1.0F, 1.0F);

        for (int i = 0; i < 10; i++) {
            level.addParticle(ParticleTypes.LAVA,
                    x + random.nextDouble() / 3 * (random.nextBoolean() ? 1 : -1),
                    y + random.nextDouble() / 3,
                    z + random.nextDouble() / 3 * (random.nextBoolean() ? 1 : -1),
                    0.3, 0.1, 0.3);
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack itemInHand = player.getItemInHand(hand);

        // 如果已经有流体了，返回
        TypedEntityData<BlockEntityType<?>> data = itemInHand.get(DataComponents.BLOCK_ENTITY_DATA);
        if (data != null) {
            CompoundTag tag = data.copyTagWithoutId();
            String fluidId = StringUtils.defaultIfBlank(tag.getStringOr(TeapotBlockEntity.TEA_FLUID_ID, ""), EMPTY_TEA_FLUID.toString());
            if (!fluidId.equals(EMPTY_TEA_FLUID.toString())) {
                return InteractionResult.FAIL;
            }
        }

        BlockHitResult hitResult = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        if (hitResult.getType() == HitResult.Type.MISS) {
            return InteractionResult.PASS;
        }
        if (hitResult.getType() != HitResult.Type.BLOCK) {
            return InteractionResult.PASS;
        }

        BlockPos pos = hitResult.getBlockPos();
        Direction direction = hitResult.getDirection();
        BlockPos relative = pos.relative(direction);

        // 权限检查
        if (!level.mayInteract(player, pos) || !player.mayUseItemAt(relative, direction, itemInHand)) {
            return InteractionResult.FAIL;
        }

        BlockState blockState = level.getBlockState(pos);
        // 必须是可以用桶取流体的方块
        if (!(blockState.getBlock() instanceof BucketPickup bucketpickup)) {
            return InteractionResult.FAIL;
        }

        // 执行取流体操作
        ItemStack pickup = bucketpickup.pickupBlock(player, level, pos, blockState);
        if (pickup.isEmpty()) {
            return InteractionResult.FAIL;
        }

        var capability = ItemAccess.forStack(pickup).oneByOne().getCapability(Capabilities.Fluid.ITEM);
        if (capability == null || capability.size() == 0) {
            return InteractionResult.FAIL;
        }
        Fluid fluid = capability.getResource(0).getFluid();
        boolean result = fillFluid(itemInHand, fluid, player);
        if (result) {
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.FAIL;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        // 两种情况显示进度条
        // 1 准备阶段，装了流体
        // 2 完成阶段，有产物
        TypedEntityData<BlockEntityType<?>> data = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        if (data == null) {
            return false;
        }
        CompoundTag tag = data.copyTagWithoutId();

        int status = tag.getIntOr(TeapotBlockEntity.STATUS, ITeapot.PUT_INGREDIENT);

        if (status == ITeapot.PUT_INGREDIENT) {
            String fluidId = StringUtils.defaultIfBlank(tag.getStringOr(TeapotBlockEntity.TEA_FLUID_ID, ""), EMPTY_TEA_FLUID.toString());
            return !fluidId.equals(EMPTY_TEA_FLUID.toString());
        }

        return status == ITeapot.FINISHED;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public int getBarColor(ItemStack stack) {
        TypedEntityData<BlockEntityType<?>> data = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        if (data == null) {
            return 0x9df7ff;
        }
        CompoundTag tag = data.copyTagWithoutId();
        int status = tag.getIntOr(TeapotBlockEntity.STATUS, ITeapot.PUT_INGREDIENT);
        if (status == ITeapot.PUT_INGREDIENT) {
            String fluidId = StringUtils.defaultIfBlank(tag.getStringOr(TeapotBlockEntity.TEA_FLUID_ID, ""), EMPTY_TEA_FLUID.toString());
            if (fluidId.equals(EMPTY_TEA_FLUID.toString())) {
                return 0x9df7ff;
            }
            Fluid fluid = BuiltInRegistries.FLUID.getValue(Identifier.parse(fluidId));
            // 熔岩特殊
            if (fluid.equals(Fluids.LAVA)) {
                return 0xfba800;
            }
            FluidState fluidState = fluid.defaultFluidState();
            FluidModel model = Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(fluidState);
            FluidTintSource tintSource = model.fluidTintSource();
            if (tintSource == null) {
                return 0xFFFFFFFF;
            }
            return tintSource.color(fluidState);
        }
        return 0x9df7ff;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        TypedEntityData<BlockEntityType<?>> data = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        if (data == null) {
            return 0;
        }
        CompoundTag tag = data.copyTagWithoutId();

        int status = tag.getIntOr(TeapotBlockEntity.STATUS, ITeapot.PUT_INGREDIENT);

        if (status == ITeapot.PUT_INGREDIENT) {
            String fluidId = StringUtils.defaultIfBlank(tag.getStringOr(TeapotBlockEntity.TEA_FLUID_ID, ""), EMPTY_TEA_FLUID.toString());
            if (fluidId.equals(EMPTY_TEA_FLUID.toString())) {
                return 0;
            }
            return 13;
        }

        if (status == ITeapot.FINISHED) {
            int count = tag.getCompoundOrEmpty(TeapotBlockEntity.RESULT).getIntOr("count", 0);
            if (count <= 0) {
                return 0;
            }
            // 进度条长度根据剩余产物数量占总量的比例来计算，满了是13格
            return Math.round(13.0F * count / TeapotRecipe.OUTPUT_COUNT);
        }

        return 0;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag pFlag) {
        // 如果是成品阶段，那么显示成品信息
        TypedEntityData<BlockEntityType<?>> data = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        if (data == null) {
            return;
        }
        CompoundTag tag = data.copyTagWithoutId();

        int status = tag.getIntOr(TeapotBlockEntity.STATUS, ITeapot.PUT_INGREDIENT);
        if (status == ITeapot.PUT_INGREDIENT) {
            String fluidId = StringUtils.defaultIfBlank(tag.getStringOr(TeapotBlockEntity.TEA_FLUID_ID, ""), EMPTY_TEA_FLUID.toString());
            if (fluidId.equals(EMPTY_TEA_FLUID.toString())) {
                return;
            }
            Identifier key = Identifier.parse(fluidId);
            Fluid fluid = BuiltInRegistries.FLUID.getValue(key);
            tooltip.accept(Component.translatable(fluid.getFluidType().getDescriptionId()).withStyle(ChatFormatting.GRAY));
        }

        ClientLevel level = Minecraft.getInstance().level;
        if (status == ITeapot.FINISHED && level != null) {
            ValueInput input = TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), tag);
            ItemStack result = input.read(TeapotBlockEntity.RESULT, ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
            if (result.isEmpty()) {
                return;
            }
            Component resultComponent = ComponentUtils.formatList(Arrays.asList(
                    result.getHoverName(),
                    Component.literal("x%d".formatted(result.getCount()))
            ), CommonComponents.space(), Function.identity()).withStyle(ChatFormatting.GRAY);
            tooltip.accept(resultComponent);
        }
    }
}
