package com.example.fpvdrone.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** Lyutyy: malenkiy, ochen bystryy FPV-kamikadze. */
public class LyutyyEntity extends DroneEntity {
    public LyutyyEntity(EntityType<? extends DroneEntity> type, Level level) {
        super(type, level);
    }

    @Override protected double getAutoSpeed()     { return 1.2D; }
    @Override protected double getManualSpeed()   { return 1.8D; }
    @Override protected float getExplosionPower() { return 4.0F; }
}
