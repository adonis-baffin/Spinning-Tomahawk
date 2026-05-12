package com.adonis.spinningtomahawk.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class BlastSpinningTomahawkEntity extends SpinningTomahawkEntity {
    public BlastSpinningTomahawkEntity(EntityType<? extends BlastSpinningTomahawkEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void spawnTrailParticles() {
        if (random.nextInt(3) == 0) {
            level().addParticle(ParticleTypes.LAVA, getX(), getY(), getZ(), 0.0, 0.0, 0.0);
        }
    }
}
