package com.adonis.spinningtomahawk.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class FrostSpinningTomahawkEntity extends SpinningTomahawkEntity {
    public FrostSpinningTomahawkEntity(EntityType<? extends FrostSpinningTomahawkEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void spawnTrailParticles() {
        if (tickCount % 2 == 0) {
            level().addParticle(ParticleTypes.SNOWFLAKE, getX(), getY(), getZ(), 0.0, 0.0, 0.0);
        }
    }
}
