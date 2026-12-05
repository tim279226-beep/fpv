package com.example.fpvdrone.network;

import com.example.fpvdrone.FpvDroneMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModNetwork {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(FpvDroneMod.MODID, "main"),
            () -> VERSION, VERSION::equals, VERSION::equals);

    private static int packetId = 0;

    public static void register() {
        CHANNEL.registerMessage(packetId++, SetRangePacket.class,
                SetRangePacket::encode, SetRangePacket::decode, SetRangePacket::handle);
    }
}
