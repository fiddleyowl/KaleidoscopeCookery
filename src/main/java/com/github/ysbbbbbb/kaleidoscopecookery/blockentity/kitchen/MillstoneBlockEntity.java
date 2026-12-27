package com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen;

import com.github.ysbbbbbb.kaleidoscopecookery.api.blockentity.IMillstone;
import com.github.ysbbbbbb.kaleidoscopecookery.api.event.MillstoneMatchRecipeEvent;
import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.BaseBlockEntity;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.container.SimpleInput;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.output.RandomOutput;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.MillstoneRecipe;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.serializer.MillstoneRecipeSerializer;
import com.github.ysbbbbbb.kaleidoscopecookery.datamap.MillstoneBindableData;
import com.github.ysbbbbbb.kaleidoscopecookery.datamap.resources.MillstoneBindableDataReloadListener;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModBlocks;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModRecipes;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModSounds;
import com.github.ysbbbbbb.kaleidoscopecookery.init.tag.TagMod;
import com.github.ysbbbbbb.kaleidoscopecookery.inventory.itemhandler.MillstoneInputHandler;
import net.minecraft.util.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.NeoForge;
import com.github.ysbbbbbb.kaleidoscopecookery.inventory.itemhandler.ItemHandlerHelper;
import com.github.ysbbbbbb.kaleidoscopecookery.inventory.itemhandler.ItemStackHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStackResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class MillstoneBlockEntity extends BaseBlockEntity implements IMillstone {
    public static final int MAX_INPUT_COUNT = 8;
    private static final String ENTITY_ID_KEY = "EntityId";
    private static final String CACHE_ROT_KEY = "CacheRot";
    private static final String ROT_SPEED_TICK_KEY = "RotSpeedTick";
    private static final String LIFT_ANGLE_KEY = "LiftAngle";
    private static final String INPUT_ITEM_KEY = "InputItem";
    private static final String OUTPUT_ITEM_KEY = "OutputItem";
    private static final String PROGRESS_KEY = "Progress";

    private final RecipeManager.CachedCheck<SimpleInput, MillstoneRecipe> quickCheck = RecipeManager.createCheck(ModRecipes.MILLSTONE_RECIPE);

    // 输出栏，最大 4 个槽位
    private final ItemStackHandler outputs = new ItemStackHandler(4) {
        @Override
        protected void onContentsChanged(int slot) {
            refresh();
        }
    };

    // 仅用于 cap，对外暴露给 Create 溜槽/漏斗等，使其能直接投料
    private final MillstoneInputHandler inputHandler = new MillstoneInputHandler(this);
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
        protected int getCapacity(ItemResource resource) {
            return MAX_INPUT_COUNT;
        }

        @Override
        public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
            Objects.checkIndex(index, size());
            TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
            if (level == null || amount == 0 || !input.isEmpty() || !isOutputEmpty()) {
                return 0;
            }
            SimpleInput container = new SimpleInput(List.of(resource.toStack(amount)));
            if (matchRecipe(container, level).isEmpty()) {
                return 0;
            }
            return super.insert(index, resource, amount, transaction);
        }

        @Override
        public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
            return 0;
        }

        @Override
        protected void onRootCommit(ItemStack original) {
            if (level != null) {
                startGrinding(level);
            }
        }
    };

    private ItemStack input = ItemStack.EMPTY;
    private UUID entityId = Util.NIL_UUID;

    // 缓存的角度，避免动画突兀的跳动变化
    private float cacheRot = 0f;
    private float rotSpeedTick = 200f;
    private float liftAngle = 5f;
    private int progress = 0;

    private @Nullable LivingEntity bindEntity;
    private Vec3 offset = Vec3.ZERO;

    public MillstoneBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.MILLSTONE_BE.get(), pos, state);
    }

    public float getRotation(Level level, float partialTick) {
        float degPerTick = 360f / Math.max(this.rotSpeedTick, 1);
        float gameTime = level.getGameTime() + partialTick;
        return Math.abs(this.cacheRot + gameTime * degPerTick) % 360;
    }

    public void tick(Level level) {
        if (!(this.level instanceof ServerLevel serverLevel)) {
            return;
        }
        if (Util.NIL_UUID.equals(this.entityId)) {
            return;
        }

        // 每三秒额外检查一次输出，9 是为了避免大家同时触发
        if (serverLevel.getGameTime() % 20 == 9 && !this.isOutputEmpty()) {
            Direction direction = this.getBlockState().getValue(HorizontalDirectionalBlock.FACING);
            BlockPos outputPos = this.worldPosition.relative(direction);
            for (int i = 0; i < this.outputs.getSlots(); i++) {
                ItemStack outputStack = this.outputs.getStackInSlot(i);
                if (outputStack.isEmpty()) {
                    continue;
                }
                ItemEntity entity = new ItemEntity(serverLevel,
                        outputPos.getX() + 0.5,
                        outputPos.getY(),
                        outputPos.getZ() + 0.5,
                        outputStack, 0, 0, 0);
                entity.setDefaultPickUpDelay();
                serverLevel.addFreshEntity(entity);
            }
            this.resetWhenTakeout();
        }

        // 旋转一圈的时间 (ticks)
        float rot = this.getRotation(level, 0);
        Vec3 center = Vec3.atBottomCenterOf(this.getBlockPos());
        double maxDistanceSqr = 5 * 5;
        // 服务器端检查实体是否还存在
        if (bindEntity == null) {
            // 必须距离磨盘足够近才可以（5 格）
            if (serverLevel.getEntity(entityId) instanceof LivingEntity livingEntity
                && livingEntity.isAlive() && livingEntity.getBbHeight() >= 1
                && livingEntity.distanceToSqr(center) < maxDistanceSqr
                && this.canBindEntity(livingEntity)) {
                this.bindEntity(livingEntity);
            } else {
                this.entityId = Util.NIL_UUID;
                this.cacheRot = 0f;
                this.liftAngle = 0f;
                this.refresh();
                return;
            }
        } else if (!bindEntity.isAlive()
                   || bindEntity.distanceToSqr(center) >= maxDistanceSqr
                   || bindEntity.fallDistance > 0.5f
                   || bindEntity.isInWall()) {
            this.unbindEntity();
            this.cacheRot = rot;
            this.refresh();
            return;
        }

        // 如果实体存在，检查是否需要更新位置
        Vec3 pos = new Vec3(0, 0, 2)
                .add(this.offset)
                .yRot(rot * Mth.DEG_TO_RAD)
                .add(center);
        this.bindEntity.snapTo(pos.x, pos.y, pos.z, -rot - 90, 0);

        // 如果实体带有库存，那么可以尝试往磨盘里放物品
        if (this.bindEntity.tickCount % 10 == 0 && this.isOutputEmpty() && this.input.isEmpty() && this.progress <= 0) {
            ResourceHandler<ItemResource> handler = this.bindEntity.getCapability(Capabilities.Item.ENTITY);
            if (handler != null) {
                for (int i = 0; i < handler.size(); i++) {
                    ItemResource resource = handler.getResource(i);
                    if (resource.isEmpty()) {
                        continue;
                    }
                    if (this.tryPutFromInventory(level, handler, i, resource)) {
                        return;
                    }
                }
            }

            // 如果实体没能成功放入物品，那么此时检查磨盘上方 3x3x1 范围内的物品实体
            BlockPos above = this.worldPosition.above();
            Vec3 startPos = new Vec3(above.getX() - 0.3125, above.getY(), above.getZ() - 0.3125);
            Vec3 endPos = new Vec3(above.getX() + 1.3125, above.getY() + 0.5, above.getZ() + 1.3125);
            AABB aabb = new AABB(startPos, endPos);
            List<ItemEntity> entities = serverLevel.getEntitiesOfClass(ItemEntity.class, aabb);

            for (ItemEntity itemEntity : entities) {
                ItemStack stack = itemEntity.getItem();
                if (stack.isEmpty()) {
                    continue;
                }
                int countCanInsert = Math.min(stack.getCount(), MAX_INPUT_COUNT);
                ItemStack stackToInsert = stack.copyWithCount(countCanInsert);
                if (this.onPutItem(level, stackToInsert)) {
                    // 成功放入，减少物品实体内的物品数量
                    stack.shrink(countCanInsert);
                    if (stack.isEmpty()) {
                        itemEntity.discard();
                    } else {
                        itemEntity.setItem(stack);
                    }
                    break;
                }
            }
        }

        // 释放粒子效果
        if (serverLevel.getGameTime() % 5 == 2) {
            Item item = !this.isOutputEmpty() ? this.outputs.getStackInSlot(0).getItem() : (!this.input.isEmpty() ? this.input.getItem() : Items.AIR);
            if (item != Items.AIR) {
                Vec3 particlePos = new Vec3(0, 1, 1)
                        .yRot(rot * Mth.DEG_TO_RAD)
                        .add(center);
                if (item instanceof BlockItem blockItem) {
                    BlockState block = blockItem.getBlock().defaultBlockState();
                    BlockParticleOption option = new BlockParticleOption(ParticleTypes.BLOCK, block);
                    serverLevel.sendParticles(option,
                            particlePos.x, particlePos.y, particlePos.z,
                            5, 0.1, 0.1, 0.1,
                            0.05);
                } else {
                    ItemStackTemplate particleItem = ItemStackTemplate.fromNonEmptyStack(item.getDefaultInstance());
                    ItemParticleOption option = new ItemParticleOption(ParticleTypes.ITEM, particleItem);
                    serverLevel.sendParticles(option,
                            particlePos.x, particlePos.y, particlePos.z,
                            5, 0.1, 0.1, 0.1,
                            0.05);
                }
            }
        }

        // 播放音频
        if (serverLevel.getGameTime() % 25 == 0) {
            float pitch = level.getRandom().nextFloat() * 0.2f + 0.9f;
            serverLevel.playSound(null, this.worldPosition,
                    ModSounds.BLOCK_MILLSTONE.get(), SoundSource.BLOCKS, 0.5f, pitch);
        }

        // 输出栏为空才能进行研磨
        if (this.progress > 0 && this.isOutputEmpty()) {
            this.progress--;
            // 每 10 tick 保存一次
            if (this.progress % 10 == 0) {
                this.refresh();
            }
        }

        // 当进度为 0 时，检查输入输出
        if (this.progress <= 0 && !this.input.isEmpty() && this.isOutputEmpty()) {
            SimpleInput simpleInput = new SimpleInput(List.of(this.input));
            matchRecipe(simpleInput, level).ifPresentOrElse(recipe -> {
                // 依据输入数量决定输出数量
                for (int i = 0; i < this.input.getCount(); i++) {
                    // 每次都随机
                    recipe.value().results().stream()
                            .filter(output -> !output.isEmpty())
                            .filter(output -> Math.random() < output.chance())
                            .map(RandomOutput::stack)
                            .forEach(stack ->
                                    ItemHandlerHelper.insertItemStacked(this.outputs, stack.copy(), false)
                            );
                }
                this.input = ItemStack.EMPTY;
                this.refresh();
            }, () -> {
                // 几乎不太可能，但是此时把输入转向输出
                this.outputs.setStackInSlot(0, this.input.copyAndClear());
                this.input = ItemStack.EMPTY;
                this.refresh();
            });
        }
    }

    private boolean tryPutFromInventory(Level level, ResourceHandler<ItemResource> handler, int slot, ItemResource resource) {
        int available;
        try (Transaction probe = Transaction.openRoot()) {
            available = handler.extract(slot, resource, Math.min(MAX_INPUT_COUNT, resource.getMaxStackSize()), probe);
        }
        // 配方事件应看到未扣料的库存，也可以自行开启事务。
        int previousProgress = this.progress;
        if (available <= 0 || !this.onPutItem(level, resource.toStack(available))) {
            return false;
        }

        boolean paid = false;
        try (Transaction transaction = Transaction.openRoot()) {
            paid = handler.extract(slot, resource, available, transaction) == available;
            if (paid) {
                transaction.commit();
            }
        } finally {
            // 事件可能已改变库存，扣料失败时清除刚放入的原料。
            if (!paid) {
                this.input = ItemStack.EMPTY;
                this.progress = previousProgress;
                this.refresh();
            }
        }
        return paid;
    }

    @Override
    public boolean onPutItem(Level level, ItemStack putOnItem) {
        // 先清空输出槽才可以
        if (!this.isOutputEmpty()) {
            return false;
        }
        // 正在工作中，不能放入
        if (this.progress > 0 && !this.input.isEmpty()) {
            return false;
        }
        SimpleInput simpleInput = new SimpleInput(List.of(putOnItem));
        return this.matchRecipe(simpleInput, level).map(recipe -> {
            this.input = putOnItem.split(MAX_INPUT_COUNT);
            this.startGrinding(level);
            return true;
        }).orElse(false);
    }

    private void startGrinding(Level level) {
        this.progress = Math.max(Math.round(this.rotSpeedTick), 1);
        this.refresh();
        level.playSound(null, this.worldPosition,
                SoundEvents.STONE.hitSound().orElseThrow().value(), SoundSource.BLOCKS, 0.8f,
                level.getRandom().nextFloat() * 0.2f + 0.9f);
    }

    public void resetWhenTakeout() {
        for (int i = 0; i < this.outputs.getSlots(); i++) {
            if (!this.outputs.getStackInSlot(i).isEmpty()) {
                this.outputs.setStackInSlot(i, ItemStack.EMPTY);
            }
        }
        this.progress = 0;
        this.refresh();
    }

    public boolean saddleEntityIsControlling(Mob mob) {
        // 骑乘的生物不能被绑定
        return mob.isSaddled() && mob.getControllingPassenger() != null;
    }

    public boolean canBindEntity(LivingEntity entity) {
        if (entity.getBbHeight() < 1 || entity.getType().builtInRegistryHolder().is(TagMod.MILLSTONE_BIND_BLACKLIST)) {
            return false;
        }
        if (entity.getVehicle() != null) {
            // 骑乘的生物不能被绑定
            return false;
        }
        if (entity instanceof Mob mob && this.saddleEntityIsControlling(mob)) {
            return false;
        }
        return true;
    }

    public void bindEntity(LivingEntity entity) {
        if (this.level == null || this.level.isClientSide()) {
            // 仅在服务器端绑定实体
            return;
        }
        if (!this.canBindEntity(entity) || !entity.isAlive()) {
            return;
        }
        this.entityId = entity.getUUID();
        this.bindEntity = entity;
        // 缓存角度纠正
        float rot = this.getRotation(this.level, 0);
        this.cacheRot = fixRot(this.cacheRot - (rot - this.cacheRot));

        // 读取数据地图，获取抬升角度
        MillstoneBindableData data = MillstoneBindableDataReloadListener.INSTANCE.getOrDefault(entity.getType(), MillstoneBindableData.DEFAULT);
        this.rotSpeedTick = data.rotSpeedTick();
        this.liftAngle = data.liftAngle();
        this.offset = data.offset();
        this.refresh();
    }

    public boolean isBoundTo(LivingEntity entity) {
        return this.bindEntity == entity || this.entityId.equals(entity.getUUID());
    }

    public void unbindEntity() {
        this.entityId = Util.NIL_UUID;
        this.bindEntity = null;
        this.liftAngle = 0f;
    }

    public Optional<RecipeHolder<MillstoneRecipe>> matchRecipe(SimpleInput input, Level level) {
        RecipeHolder<MillstoneRecipe> recipe = MillstoneRecipeSerializer.getEmptyRecipe();

        // 触发事件，允许其他 mod 修改配方
        MillstoneMatchRecipeEvent.Pre preEvent = new MillstoneMatchRecipeEvent.Pre(level, this, input);
        NeoForge.EVENT_BUS.post(preEvent);
        if (preEvent.getOutput() != null) {
            recipe = preEvent.getOutput();
        } else {
            Optional<RecipeHolder<MillstoneRecipe>> opt;
            if (level instanceof ServerLevel serverLevel) {
                opt = this.quickCheck.getRecipeFor(input, serverLevel);
            } else {
                opt = ModRecipes.getRecipeMap(level)
                        .getRecipesFor(ModRecipes.MILLSTONE_RECIPE, input, level)
                        .findFirst();
            }
            if (opt.isPresent()) {
                recipe = opt.orElseThrow();
            }
        }

        // 触发事件，允许其他 mod 在配方匹配后进行操作
        MillstoneMatchRecipeEvent.Post postEvent = new MillstoneMatchRecipeEvent.Post(level, this, input, recipe);
        NeoForge.EVENT_BUS.post(postEvent);
        if (postEvent.getOutput() != null) {
            recipe = postEvent.getOutput();
        }
        return recipe.id().identifier().equals(MillstoneRecipeSerializer.EMPTY_ID) ? Optional.empty() : Optional.of(recipe);
    }

    public void sendActionBarMessage(LivingEntity user, String key, Object... args) {
        if (user instanceof ServerPlayer serverPlayer) {
            MutableComponent message = Component.translatable(key, args);
            serverPlayer.connection.send(new ClientboundSetActionBarTextPacket(message));
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store(ENTITY_ID_KEY, UUIDUtil.CODEC, entityId);
        output.putFloat(CACHE_ROT_KEY, fixRot(cacheRot));
        output.putFloat(ROT_SPEED_TICK_KEY, rotSpeedTick);
        output.putFloat(LIFT_ANGLE_KEY, liftAngle);
        output.store(INPUT_ITEM_KEY, ItemStack.OPTIONAL_CODEC, input);
        this.outputs.serialize(output.child(OUTPUT_ITEM_KEY));
        output.putInt(PROGRESS_KEY, this.progress);
    }

    @Override
    public void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.entityId = input.read(ENTITY_ID_KEY, UUIDUtil.CODEC).orElse(Util.NIL_UUID);
        this.cacheRot = fixRot(input.getFloatOr(CACHE_ROT_KEY, 0));
        this.rotSpeedTick = input.getFloatOr(ROT_SPEED_TICK_KEY, 0);
        this.liftAngle = input.getFloatOr(LIFT_ANGLE_KEY, 0);
        this.input = input.read(INPUT_ITEM_KEY, ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
        input.child(OUTPUT_ITEM_KEY).ifPresent(this.outputs::deserialize);
        this.progress = input.getIntOr(PROGRESS_KEY, 0);
    }

    public boolean hasEntity() {
        return !Util.NIL_UUID.equals(this.entityId);
    }

    public float getCacheRot() {
        return this.cacheRot;
    }

    public void setCacheRot(float cacheRot) {
        this.cacheRot = cacheRot;
    }

    public float getLiftAngle() {
        return this.liftAngle;
    }

    public ItemStack getInput() {
        return this.input;
    }

    public ItemStackHandler getOutputs() {
        return this.outputs;
    }

    public boolean isOutputEmpty() {
        for (int i = 0; i < this.outputs.getSlots(); i++) {
            if (!this.outputs.getStackInSlot(i).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    public float getProgressPercent() {
        float total = Math.max(this.rotSpeedTick, 1);
        return (total - this.progress) / total;
    }

    /**
     * 修正 cacheRot 的值，此值应该在 0-360 之间，过大或过小都会导致动画异常
     */
    private float fixRot(float value) {
        if (Float.isNaN(value) || Float.isInfinite(value)) {
            return 0f;
        }
        return Math.abs(value) % 360;
    }

    public MillstoneInputHandler getInputHandler() {
        return this.inputHandler;
    }

    public ResourceHandler<ItemResource> getInputResourceHandler() {
        return this.inputResources;
    }
}
