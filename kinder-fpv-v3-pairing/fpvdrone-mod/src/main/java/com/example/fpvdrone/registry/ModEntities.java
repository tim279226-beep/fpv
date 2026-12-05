package com.example.fpvdrone.registry;

import com.example.fpvdrone.FpvDroneMod;
import com.example.fpvdrone.entity.FP1Entity;
import com.example.fpvdrone.entity.LyutyyEntity;
import com.example.fpvdrone.entity.ShahedEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, FpvDroneMod.MODID);

    public static final RegistryObject<EntityType<ShahedEntity>> SHAHED =
            ENTITIES.register("shahed", () -> EntityType.Builder
                    .<ShahedEntity>of(ShahedEntity::new, MobCategory.MISC)
                    .sized(1.2F, 0.8F)
                    .clientTrackingRange(64)
                    .build("shahed"));

    public static final RegistryObject<EntityType<LyutyyEntity>> LYUTYY =
            ENTITIES.register("lyutyy", () -> EntityType.Builder
                    .<LyutyyEntity>of(LyutyyEntity::new, MobCategory.MISC)
                    .sized(0.6F, 0.4F)
                    .clientTrackingRange(64)
                    .build("lyutyy"));

    public static final RegistryObject<EntityType<FP1Entity>> FP1 =
            ENTITIES.register("fp1", () -> EntityType.Builder
                    .<FP1Entity>of(FP1Entity::new, MobCategory.MISC)
                    .sized(0.9F, 0.5F)
                    .clientTrackingRange(64)
                    .build("fp1"));
}
