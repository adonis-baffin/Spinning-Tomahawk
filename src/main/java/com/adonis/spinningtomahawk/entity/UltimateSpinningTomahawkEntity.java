package com.adonis.spinningtomahawk.entity;

import com.adonis.spinningtomahawk.SpinningTomahawkMod;
import com.adonis.spinningtomahawk.item.SpinningTomahawkItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class UltimateSpinningTomahawkEntity extends SpinningTomahawkEntity {
    private static final ResourceKey<DamageType> ULTIMATE_MARK_DAMAGE = ResourceKey.create(
            Registries.DAMAGE_TYPE,
            ResourceLocation.fromNamespaceAndPath(SpinningTomahawkMod.MOD_ID, "ultimate_mark"));
    private static final int DETONATE_DELAY_TICKS = 15;
    private static final int UNSCHEDULED_MARK_LIFETIME = 400;
    private static final Map<UUID, Mark> MARKS = new HashMap<>();
    private static boolean listenerRegistered = false;

    private final Set<UUID> piercedTargets = new HashSet<>();
    private boolean wasReturning = false;

    public UltimateSpinningTomahawkEntity(EntityType<? extends UltimateSpinningTomahawkEntity> type, Level level) {
        super(type, level);
        if (!listenerRegistered) {
            listenerRegistered = true;
            NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post event) -> {
                onServerTick();
            });
        }
    }

    @Override
    public void tick() {
        boolean returningBeforeTick = isReturning();
        super.tick();
        boolean returningAfterTick = isReturning();
        if (!returningBeforeTick && returningAfterTick && !wasReturning) {
            piercedTargets.clear();
        }
        wasReturning = returningAfterTick;
    }

    @Override
    protected boolean shouldFellTreeOnHit(BlockState state) {
        return false;
    }

    @Override
    protected void spawnTrailParticles() {
        Vec3 motion = getDeltaMovement();
        Vec3 backward = motion.lengthSqr() > 1.0E-4 ? motion.normalize().scale(-0.35) : Vec3.ZERO;

        for (int i = 0; i < 4; i++) {
            double trailScale = i / 4.0;
            double x = getX() + backward.x * trailScale;
            double y = getY() + 0.1 + backward.y * trailScale;
            double z = getZ() + backward.z * trailScale;
            level().addParticle(ParticleTypes.END_ROD, x, y, z, backward.x * 0.03, backward.y * 0.03, backward.z * 0.03);
        }

        if (tickCount % 2 == 0) {
            double angle = tickCount * 0.45;
            double radius = 0.35;
            level().addParticle(
                    ParticleTypes.ENCHANT,
                    getX() + Math.cos(angle) * radius,
                    getY() + 0.1,
                    getZ() + Math.sin(angle) * radius,
                    0.0,
                    0.04,
                    0.0);
            level().addParticle(
                    ParticleTypes.ENCHANT,
                    getX() + Math.cos(angle + Math.PI) * radius,
                    getY() + 0.1,
                    getZ() + Math.sin(angle + Math.PI) * radius,
                    0.0,
                    0.04,
                    0.0);
        }

        if (tickCount % 3 == 0) {
            level().addParticle(
                    ParticleTypes.PORTAL,
                    getX() + (random.nextDouble() - 0.5) * 0.6,
                    getY() + (random.nextDouble() - 0.5) * 0.4,
                    getZ() + (random.nextDouble() - 0.5) * 0.6,
                    (random.nextDouble() - 0.5) * 0.15,
                    (random.nextDouble() - 0.5) * 0.15,
                    (random.nextDouble() - 0.5) * 0.15);
        }
    }

    @Override
    protected boolean shouldDestroyBlockOnHit(BlockState state, BlockPos pos, boolean hasCollision) {
        return !isProtectedBlock(state);
    }

    @Override
    protected boolean shouldReturnOnBlockHit(BlockState state, BlockPos pos) {
        return !isReturning() && isProtectedBlock(state);
    }

    @Override
    protected boolean canHitEntity(LivingEntity entity) {
        return piercedTargets.add(entity.getUUID());
    }

    @Override
    protected float getThrownDamage(ItemStack stack, SpinningTomahawkItem axeItem, LivingEntity entity) {
        return axeItem.getAttackDamage() + 1.0f;
    }

    @Override
    protected void onEntityHit(LivingEntity entity, boolean damageSucceeded) {
        if (level() instanceof ServerLevel serverLevel) {
            UUID ownerId = getOwner().orElse(null);
            MARKS.put(entity.getUUID(), new Mark(serverLevel.dimension(), entity.getUUID(), ownerId, getUUID(),
                    -1L, serverLevel.getGameTime() + UNSCHEDULED_MARK_LIFETIME));
        }
    }

    @Override
    protected boolean shouldReturnAfterEntityHit(LivingEntity entity) {
        return false;
    }

    @Override
    public void returnItemToOwner() {
        Player owner = getPlayerOwner().orElse(null);
        super.returnItemToOwner();
        if (owner != null && level() instanceof ServerLevel serverLevel) {
            scheduleMarkedDetonation(serverLevel.getGameTime() + DETONATE_DELAY_TICKS);
        }
    }

    private void scheduleMarkedDetonation(long detonateAt) {
        for (Mark mark : MARKS.values()) {
            if (mark.sourceAxeId.equals(getUUID())) {
                mark.detonateAt = detonateAt;
            }
        }
    }

    private static boolean isProtectedBlock(BlockState state) {
        return state.is(Blocks.BEDROCK) || state.is(Blocks.OBSIDIAN) || state.is(Blocks.NETHERITE_BLOCK);
    }

    private static void onServerTick() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;

        Iterator<Map.Entry<UUID, Mark>> iterator = MARKS.entrySet().iterator();
        while (iterator.hasNext()) {
            Mark mark = iterator.next().getValue();
            ServerLevel level = server.getLevel(mark.dimension);
            if (level == null) {
                iterator.remove();
                continue;
            }

            Entity entity = level.getEntity(mark.targetId);
            if (!(entity instanceof LivingEntity target) || !target.isAlive()) {
                iterator.remove();
                continue;
            }

            spawnMarkParticles(level, target);

            long gameTime = level.getGameTime();
            if (mark.detonateAt >= 0 && gameTime >= mark.detonateAt) {
                float damage = target.getMaxHealth() * 0.5f;
                int previousInvulnerableTime = target.invulnerableTime;
                target.invulnerableTime = 0;
                target.hurt(createMarkDamageSource(level, mark.ownerId), damage);
                target.invulnerableTime = previousInvulnerableTime;
                iterator.remove();
            } else if (mark.detonateAt < 0 && gameTime >= mark.expireAt) {
                iterator.remove();
            }
        }
    }

    private static void spawnMarkParticles(ServerLevel level, LivingEntity target) {
        level.sendParticles(
                ParticleTypes.ENCHANT,
                target.getX(),
                target.getY() + target.getBbHeight() * 0.5,
                target.getZ(),
                8,
                Math.max(target.getBbWidth() * 0.5, 0.25),
                Math.max(target.getBbHeight() * 0.35, 0.25),
                Math.max(target.getBbWidth() * 0.5, 0.25),
                0.1);
    }

    private static DamageSource createMarkDamageSource(ServerLevel level, @Nullable UUID ownerId) {
        Entity owner = ownerId == null ? null : level.getEntity(ownerId);
        var holder = level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ULTIMATE_MARK_DAMAGE);
        return owner == null ? new DamageSource(holder) : new DamageSource(holder, owner);
    }

    private static class Mark {
        private final ResourceKey<Level> dimension;
        private final UUID targetId;
        @Nullable
        private final UUID ownerId;
        private final UUID sourceAxeId;
        private long detonateAt;
        private final long expireAt;

        private Mark(ResourceKey<Level> dimension, UUID targetId, @Nullable UUID ownerId, UUID sourceAxeId,
                     long detonateAt, long expireAt) {
            this.dimension = dimension;
            this.targetId = targetId;
            this.ownerId = ownerId;
            this.sourceAxeId = sourceAxeId;
            this.detonateAt = detonateAt;
            this.expireAt = expireAt;
        }
    }
}
