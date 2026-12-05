package com.example.fpvdrone.client;

import com.example.fpvdrone.network.ModNetwork;
import com.example.fpvdrone.network.SetRangePacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/** Экран монитора: кнопками задаём дальность полёта дронов. */
public class RangeScreen extends Screen {
    private static final int MIN = 16;
    private static final int MAX = 4096;

    private int range;

    public RangeScreen(int currentRange) {
        super(Component.translatable("screen.fpvdrone.range"));
        this.range = Mth.clamp(currentRange <= 0 ? 512 : currentRange, MIN, MAX);
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int y = this.height / 2 - 30;

        addRenderableWidget(Button.builder(Component.literal("-100"), b -> change(-100))
                .bounds(cx - 170, y, 50, 20).build());
        addRenderableWidget(Button.builder(Component.literal("-10"), b -> change(-10))
                .bounds(cx - 115, y, 45, 20).build());
        addRenderableWidget(Button.builder(Component.literal("+10"), b -> change(10))
                .bounds(cx + 70, y, 45, 20).build());
        addRenderableWidget(Button.builder(Component.literal("+100"), b -> change(100))
                .bounds(cx + 120, y, 50, 20).build());

        addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> {
            ModNetwork.CHANNEL.sendToServer(new SetRangePacket(this.range));
            this.onClose();
        }).bounds(cx - 60, y + 50, 120, 20).build());
    }

    private void change(int delta) {
        this.range = Mth.clamp(this.range + delta, MIN, MAX);
    }

    @Override
    public void render(GuiGraphics gui, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(gui);
        gui.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 60, 0xFFFFFF);
        gui.drawCenteredString(this.font,
                Component.literal(this.range + " блоков"), this.width / 2, this.height / 2 + 5, 0x55FF55);
        super.render(mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
