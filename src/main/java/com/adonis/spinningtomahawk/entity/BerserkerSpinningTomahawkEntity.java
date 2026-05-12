package com.adonis.spinningtomahawk.entity;

import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class BerserkerSpinningTomahawkEntity extends SpinningTomahawkEntity {
    public BerserkerSpinningTomahawkEntity(EntityType<? extends BerserkerSpinningTomahawkEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void spawnTrailParticles() {
        level().addParticle(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, 1.0f, 0.0f, 0.0f),
                getX() + (random.nextDouble() - 0.5) * 0.4,
                getY() + (random.nextDouble() - 0.5) * 0.4,
                getZ() + (random.nextDouble() - 0.5) * 0.4,
                0.0, 0.0, 0.0);
    }
}
