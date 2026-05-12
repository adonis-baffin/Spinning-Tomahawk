package com.adonis.spinningtomahawk.entity;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public class MagneticSpinningTomahawkEntity extends SpinningTomahawkEntity {

    private static final Map<UUID, Vec3> CARRIED_ITEMS = new HashMap<>();
    private static final Map<UUID, Integer> CARRY_TICKS = new HashMap<>();
    private static boolean listenerRegistered = false;

    public MagneticSpinningTomahawkEntity(EntityType<? extends MagneticSpinningTomahawkEntity> type, Level level) {
        super(type, level);
        if (!listenerRegistered) {
            listenerRegistered = true;
            NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post event) -> {
                onServerTick();
            });
        }
    }

    private <T extends net.minecraft.world.entity.Entity> void applyMagneticForce(Class<T> clazz, java.util.function.Predicate<T> filter, Vec3 pos, Vec3 forward, Vec3 recall) {
        for (T entity : level().getEntitiesOfClass(clazz, getBoundingBox().inflate(4.0), filter)) {
            Vec3 target = pos.add(0, 0.2, 0);
            Vec3 attract = target.subtract(entity.position()).normalize().scale(0.45);
            Vec3 total = attract.add(forward);
            if (recall.lengthSqr() > 1.0E-4) {
                total = total.add(recall);
            }
            entity.setDeltaMovement(total);
            entity.hasImpulse = true;

            CARRIED_ITEMS.put(entity.getUUID(), forward.add(recall));
            CARRY_TICKS.put(entity.getUUID(), 40);
        }
    }

    private <T extends net.minecraft.world.entity.Entity> void applyMagneticForceOnRemove(Class<T> clazz, java.util.function.Predicate<T> filter, Vec3 forward) {
        for (T entity : level().getEntitiesOfClass(clazz, getBoundingBox().inflate(4.0), filter)) {
            Vec3 attract = position().add(0, 0.2, 0).subtract(entity.position()).normalize().scale(0.35);
            entity.setDeltaMovement(attract.add(forward));
            entity.hasImpulse = true;

            CARRIED_ITEMS.put(entity.getUUID(), forward);
            CARRY_TICKS.put(entity.getUUID(), 40);
        }
    }

    private static void onServerTick() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;

        Iterator<Map.Entry<UUID, Vec3>> it = CARRIED_ITEMS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Vec3> entry = it.next();
            int ticks = CARRY_TICKS.getOrDefault(entry.getKey(), 0) - 1;
            if (ticks <= 0) {
                it.remove();
                CARRY_TICKS.remove(entry.getKey());
                continue;
            }
            CARRY_TICKS.put(entry.getKey(), ticks);

            for (ServerLevel level : server.getAllLevels()) {
                net.minecraft.world.entity.Entity entity = level.getEntity(entry.getKey());
                if (entity == null || !entity.isAlive()) continue;

                Vec3 current = entity.getDeltaMovement();
                Vec3 extra = entry.getValue().scale(0.2);

                // 保底回收：靠近玩家时延长推力时间并额外推向玩家
                Player nearestPlayer = level.getNearestPlayer(entity, 3.0);
                if (nearestPlayer != null) {
                    Vec3 toPlayer = nearestPlayer.position().add(0, 0.5, 0).subtract(entity.position()).normalize().scale(0.25);
                    extra = extra.add(toPlayer);
                    CARRY_TICKS.put(entry.getKey(), 20); // 重置时间，确保玩家有足够时间拾取
                }

                entity.setDeltaMovement(current.scale(0.8).add(extra));
                entity.hasImpulse = true;
            }
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && isAlive()) {
            Vec3 pos = position();
            Vec3 motion = getDeltaMovement();
            Vec3 forward = motion.lengthSqr() > 1.0E-4 ? motion.normalize().scale(0.9) : Vec3.ZERO;

            Vec3 recall = Vec3.ZERO;
            if (isReturning() && getOwner().isPresent()) {
                Player owner = level().getPlayerByUUID(getOwner().get());
                if (owner != null) {
                    recall = new Vec3(owner.getX(), owner.getEyeY() - 0.2, owner.getZ()).subtract(pos).normalize().scale(0.5);
                }
            }

            applyMagneticForce(ItemEntity.class, e -> e.isAlive() && !e.getItem().isEmpty(), pos, forward, recall);
            applyMagneticForce(ExperienceOrb.class, ExperienceOrb::isAlive, pos, forward, recall);

            // Continuously update already-carried items for higher sampling rate
            if (level() instanceof ServerLevel serverLevel) {
                for (Map.Entry<UUID, Vec3> entry : new HashMap<>(CARRIED_ITEMS).entrySet()) {
                    net.minecraft.world.entity.Entity entity = serverLevel.getEntity(entry.getKey());
                    if (entity != null && entity.isAlive() && getBoundingBox().inflate(4.0).intersects(entity.getBoundingBox())) {
                        CARRIED_ITEMS.put(entity.getUUID(), forward.add(recall));
                        CARRY_TICKS.put(entity.getUUID(), 40);
                    }
                }
            }
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!level().isClientSide) {
            Vec3 motion = getDeltaMovement();
            Vec3 forward = motion.lengthSqr() > 1.0E-4 ? motion.normalize().scale(1.0) : Vec3.ZERO;
            applyMagneticForceOnRemove(ItemEntity.class, e -> e.isAlive() && !e.getItem().isEmpty(), forward);
            applyMagneticForceOnRemove(ExperienceOrb.class, ExperienceOrb::isAlive, forward);
        }
        super.remove(reason);
    }
}
