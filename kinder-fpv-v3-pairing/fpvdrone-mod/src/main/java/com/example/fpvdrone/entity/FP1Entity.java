package com.example.fpvdrone.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** FP-1: universalnaya srednyaya model. */
public class FP1Entity extends DroneEntity {
    public FP1Entity(EntityType<? extends DroneEntity> type, Level level) {
        super(type, level);
    }

    @Override protected double getAutoSpeed()     { return 0.9D; }
    @Override protected double getManualSpeed()   { return 1.4D; }
    @Override protected float getExplosionPower() { return 5.0F; }
}
