package com.example.fpvdrone.client;

import net.minecraft.client.Minecraft;

/** Клиентские хелперы, вызываются только на стороне клиента. */
public final class ClientHooks {
    private ClientHooks() {
    }

    public static void openRangeScreen(int currentRange) {
        Minecraft.getInstance().setScreen(new RangeScreen(currentRange));
    }
}
