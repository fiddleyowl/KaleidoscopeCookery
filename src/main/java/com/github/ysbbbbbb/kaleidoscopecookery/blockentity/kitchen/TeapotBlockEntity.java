package com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen;

import com.github.ysbbbbbb.kaleidoscopecookery.api.blockentity.ITeapot;
import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.BaseBlockEntity;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.container.TeapotInput;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.TeapotRecipe;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.serializer.TeapotRecipeSerializer;
import com.github.ysbbbbbb.kaleidoscopecookery.init.*;
import com.github.ysbbbbbb.kaleidoscopecookery.init.registry.TeacupRegistry;
import com.github.ysbbbbbb.kaleidoscopecookery.init.tag.TagMod;
import com.github.ysbbbbbb.kaleidoscopecookery.inventory.itemhandler.TeapotInputHandler;
import com.github.ysbbbbbb.kaleidoscopecookery.util.ItemUtils;
import com.google.common.collect.Lists;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.SoundAction;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStackResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import java.util.List;
import java.util.Optional;

public class TeapotBlockEntity extends BaseBlockEntity implements ITeapot {
    /**
     * 前十秒可以取回原料，超过此时间，则无法取回，同时进入 PROCESSING 状态
     */
    public static final int INGREDIENT_TIME = 200;

    public static final String TEA_FLUID_ID = "TeaFluidId";
    public static final String RESULT = "Result";
    public static final String STATUS = "Status";

    private static final String INPUT = "Input";
    private static final String CURRENT_TICK = "CurrentTick";

    private final RecipeManager.CachedCheck<TeapotInput, TeapotRecipe> quickCheck = RecipeManager.createCheck(ModRecipes.TEAPOT_RECIPE);

    private ItemStack input = ItemStack.EMPTY;
    private Identifier teaFluidId = TeapotRecipeSerializer.EMPTY_TEA_FLUID;
    private ItemStack result = ItemStack.EMPTY;

    private int status = PUT_INGREDIENT;
    private int currentTick = -1;
    private final IItemHandler inputHandler = new TeapotInputHandler(this);
    private final ItemStackResourceHandler inputResources = new ItemStackResourceHandler() {
        @Override
        protected ItemStack getStack() {
            return input;
        }

        @Override
        protected void setStack(ItemStack stack) {
            input = stack;
        }

        @Override
        protected boolean isValid(ItemResource resource) {
            return canInsertIngredient(resource.toStack());
        }

        @Override
        protected int getCapacity(ItemResource resource) {
            return 1;
        }

        @Override
        public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
            return 0;
        }

