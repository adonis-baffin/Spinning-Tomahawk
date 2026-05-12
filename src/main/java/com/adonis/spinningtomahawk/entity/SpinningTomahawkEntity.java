package com.adonis.spinningtomahawk.entity;

import com.adonis.spinningtomahawk.ModTags;
import com.adonis.spinningtomahawk.item.SpinningTomahawkItem;
import com.adonis.spinningtomahawk.util.TreeCutter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BambooSaplingBlock;
import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.SeaPickleBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.tags.BlockTags;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class SpinningTomahawkEntity extends Entity {
    private static final double ENTITY_COLLISION_XZ_RADIUS = 1.0;
    private static final double ENTITY_COLLISION_Y_RADIUS = 0.65;
    private static final double BLOCK_COLLISION_STEP = 0.1;
    private static final EntityDataAccessor<Optional<UUID>> OWNER = SynchedEntityData.defineId(SpinningTomahawkEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<ItemStack> STACK = SynchedEntityData.defineId(SpinningTomahawkEntity.class, EntityDataSerializers.ITEM_STACK);
    private int lastLeverAge = 0;
    private boolean isTemporary = false;
    private boolean hasTemporaryReturned = false;
    private Vec3 temporaryOrigin = Vec3.ZERO;
    private boolean caught = false;
    private InteractionHand thrownHand = InteractionHand.MAIN_HAND;
    private int returnTimer = 0;
    private int returnInterval = 20;
    private boolean hasRedirectedOnce = false;
    private boolean returning = false;
    private boolean hasBounced = false;
    private BlockPos dispenserPos;
    private int dispenserSlot = -1;
    private int dispenserReturnTick = -1;
    public SpinningTomahawkEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }
    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            spawnTrailParticles();
        }
        if (!level().isClientSide) {
            if (tickCount % 5 == 0) {
                level().playSound(null, getX(), getY(), getZ(), SoundEvents.PLAYER_ATTACK_WEAK, SoundSource.PLAYERS, 0.5f, 0.5f);
            }
            hasImpulse = true;
            move(MoverType.SELF, getDeltaMovement());
            Vec3 motion = getDeltaMovement();
            if (motion.lengthSqr() > 1.0E-4) {
                double horizontal = motion.horizontalDistance();
                setYRot((float) (Mth.atan2(motion.x, motion.z) * (180.0F / (float) Math.PI)));
                setXRot((float) (Mth.atan2(motion.y, horizontal) * (180.0F / (float) Math.PI)));
                yRotO = getYRot();
                xRotO = getXRot();
            }
            if (returning) {
                if (getOwner().isPresent()) {
                    Player owner = level().getPlayerByUUID(getOwner().get());
                    if (owner != null) {
                        Vec3 ownerPos = new Vec3(owner.getX(), owner.getEyeY() - 0.2, owner.getZ());
                        Vec3 toOwner = ownerPos.subtract(position()).normalize().scale(1.5);
                        setDeltaMovement(toOwner);
                    } else {
                        discard();
                    }
                } else if (dispenserPos != null) {
                    if (dispenserReturnTick >= 0 && tickCount >= dispenserReturnTick) {
                        returnToDispenser();
                        return;
                    }
                    Vec3 target = Vec3.atCenterOf(dispenserPos);
                    if (position().distanceToSqr(target) < 2.25) {
                        returnToDispenser();
                        return;
                    }
                    Vec3 toDispenser = target.subtract(position()).normalize().scale(1.5);
                    setDeltaMovement(toDispenser);
                }
            }
            if (!returning) {
                returnTimer++;
                if (returnTimer >= returnInterval - 5) {
                    int t = returnInterval - returnTimer;
                    double modifier = t / 5.0;
                    setDeltaMovement(getDeltaMovement().scale(modifier));
                }
                if (returnTimer >= returnInterval) {
                    returnTimer = 0;
                    if (!hasRedirectedOnce) {
                        hasRedirectedOnce = true;
                        returnInterval = 30;
                    }
                    returning = true;
                    if (getOwner().isPresent()) {
                        Player owner = level().getPlayerByUUID(getOwner().get());
                        if (owner != null) {
                            Vec3 ownerPos = owner.position();
                            ownerPos = new Vec3(ownerPos.x, owner.getEyeY() - 0.2, ownerPos.z);
                            Vec3 thisPos = position();
                            Vec3 difference = ownerPos.subtract(thisPos);
                            setDeltaMovement(difference.normalize().scale(1.5));
                        } else {
                            discard();
                        }
                    } else if (dispenserPos != null) {
                        Vec3 target = Vec3.atCenterOf(dispenserPos);
                        Vec3 thisPos = position();
                        if (thisPos.distanceToSqr(target) < 1.0) {
                            returnToDispenser();
                            return;
                        }
                        Vec3 difference = target.subtract(thisPos);
                        setDeltaMovement(difference.normalize().scale(1.5));
                        int travelTicks = (int) Math.ceil(thisPos.distanceTo(target) / 1.5);
                        dispenserReturnTick = tickCount + Math.max(travelTicks, 1);
                    } else if (isTemporary) {
                        if (!hasTemporaryReturned) {
                            Vec3 thisPos = position();
                            Vec3 difference = temporaryOrigin.subtract(thisPos);
                            setDeltaMovement(difference.normalize());
                            hasTemporaryReturned = true;
                        } else {
                            discard();
                        }
                    } else {
                        discard();
                    }
                }
            }
            if (tickCount > 400) {
                discard();
            }
        }
        // Collision
        if (!level().isClientSide) {
            AABB box = new AABB(
                    getX() - ENTITY_COLLISION_XZ_RADIUS,
                    getY() - ENTITY_COLLISION_Y_RADIUS,
                    getZ() - ENTITY_COLLISION_XZ_RADIUS,
                    getX() + ENTITY_COLLISION_XZ_RADIUS,
                    getY() + ENTITY_COLLISION_Y_RADIUS,
                    getZ() + ENTITY_COLLISION_XZ_RADIUS);
            level().getEntitiesOfClass(LivingEntity.class, box, e -> true).forEach(this::onCollision);
            {
                Vec3 motion = getDeltaMovement();
                Vec3 checkPosVec = position();
                Vec3 step = motion.normalize().scale(BLOCK_COLLISION_STEP);
                int steps = (int) (motion.length() / BLOCK_COLLISION_STEP) + 3;
                boolean bounced = false;
                for (int i = 0; i < steps; i++) {
                    BlockPos checkPos = BlockPos.containing(checkPosVec);
                    BlockState checkState = level().getBlockState(checkPos);
                    Block block = checkState.getBlock();
                    VoxelShape collisionShape = checkState.getCollisionShape(level(), checkPos);
                    boolean hasCollision = !collisionShape.isEmpty();
                    boolean isPureFluid = block == Blocks.WATER || block == Blocks.LAVA;
                    if (!checkState.isAir() && !isPureFluid) {
                        if (shouldFellTreeOnHit(checkState)) {
                            fellTree(checkPos, checkState);
                        } else if (shouldDestroyBlockOnHit(checkState, checkPos, hasCollision)) {
                            level().destroyBlock(checkPos, true);
                        } else {
                            boolean isCuttable = false;
                            if (!hasCollision) {
                                isCuttable = true; // 无碰撞箱方块（甘蔗、海草、海带）
                            } else if (checkState.is(BlockTags.SWORD_EFFICIENT)) {
                                isCuttable = true; // 剑效率标签（蜘蛛网等）
                            } else if (block instanceof BushBlock) {
                                isCuttable = true; // 灌木基类（花草等，兼容模组）
                            } else if (block instanceof BambooStalkBlock || block instanceof BambooSaplingBlock) {
                                isCuttable = true; // 【核心修复】1.20.1原版竹子与竹笋特殊判定，兼容其他模组基于此的竹子
                            } else if (block instanceof SeaPickleBlock) {
                                isCuttable = true; // 海泡菜特殊处理
                            }
                            if (isCuttable) {
                                level().destroyBlock(checkPos, true);
                            } else if (shouldReturnOnBlockHit(checkState, checkPos)) {
                                ItemStack stackBlock = getStack();
                                if (stackBlock.getItem() instanceof com.adonis.spinningtomahawk.item.BlastSpinningTomahawkItem) {
                                    setInvulnerable(true);
                                    level().explode(null, getX(), getY(), getZ(), 4.0f, Level.ExplosionInteraction.MOB);
                                    setInvulnerable(false);
                                }
                                Vec3 returnTarget = null;
                                if (getOwner().isPresent()) {
                                    Player owner = level().getPlayerByUUID(getOwner().get());
                                    if (owner != null) {
                                        returnTarget = new Vec3(owner.getX(), owner.getEyeY() - 0.2, owner.getZ());
                                    }
                                } else if (dispenserPos != null) {
                                    returnTarget = Vec3.atCenterOf(dispenserPos);
                                }
                                if (returnTarget != null) {
                                    setDeltaMovement(returnTarget.subtract(position()).normalize().scale(1.5));
                                }
                                returning = true;
                                dispenserReturnTick = -1;
                                bounced = true;
                                hasBounced = true;
                                break;
                            }
                        }
                    }
                    checkPosVec = checkPosVec.add(step);
                }
                if (bounced) {
                    return;
                }
            }
        }
    }
    private void fellTree(BlockPos pos, BlockState state) {
        TreeCutter.Tree tree = TreeCutter.findTree(level(), pos.below(), state);
        if (tree == TreeCutter.NO_TREE) return;
        ItemStack stack = getStack();
        Player player = getPlayerOwner().orElse(null);
        ServerPlayer serverPlayer = player instanceof ServerPlayer sp ? sp : null;
        List<BlockPos> allBlocks = new ArrayList<>();
        allBlocks.addAll(tree.getLogs());
        allBlocks.addAll(tree.getLeaves());
        allBlocks.addAll(tree.getAttachments());
        for (BlockPos blockPos : allBlocks) {
            BlockState blockState = level().getBlockState(blockPos);
            if (!blockState.isAir()) {
                if (player == null || player.hasCorrectToolForDrops(blockState)) {
                    Block.dropResources(blockState, level(), blockPos, level().getBlockEntity(blockPos), player, stack);
                }
                level().destroyBlock(blockPos, false);
            }
        }
        if (serverPlayer != null && !stack.isEmpty()) {
            EquipmentSlot slot = player != null && player.getUsedItemHand() == InteractionHand.OFF_HAND ? EquipmentSlot.OFFHAND : EquipmentSlot.MAINHAND;
            stack.hurtAndBreak(1, serverPlayer, slot);
        } else if (!stack.isEmpty() && stack.isDamageableItem()) {
            stack.setDamageValue(stack.getDamageValue() + 1);
            if (stack.getDamageValue() >= stack.getMaxDamage()) {
                stack.shrink(1);
            }
        }
    }
    protected void spawnTrailParticles() {
    }
    public void onCollision(LivingEntity entity) {
        ItemStack stack = getStack();
        if (entity instanceof Player playerEntity) {
            boolean isOwner = getOwner().isPresent() && entity.getUUID().equals(getOwner().get());
            boolean isPickablePlayer = !getOwner().isPresent() || isOwner;
            if (isPickablePlayer && (tickCount > 3 || hasBounced)) {
                level().playSound(null, getX(), getY(), getZ(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.25f, 1.0f);
                caught = true;
                returning = false;
                if (!isOwner) {
                    setOwner(playerEntity);
                }
                returnItemToOwner();
                discard();
                return;
            } else if (isOwner && tickCount <= 3 && !hasBounced) {
                return;
            }
        }
        if (getOwner().isPresent()) {
            Player owner = level().getPlayerByUUID(getOwner().get());
            if (owner != null && entity.hasPassenger(owner)) {
                return;
            }
        }
        if (!canHitEntity(entity)) {
            return;
        }
        if (stack.getItem() instanceof SpinningTomahawkItem axeItem) {
            boolean isBerserker = stack.getItem() instanceof com.adonis.spinningtomahawk.item.BerserkerSpinningTomahawkItem;
            boolean isFrost = stack.getItem() instanceof com.adonis.spinningtomahawk.item.FrostSpinningTomahawkItem;
            boolean isBlast = stack.getItem() instanceof com.adonis.spinningtomahawk.item.BlastSpinningTomahawkItem;

            // Berserker saturation/regen must happen before hurtAndBreak, because
            // in 1.21.1 ItemStack.getItem() returns Items.AIR when the stack becomes empty.
            if (getOwner().isPresent() && isBerserker) {
                Player owner = level().getPlayerByUUID(getOwner().get());
                if (owner != null) {
                    owner.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 140, 0));
                    net.minecraft.world.food.FoodData foodData = owner.getFoodData();
                    int foodLevelBefore = foodData.getFoodLevel();
                    float saturationBefore = foodData.getSaturationLevel();
                    if (foodLevelBefore >= 20) {
                        // Use the vanilla eat path at full hunger so saturation restoration
                        // behaves like normal food consumption in 1.21.1.
                        foodData.setFoodLevel(19);
                        foodData.eat(1, 1.0f);
                    } else {
                        foodData.setFoodLevel(20);
                        foodData.setSaturation(Math.min(foodData.getSaturationLevel() + 2.0f, 20.0f));
                    }
                    if (owner instanceof ServerPlayer serverPlayer) {
                        serverPlayer.connection.send(new net.minecraft.network.protocol.game.ClientboundSetHealthPacket(
                                serverPlayer.getHealth(), foodData.getFoodLevel(), foodData.getSaturationLevel()));
                    }
                }
            }

            level().playSound(null, getX(), getY(), getZ(), SoundEvents.PLAYER_ATTACK_WEAK, SoundSource.PLAYERS, 0.5f, 1.0f);
            float attackDamage = getThrownDamage(stack, axeItem, entity);
            boolean dmg;
            if (getOwner().isPresent() && level().getPlayerByUUID(getOwner().get()) != null) {
                Player attackingPlayer = level().getPlayerByUUID(getOwner().get());
                DamageSource source = level().damageSources().playerAttack(attackingPlayer);
                dmg = entity.hurt(source, attackDamage);
                EquipmentSlot slot = getThrownHand() == InteractionHand.OFF_HAND ? EquipmentSlot.OFFHAND : EquipmentSlot.MAINHAND;
                stack.hurtAndBreak(1, (ServerPlayer) attackingPlayer, slot);
            } else {
                dmg = entity.hurt(level().damageSources().generic(), attackDamage);
                if (!stack.isEmpty() && stack.isDamageableItem()) {
                    stack.setDamageValue(stack.getDamageValue() + 1);
                    if (stack.getDamageValue() >= stack.getMaxDamage()) {
                        stack.shrink(1);
                    }
                }
            }

            int fireLevel = getEnchantmentLevel(stack, Enchantments.FIRE_ASPECT);
            if (fireLevel > 0) {
                entity.igniteForSeconds(4 * fireLevel);
            }
            if (isFrost) {
                entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 3));
                entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 1));
            }
            if (isBerserker) {
                if (random.nextFloat() < 0.4f) {
                    int prevInvulnerableTime = entity.invulnerableTime;
                    entity.invulnerableTime = 0;
                    if (getOwner().isPresent() && level().getPlayerByUUID(getOwner().get()) != null) {
                        Player attackingPlayer = level().getPlayerByUUID(getOwner().get());
                        entity.hurt(level().damageSources().playerAttack(attackingPlayer), 10.0f);
                    } else {
                        entity.hurt(level().damageSources().generic(), 10.0f);
                    }
                    entity.invulnerableTime = prevInvulnerableTime;
                }
            }
            onEntityHit(entity, dmg);
            if (!shouldReturnAfterEntityHit(entity)) {
                return;
            }
            Vec3 returnTarget = null;
            if (getOwner().isPresent()) {
                Player owner = level().getPlayerByUUID(getOwner().get());
                if (owner != null) {
                    if (isBlast) {
                        setInvulnerable(true);
                        level().explode(null, getX(), getY(), getZ(), 4.0f, Level.ExplosionInteraction.MOB);
                        setInvulnerable(false);
                    }
                    returnTarget = new Vec3(owner.getX(), owner.getEyeY() - 0.2, owner.getZ());
                }
            } else if (dispenserPos != null) {
                returnTarget = Vec3.atCenterOf(dispenserPos);
            }
            if (returnTarget != null) {
                setDeltaMovement(returnTarget.subtract(position()).normalize().scale(1.5));
            }
            returning = true;
            dispenserReturnTick = -1;
        }
    }

    private int getEnchantmentLevel(ItemStack stack, ResourceKey<Enchantment> enchantmentKey) {
        ItemEnchantments enchantments = stack.getEnchantments();
        Optional<Registry<Enchantment>> registryOpt = level().registryAccess().registry(Registries.ENCHANTMENT);
        if (registryOpt.isPresent()) {
            return enchantments.getLevel(registryOpt.get().getHolderOrThrow(enchantmentKey));
        }
        return 0;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(OWNER, Optional.empty());
        builder.define(STACK, ItemStack.EMPTY);
    }
    @Override
    protected void readAdditionalSaveData(CompoundTag nbt) {
    }
    @Override
    protected void addAdditionalSaveData(CompoundTag nbt) {
    }
    public void setStack(ItemStack stack) {
        entityData.set(STACK, stack.copy());
    }
    public ItemStack getStack() {
        return entityData.get(STACK);
    }
    public void setCaught(boolean caught) {
        this.caught = caught;
    }
    public void setOwner(@Nullable Player player) {
        if (player != null) {
            entityData.set(OWNER, Optional.of(player.getUUID()));
        }
    }
    public void setThrownHand(InteractionHand hand) {
        this.thrownHand = hand;
    }
    public InteractionHand getThrownHand() {
        return this.thrownHand;
    }
    public boolean isReturning() {
        return returning;
    }
    public Optional<UUID> getOwner() {
        return entityData.get(OWNER);
    }
    public Optional<Player> getPlayerOwner() {
        return getOwner().isPresent() && level().getPlayerByUUID(getOwner().get()) != null
                ? Optional.ofNullable(level().getPlayerByUUID(getOwner().get()))
                : Optional.empty();
    }
    public void setTemporary() {
        isTemporary = true;
        temporaryOrigin = position();
    }
    public void setDispenserPos(BlockPos pos) {
        this.dispenserPos = pos;
        if (pos != null) {
            this.isTemporary = true;
            this.temporaryOrigin = Vec3.atCenterOf(pos);
        }
    }
    public void setDispenserSlot(int slot) {
        this.dispenserSlot = slot;
    }
    private void returnToDispenser() {
        if (dispenserPos == null || level().isClientSide) {
            discard();
            return;
        }
        if (level().getBlockEntity(dispenserPos) instanceof net.minecraft.world.level.block.entity.DispenserBlockEntity dispenser) {
            ItemStack stack = getStack();
            if (!stack.isEmpty()) {
                if (dispenserSlot >= 0 && dispenserSlot < dispenser.getContainerSize()) {
                    ItemStack current = dispenser.getItem(dispenserSlot);
                    if (current.isEmpty()) {
                        dispenser.setItem(dispenserSlot, stack);
                        caught = true;
                        discard();
                        return;
                    }
                }
                for (int i = 0; i < dispenser.getContainerSize(); i++) {
                    ItemStack slotStack = dispenser.getItem(i);
                    if (slotStack.isEmpty()) {
                        dispenser.setItem(i, stack);
                        caught = true;
                        discard();
                        return;
                    } else if (ItemStack.isSameItemSameComponents(slotStack, stack) && slotStack.getCount() < slotStack.getMaxStackSize()) {
                        int canAdd = Math.min(slotStack.getMaxStackSize() - slotStack.getCount(), stack.getCount());
                        slotStack.grow(canAdd);
                        stack.shrink(canAdd);
                        if (stack.isEmpty()) {
                            caught = true;
                            discard();
                            return;
                        }
                    }
                }
                spawnAtLocation(stack);
            }
        } else {
            spawnAtLocation(getStack());
        }
        caught = true;
        discard();
    }
    public void returnItemToOwner() {
        ItemStack stack = getStack();
        if (stack.isEmpty()) return;
        Player owner = getPlayerOwner().orElse(null);
        if (owner != null) {
            if (thrownHand == InteractionHand.OFF_HAND) {
                ItemStack offhand = owner.getOffhandItem();
                if (offhand.isEmpty()) {
                    owner.setItemInHand(InteractionHand.OFF_HAND, stack);
                    return;
                } else if (ItemStack.isSameItemSameComponents(offhand, stack) && offhand.getCount() < offhand.getMaxStackSize()) {
                    int canAdd = Math.min(offhand.getMaxStackSize() - offhand.getCount(), stack.getCount());
                    if (canAdd > 0) {
                        offhand.grow(canAdd);
                        stack.shrink(canAdd);
                        if (stack.isEmpty()) return;
                    }
                }
            }
            if (!owner.getInventory().add(stack)) {
                owner.drop(stack, false);
            }
        } else {
            spawnAtLocation(stack);
        }
    }
    @Override
    public void remove(RemovalReason reason) {
        if (!level().isClientSide && !caught && isAlive()) {
            ItemStack stack = getStack();
            if (!stack.isEmpty()) {
                spawnAtLocation(stack);
            }
        }
        super.remove(reason);
    }
    protected boolean shouldFellTreeOnHit(BlockState state) {
        return TreeCutter.isLog(state);
    }
    protected boolean shouldDestroyBlockOnHit(BlockState state, BlockPos pos, boolean hasCollision) {
        return isPassThroughBlock(state);
    }
    protected boolean shouldReturnOnBlockHit(BlockState state, BlockPos pos) {
        return !returning;
    }
    protected boolean canHitEntity(LivingEntity entity) {
        return true;
    }
    protected float getThrownDamage(ItemStack stack, SpinningTomahawkItem axeItem, LivingEntity entity) {
        float baseDamage = axeItem.getAttackDamage() + 1.0f;
        if (level() instanceof ServerLevel serverLevel) {
            return EnchantmentHelper.modifyDamage(serverLevel, stack, entity, level().damageSources().generic(), baseDamage);
        }
        return baseDamage;
    }
    protected void onEntityHit(LivingEntity entity, boolean damageSucceeded) {
    }
    protected boolean shouldReturnAfterEntityHit(LivingEntity entity) {
        return true;
    }
    private boolean isPassThroughBlock(BlockState state) {
        return state.is(ModTags.Blocks.TOMAHAWK_PASS_THROUGH);
    }
}
