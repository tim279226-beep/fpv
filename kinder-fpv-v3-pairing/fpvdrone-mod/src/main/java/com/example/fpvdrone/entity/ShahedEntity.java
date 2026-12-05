package com.example.fpvdrone.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** Shahed-Vara: krupnyy, medlennyy, ochen moshchnyy zaryad. */
public class ShahedEntity extends DroneEntity {
    public ShahedEntity(EntityType<? extends DroneEntity> type, Level level) {
        super(type, level);
    }

    @Override protected double getAutoSpeed()     { return 0.7D; }
    @Override protected double getManualSpeed()   { return 1.0D; }
    @Override protected float getExplosionPower() { return 6.0F; }
}
