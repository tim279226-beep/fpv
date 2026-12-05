package com.example.fpvdrone.registry;

import com.example.fpvdrone.FpvDroneMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, FpvDroneMod.MODID);

    public static final RegistryObject<SoundEvent> DRONE_LAUNCH =
            SOUNDS.register("drone_launch", () -> SoundEvent.createVariableRangeEvent(
                    new ResourceLocation(FpvDroneMod.MODID, "drone_launch")));

    public static final RegistryObject<SoundEvent> DRONE_EXPLOSION =
            SOUNDS.register("drone_explosion", () -> SoundEvent.createVariableRangeEvent(
                    new ResourceLocation(FpvDroneMod.MODID, "drone_explosion")));
}
