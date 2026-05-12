package com.adonis.spinningtomahawk;

import com.adonis.spinningtomahawk.entity.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, SpinningTomahawkMod.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<SpinningTomahawkEntity>> SPINNING_TOMAHAWK = ENTITIES.register("spinning_tomahawk",
            () -> EntityType.Builder.<SpinningTomahawkEntity>of(SpinningTomahawkEntity::new, MobCategory.MISC)
                    .sized(0.5f, 0.5f)
                    .clientTrackingRange(8)
                    .updateInterval(1)
                    .build("spinning_tomahawk"));

    public static final DeferredHolder<EntityType<?>, EntityType<FrostSpinningTomahawkEntity>> FROST_SPINNING_TOMAHAWK = ENTITIES.register("frost_spinning_tomahawk",
            () -> EntityType.Builder.<FrostSpinningTomahawkEntity>of(FrostSpinningTomahawkEntity::new, MobCategory.MISC)
                    .sized(0.5f, 0.5f)
                    .clientTrackingRange(8)
                    .updateInterval(1)
                    .build("frost_spinning_tomahawk"));

    public static final DeferredHolder<EntityType<?>, EntityType<EnderSpinningTomahawkEntity>> ENDER_SPINNING_TOMAHAWK = ENTITIES.register("ender_spinning_tomahawk",
            () -> EntityType.Builder.<EnderSpinningTomahawkEntity>of(EnderSpinningTomahawkEntity::new, MobCategory.MISC)
                    .sized(0.5f, 0.5f)
                    .clientTrackingRange(8)
                    .updateInterval(1)
                    .build("ender_spinning_tomahawk"));

    public static final DeferredHolder<EntityType<?>, EntityType<BerserkerSpinningTomahawkEntity>> BERSERKER_SPINNING_TOMAHAWK = ENTITIES.register("berserker_spinning_tomahawk",
            () -> EntityType.Builder.<BerserkerSpinningTomahawkEntity>of(BerserkerSpinningTomahawkEntity::new, MobCategory.MISC)
                    .sized(0.5f, 0.5f)
                    .clientTrackingRange(8)
                    .updateInterval(1)
                    .build("berserker_spinning_tomahawk"));

    public static final DeferredHolder<EntityType<?>, EntityType<MagneticSpinningTomahawkEntity>> MAGNETIC_SPINNING_TOMAHAWK = ENTITIES.register("magnetic_spinning_tomahawk",
            () -> EntityType.Builder.<MagneticSpinningTomahawkEntity>of(MagneticSpinningTomahawkEntity::new, MobCategory.MISC)
                    .sized(0.5f, 0.5f)
                    .clientTrackingRange(8)
                    .updateInterval(1)
                    .build("magnetic_spinning_tomahawk"));

    public static final DeferredHolder<EntityType<?>, EntityType<BlastSpinningTomahawkEntity>> BLAST_SPINNING_TOMAHAWK = ENTITIES.register("blast_spinning_tomahawk",
            () -> EntityType.Builder.<BlastSpinningTomahawkEntity>of(BlastSpinningTomahawkEntity::new, MobCategory.MISC)
                    .sized(0.5f, 0.5f)
                    .clientTrackingRange(8)
                    .updateInterval(1)
                    .build("blast_spinning_tomahawk"));

    public static final DeferredHolder<EntityType<?>, EntityType<UltimateSpinningTomahawkEntity>> ULTIMATE_SPINNING_TOMAHAWK = ENTITIES.register("ultimate_spinning_tomahawk",
            () -> EntityType.Builder.<UltimateSpinningTomahawkEntity>of(UltimateSpinningTomahawkEntity::new, MobCategory.MISC)
                    .sized(0.5f, 0.5f)
                    .clientTrackingRange(8)
                    .updateInterval(1)
                    .build("ultimate_spinning_tomahawk"));
}