        @Override
        protected void onRootCommit(ItemStack original) {
            onIngredientInserted();
        }
    };

    public AnimationState boilingState = new AnimationState();

    public TeapotBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.TEAPOT_BE.get(), pos, state);
    }

    public void tick(Level level) {
        // 如果现在处于 PUT_INGREDIENT 阶段
        if (status == ITeapot.PUT_INGREDIENT) {
            // 每 23 tick 检查一次
            long offset = level.getGameTime() + worldPosition.hashCode();
            if (Math.floorMod(offset, 23) == 0) {
                // 茶壶为空
                if (teaFluidId.equals(TeapotRecipeSerializer.EMPTY_TEA_FLUID)) {
                    return;
                }
                // 没有热源，啥进度也不进行
                if (!hasHeatSource(level)) {
                    return;
                }

                // 此时播放音效和粒子
                this.onProcessingEffects(level);

                // 输入原料是空的
                if (input.isEmpty()) {
                    return;
                }
                // 材料放入冷却阶段
                if (this.currentTick > 0) {
                    this.currentTick = Math.max(-1, this.currentTick - 23);
                    this.refresh();
                    return;
                }
                // 时间到，开始进入 PROCESSING 状态
                // 开始煮茶时由服务端查询配方，客户端通过方块实体同步读取结果。
                if (!(level instanceof ServerLevel serverLevel)) {
                    return;
                }
                TeapotInput container = new TeapotInput(this.input, this.teaFluidId);
                Optional<RecipeHolder<TeapotRecipe>> recipeOpt = this.quickCheck.getRecipeFor(container, serverLevel);
                if (recipeOpt.isPresent()) {
                    TeapotRecipe teapotRecipe = recipeOpt.get().value();
                    this.result = teapotRecipe.assemble(container);
                    this.currentTick = teapotRecipe.time();
                    this.status = PROCESSING;
                    this.refresh();
                    return;
                }
                // 错误配方仍会完成烹饪，但只产出四杯谜之茶。
                this.result = new ItemStack(TeacupRegistry.getItem(TeacupRegistry.MYSTERY_TEA), 4);
                this.currentTick = TeapotRecipeSerializer.DEFAULT_TIME;
                this.status = PROCESSING;
                this.refresh();
            }
            return;
        }

        // 如果处于 PROCESSING 阶段，只需要检查热源并计数即可
        if (status == PROCESSING) {
            // 每 23 tick 检查一次
            long offset = level.getGameTime() + worldPosition.hashCode();
            if (Math.floorMod(offset, 23) == 0) {
                if (!hasHeatSource(level)) {
                    return;
                }

                // 此时播放音效和粒子
                this.onProcessingEffects(level);

                if (currentTick > 0) {
                    this.currentTick = Math.max(-1, this.currentTick - 23);
                    this.refresh();
                    return;
                }
                this.status = FINISHED;
                this.currentTick = -1;
                this.refresh();
            }
        }

        // 完成状态
        if (status == FINISHED) {
            // 每 11 tick 检查一次
            long offset = level.getGameTime() + worldPosition.hashCode();
            if (Math.floorMod(offset, 11) == 0) {
                // 没有热源，停止播放沸腾动画
                if (!hasHeatSource(level)) {
                    this.boilingState.stop();
                    this.onFinishEffects(level);
                } else {
                    this.boilingState.start((int) level.getGameTime());
                    this.onBoilingEffects(level);
                }
            }
        }
    }

    @Override
    public boolean hasHeatSource(Level level) {
        BlockState belowState = level.getBlockState(worldPosition.below());
        if (belowState.hasProperty(BlockStateProperties.LIT)) {
            return belowState.getValue(BlockStateProperties.LIT);
        }
        return belowState.is(TagMod.HEAT_SOURCE_BLOCKS_WITHOUT_LIT);
    }

    @Override
    public boolean addTeaFluid(Level level, LivingEntity user, ItemStack itemStack) {
        // 当前状态正确
        if (this.status != PUT_INGREDIENT) {
            this.sendActionBarMessage(user, "tooltip.kaleidoscope_cookery.teapot.add_tea_fluid.state_incorrect", this.getStatusText());
            return false;
        }

        // 手持物品必须拥有流体能力
        ItemAccess container = fluidContainerAccess(itemStack);
        var cap = container.getCapability(Capabilities.Fluid.ITEM);
        if (cap == null) {
            return false;
        }

        // 流体已满
        if (!this.teaFluidId.equals(TeapotRecipeSerializer.EMPTY_TEA_FLUID)) {
            this.sendActionBarMessage(user, "tooltip.kaleidoscope_cookery.teapot.add_tea_fluid.has_fluid");
            return false;
        }

        // 仍以第一格流体为准，最多转移 1000 mB。
        if (cap.size() == 0 || cap.getAmountAsLong(0) < FluidType.BUCKET_VOLUME) {
            this.sendActionBarMessage(user, "tooltip.kaleidoscope_cookery.teapot.add_tea_fluid.fluid_not_enough");
            return false;
        }

        FluidResource fluid = cap.getResource(0);
        int amount;
        try (Transaction transaction = Transaction.openRoot()) {
            if (!canDrainFirstFluid(cap, fluid, transaction)) {
                return false;
            }
            amount = cap.extract(fluid, FluidType.BUCKET_VOLUME, transaction);
            if (amount == 0) {
                return false;
            }
            transaction.commit();
        }

        returnFluidContainer(user, itemStack, container, fluid, amount, SoundActions.BUCKET_EMPTY);
        this.teaFluidId = BuiltInRegistries.FLUID.getKey(fluid.getFluid());
        this.refresh();
        return true;
    }

    @Override
    public boolean removeTeaFluid(Level level, LivingEntity user, ItemStack itemStack) {
        if (this.status != PUT_INGREDIENT || this.teaFluidId.equals(TeapotRecipeSerializer.EMPTY_TEA_FLUID) || !this.input.isEmpty()) {
            this.sendActionBarMessage(user, "tooltip.kaleidoscope_cookery.teapot.take_tea_fluid.blocked");
            return false;
        }

        ItemAccess container = fluidContainerAccess(itemStack);
        var cap = container.getCapability(Capabilities.Fluid.ITEM);
        if (cap == null) {
            return false;
        }

        Fluid fluid = BuiltInRegistries.FLUID.getValue(this.teaFluidId);
        if (fluid == Fluids.EMPTY) {
            return false;
        }

        FluidResource resource = FluidResource.of(fluid);
        int amount;
        try (Transaction transaction = Transaction.openRoot()) {
            amount = cap.insert(resource, FluidType.BUCKET_VOLUME, transaction);
            if (amount == 0) {
                return false;
            }
            transaction.commit();
        }

        returnFluidContainer(user, itemStack, container, resource, amount, SoundActions.BUCKET_FILL);
        this.teaFluidId = TeapotRecipeSerializer.EMPTY_TEA_FLUID;
        this.currentTick = -1;
        this.refresh();
        return true;
    }

    private static boolean canDrainFirstFluid(ResourceHandler<FluidResource> handler, FluidResource expected,
                                              TransactionContext transaction) {
        // 按一桶试扣，判断哪种流体会先流出，容器无需一次排空。
        try (Transaction simulation = Transaction.open(transaction)) {
            for (int tank = 0; tank < handler.size(); tank++) {
                FluidResource fluid = handler.getResource(tank);
                if (!fluid.isEmpty() && handler.extract(tank, fluid, FluidType.BUCKET_VOLUME, simulation) > 0) {
                    return fluid.equals(expected);
                }
            }
        }
        return false;
    }

    private static ItemAccess fluidContainerAccess(ItemStack stack) {
        // 流体转移可能替换物品类型，先在独立槽位中处理一个容器。
        var containers = new ItemStacksResourceHandler(NonNullList.of(ItemStack.EMPTY, stack.copyWithCount(1)));
        return ItemAccess.forHandlerIndexStrict(containers, 0);
    }

    private static void returnFluidContainer(LivingEntity user, ItemStack stack, ItemAccess container,
                                             FluidResource fluid, int amount, SoundAction soundAction) {
        if (!(user instanceof Player player) || !player.isCreative()) {
            stack.shrink(1);
        }
        ItemUtils.getItemToLivingEntity(user, container.getResource().toStack(container.getAmount()));
        SoundEvent sound = fluid.getFluid().getFluidType().getSound(fluid.toStack(amount), soundAction);
        if (sound != null) {
            user.playSound(sound);
        }
    }

    @Override
    public boolean addIngredient(Level level, LivingEntity user, ItemStack itemStack) {
        if (this.status != PUT_INGREDIENT) {
            this.sendActionBarMessage(user, "tooltip.kaleidoscope_cookery.teapot.add_ingredient.state_incorrect", this.getStatusText());
            return false;
        }

        // 茶壶没有流体
        if (this.teaFluidId.equals(TeapotRecipeSerializer.EMPTY_TEA_FLUID)) {
            this.sendActionBarMessage(user, "tooltip.kaleidoscope_cookery.teapot.add_ingredient.no_fluid");
            return false;
        }

        // 里面有物品，失败
        if (!this.input.isEmpty()) {
            this.sendActionBarMessage(user, "tooltip.kaleidoscope_cookery.teapot.add_ingredient.has_ingredient");
            return false;
        }

        if (itemStack.isEmpty()) {
            return false;
        }

        this.input = itemStack.copyWithCount(1);
        this.currentTick = INGREDIENT_TIME;
        this.refresh();

        itemStack.shrink(1);
        return true;
    }

    @Override
    public boolean removeIngredient(Level level, LivingEntity user) {
        if (status != PUT_INGREDIENT) {
            return false;
        }

        if (this.input.isEmpty()) {
            return false;
        }

        ItemUtils.getItemToLivingEntity(user, this.input.copyAndClear());
        this.refresh();
        return true;
    }

    @Override
    public boolean takeTeapot(Level level, LivingEntity user) {
        // 物品发放和方块移除必须由服务端执行，避免状态同步延迟造成客户端复制物品。
        if (level.isClientSide()) {
            return status != PROCESSING;
        }

        if (status == PROCESSING) {
            this.sendActionBarMessage(user, "tooltip.kaleidoscope_cookery.teapot.take_teapot.state_incorrect");
            return false;
        }

        for (ItemStack drop : getDrops()) {
            ItemUtils.getItemToLivingEntity(user, drop);
        }

        level.playSound(null, worldPosition, SoundEvents.LANTERN.breakSound().orElseThrow().value(), SoundSource.BLOCKS, 0.6f,
                0.8f + level.getRandom().nextFloat() * 0.2F);
        level.setBlock(worldPosition, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);

        return true;
    }

    /**
     * 茶壶变成物品时执行的逻辑
     */
    public List<ItemStack> getDrops() {
        List<ItemStack> drops = Lists.newArrayList();

        ItemStack teapot = ModItems.TEAPOT.get().getDefaultInstance();

        // 如果当前是准备状态
        if (this.status == PUT_INGREDIENT) {
            // 如果有原料，掉落原料
            if (!this.input.isEmpty()) {
                drops.add(this.input.copy());
            }

            TagValueOutput output = TagValueOutput.createWithoutContext(ProblemReporter.DISCARDING);
            output.putString(TEA_FLUID_ID, this.teaFluidId.toString());
            BlockItem.setBlockEntityData(teapot, ModBlocks.TEAPOT_BE.get(), output);
            drops.add(teapot);

            return drops;
        }

        // 如果是进行中，那么直接空
        if (this.status == PROCESSING) {
            drops.add(teapot);
            return drops;
        }

        // 完成，那么返回部分数值
        if (this.level != null) {
            TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, this.level.registryAccess());
            output.store(RESULT, ItemStack.OPTIONAL_CODEC, this.result.copy());
            output.putInt(STATUS, this.status);
            BlockItem.setBlockEntityData(teapot, ModBlocks.TEAPOT_BE.get(), output);
        }
        drops.add(teapot);

        return drops;
    }

    private void onProcessingEffects(Level level) {
        RandomSource random = level.getRandom();
        level.playSound(null, worldPosition, ModSounds.BLOCK_TEAPOT_PROCESSING.get(), SoundSource.BLOCKS, 0.6f,
                0.8f + random.nextFloat() * 0.2F);
        this.onFinishEffects(level);
    }

    private void onBoilingEffects(Level level) {
        RandomSource random = level.getRandom();
        level.playSound(null, worldPosition, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.4f,
                0.8f + random.nextFloat() * 0.2F);

        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ModParticles.COOKING.get(),
                    worldPosition.getX() + 0.5 + (level.getRandom().nextFloat() - 0.5F),
                    worldPosition.getY() + 0.6 + level.getRandom().nextDouble() / 5,
                    worldPosition.getZ() + 0.5 + (level.getRandom().nextFloat() - 0.5F),
                    3,
                    (level.getRandom().nextFloat() - 0.5) * 0.05F,
                    0.1,
                    (level.getRandom().nextFloat() - 0.5) * 0.05F,
                    0.02);
        }
    }

    private void onFinishEffects(Level level) {
        RandomSource random = level.getRandom();

        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ModParticles.COOKING.get(),
                    worldPosition.getX() + 0.5 + random.nextDouble() / 4 * (random.nextBoolean() ? 1 : -1),
                    worldPosition.getY() + 0.8 + random.nextDouble() / 3,
                    worldPosition.getZ() + 0.5 + random.nextDouble() / 4 * (random.nextBoolean() ? 1 : -1),
                    1,
                    (level.getRandom().nextFloat() - 0.5) * 0.05F,
                    0.1,
                    (level.getRandom().nextFloat() - 0.5) * 0.05F,
                    0.02);
        }
    }

    private void sendActionBarMessage(LivingEntity user, String key, Object... args) {
        if (user instanceof ServerPlayer serverPlayer) {
            MutableComponent message = Component.translatable(key, args);
            serverPlayer.connection.send(new ClientboundSetActionBarTextPacket(message));
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store(INPUT, ItemStack.OPTIONAL_CODEC, this.input);
        output.putString(TEA_FLUID_ID, this.teaFluidId.toString());
        output.store(RESULT, ItemStack.OPTIONAL_CODEC, this.result);
        output.putInt(STATUS, this.status);
        output.putInt(CURRENT_TICK, this.currentTick);
    }

    @Override
    public void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.input = input.read(INPUT, ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
        this.teaFluidId = Identifier.parse(input.getStringOr(TEA_FLUID_ID, ""));
        this.result = input.read(RESULT, ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
        this.status = input.getIntOr(STATUS, 0);
        this.currentTick = input.getIntOr(CURRENT_TICK, 0);
    }

    @Override
    public int getStatus() {
        return this.status;
    }

    public Component getStatusText() {
        if (status == PUT_INGREDIENT) {
            return Component.translatable("tooltip.kaleidoscope_cookery.teapot.statue.put_ingredient");
        }
        if (status == PROCESSING) {
            return Component.translatable("tooltip.kaleidoscope_cookery.teapot.statue.processing");
        }
        if (status == FINISHED) {
            return Component.translatable("tooltip.kaleidoscope_cookery.teapot.statue.finished");
        }
        return Component.empty();
    }

    public ItemStack getInput() {
        return input;
    }

    public boolean canReceiveDripstoneFluid() {
        return this.status == PUT_INGREDIENT
               && this.teaFluidId.equals(TeapotRecipeSerializer.EMPTY_TEA_FLUID)
               && this.input.isEmpty();
    }

    public boolean receiveDripstoneFluid(Fluid fluid) {
        if (!this.canReceiveDripstoneFluid() || (fluid != Fluids.WATER && fluid != Fluids.LAVA)) {
            return false;
        }
        this.teaFluidId = BuiltInRegistries.FLUID.getKey(fluid);
        this.refresh();
        return true;
    }

    public boolean canInsertIngredient(ItemStack stack) {
        return !stack.isEmpty() && this.status == PUT_INGREDIENT
               && !this.teaFluidId.equals(TeapotRecipeSerializer.EMPTY_TEA_FLUID) && this.input.isEmpty();
    }

    public void insertIngredient(ItemStack stack) {
        if (!this.canInsertIngredient(stack)) {
            return;
        }
        this.input = stack.copyWithCount(1);
        this.onIngredientInserted();
    }

    private void onIngredientInserted() {
        this.currentTick = INGREDIENT_TIME;
        this.refresh();
    }

    public Identifier getTeaFluidId() {
        return teaFluidId;
    }

    public ItemStack getResult() {
        return result;
    }

    public int getCurrentTick() {
        return currentTick;
    }

    public IItemHandler getInputHandler() {
        return this.inputHandler;
    }

    public ResourceHandler<ItemResource> getInputResourceHandler() {
        return this.inputResources;
    }
}
