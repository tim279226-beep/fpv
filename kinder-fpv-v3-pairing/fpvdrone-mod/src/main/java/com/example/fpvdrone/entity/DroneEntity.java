package com.example.fpvdrone.entity;

import com.example.fpvdrone.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.UUID;

public class DroneEntity extends Entity {
    private static final EntityDataAccessor<UUID> OWNER =
            SynchedEntityData.defineId(DroneEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<BlockPos> TARGET =
            SynchedEntityData.defineId(DroneEntity.class, EntityDataSerializers.BLOCK_POS);
    private static final EntityDataAccessor<Boolean> MANUAL =
            SynchedEntityData.defineId(DroneEntity.class, EntityDataSerializers.BOOLEAN);

    private static final int AUTO_LIFETIME = 2400; // 2 minuty v avto-rezhime

    private BlockPos launchPos;
    private int maxRange = 512;
    private int lifetime = 0;

    public DroneEntity(EntityType<? extends DroneEntity> type, Level level) {
        super(type, level);
    }

    /** Parametry varianta - pereopredelyayutsya v ShahedEntity / LyutyyEntity / FP1Entity. */
    protected double getAutoSpeed()     { return 0.9D; }
    protected double getManualSpeed()   { return 1.4D; }
    protected float getExplosionPower() { return 5.0F; }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(OWNER, null);
        this.entityData.define(TARGET, BlockPos.ZERO);
        this.entityData.define(MANUAL, false);
    }

    public void setOwner(Player player) { this.entityData.set(OWNER, player.getUUID()); }
    @Nullable
    public UUID getOwnerUuid() { return this.entityData.get(OWNER); }

    public void setTarget(BlockPos pos) { this.entityData.set(TARGET, pos); }
    public BlockPos getTarget() { return this.entityData.get(TARGET); }

    public boolean isManual() { return this.entityData.get(MANUAL); }

    public int getMaxRange() { return this.maxRange; }
    public void setMaxRange(int range) { this.maxRange = Mth.clamp(range, 16, 4096); }

    @Override
    public void tick() {
        super.tick();

        // Ruchnoe FPV-upravlenie: pilot sidit na drone
        if (this.getFirstPassenger() instanceof Player pilot) {
            this.entityData.set(MANUAL, true);

            if (this.isControlledByLocalInstance()) {
                float yaw = pilot.getYRot();
                float pitch = Mth.clamp(pilot.getXRot(), -89.0F, 89.0F);
                this.setRot(yaw, pitch);
                this.yRotO = this.getYRot();
                this.xRotO = this.getXRot();

                Vec3 dir = pilot.getLookAngle();
                Vec3 right = new Vec3(-dir.z, 0.0D, dir.x);
                Vec3 move = dir.scale(pilot.zza).add(right.scale(pilot.xxa));
                if (move.lengthSqr() > 1.0E-6D) {
                    move = move.normalize().scale(getManualSpeed());
                } else {
                    move = Vec3.ZERO; // zavisanie
                }
                this.setDeltaMovement(move);
                this.move(MoverType.SELF, this.getDeltaMovement());
                this.setDeltaMovement(Vec3.ZERO);
            }

            if (!this.level().isClientSide) {
                this.checkWorldBorder();
            }
            return;
        }

        if (this.level().isClientSide) {
            return;
        }

        // Avto-rezhim: letim k zadannoy tseli
        BlockPos target = this.entityData.get(TARGET);
        Vec3 center = Vec3.atCenterOf(target);
        Vec3 toTarget = center.subtract(this.position());

        if (toTarget.lengthSqr() < 4.0D) { // doshli do tseli
            this.explode();
            return;
        }

        float yaw = (float) (Mth.atan2(-toTarget.x, toTarget.z) * (180.0D / Math.PI));
        float pitch = (float) (-Mth.atan2(toTarget.y,
                Math.sqrt(toTarget.x * toTarget.x + toTarget.z * toTarget.z)) * (180.0D / Math.PI));
        this.setRot(yaw, Mth.clamp(pitch, -89.0F, 89.0F));

        this.setDeltaMovement(toTarget.normalize().scale(getAutoSpeed()));
        this.move(MoverType.SELF, this.getDeltaMovement());

        if (!this.level().getBlockState(this.blockPosition()).isAir()) { // vrezalis
            this.explode();
            return;
        }

        this.lifetime++;
        if (this.lifetime > AUTO_LIFETIME) {
            this.explode();
            return;
        }

        // dalnost iz monitora: prevysil - samounichtozhilsya
        if (this.launchPos != null
                && this.position().distanceTo(Vec3.atCenterOf(this.launchPos)) > this.maxRange) {
            this.explode();
            return;
        }

        this.checkWorldBorder();
    }

    private void checkWorldBorder() {
        Level level = this.level();
        boolean outsideXZ = !level.getWorldBorder().isWithinBounds(this.getX(), this.getZ());
        boolean outsideY = this.getY() < (double) level.getMinBuildHeight() - 64.0D
                || this.getY() > (double) level.getMaxBuildHeight();
        if (outsideXZ || outsideY) {
            this.explode();
        }
    }

    public void explode() {
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                ModSounds.DRONE_EXPLOSION.get(), SoundSource.PLAYERS, 3.0F, 1.0F);
        this.level().explode(this, this.getX(), this.getY(), this.getZ(),
                getExplosionPower(), Level.ExplosionInteraction.TNT);
        this.discard();
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        if (!this.level().isClientSide) {
            this.entityData.set(MANUAL, false);
            Vec3 dir = this.getLookAngle();
            this.entityData.set(TARGET, BlockPos.containing(this.position().add(dir.scale(64))));
            this.launchPos = BlockPos.containing(this.position());
            this.lifetime = 0;
        }
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getFirstPassenger() == null;
    }

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        return this.getFirstPassenger() instanceof Player player ? player : null;
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        if (this.launchPos != null) {
            tag.putLong("LaunchPos", this.launchPos.asLong());
        }
        tag.putInt("MaxRange", this.maxRange);
        tag.putLong("Target", this.entityData.get(TARGET).asLong());
        tag.putBoolean("Manual", this.entityData.get(MANUAL));
        if (this.entityData.get(OWNER) != null) {
            tag.putUUID("Owner", this.entityData.get(OWNER));
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains("LaunchPos")) {
            this.launchPos = BlockPos.of(tag.getLong("LaunchPos"));
        }
        this.maxRange = tag.contains("MaxRange") ? tag.getInt("MaxRange") : 512;
        this.entityData.set(TARGET, BlockPos.of(tag.getLong("Target")));
        this.entityData.set(MANUAL, tag.getBoolean("Manual"));
        if (tag.hasUUID("Owner")) {
            this.entityData.set(OWNER, tag.getUUID("Owner"));
        }
    }
}
