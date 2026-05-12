package com.adonis.spinningtomahawk.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class EnderSpinningTomahawkEntity extends SpinningTomahawkEntity {
    public EnderSpinningTomahawkEntity(EntityType<? extends EnderSpinningTomahawkEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void spawnTrailParticles() {
        if (tickCount % 2 == 0) {
            level().addParticle(ParticleTypes.PORTAL, getX(), getY(), getZ(),
                    (random.nextDouble() - 0.5) * 0.1,
                    (random.nextDouble() - 0.5) * 0.1,
                    (random.nextDouble() - 0.5) * 0.1);
        }
    }
}
