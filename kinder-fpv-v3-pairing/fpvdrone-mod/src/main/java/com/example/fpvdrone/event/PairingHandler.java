package com.example.fpvdrone.event;

import com.example.fpvdrone.FpvDroneMod;
import com.example.fpvdrone.entity.DroneEntity;
import com.example.fpvdrone.item.LinkableItem;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Privyazka priborov (ochki, monitor, puskovaya, pult) k dronu: PKM po dronu. */
@Mod.EventBusSubscriber(modid = FpvDroneMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class PairingHandler {

    @SubscribeEvent
    public static void onDroneClick(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getTarget() instanceof DroneEntity drone)) {
            return;
        }
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof LinkableItem)) {
            return;
        }

        Player player = event.getEntity();
        if (!event.getLevel().isClientSide()) {
            LinkableItem.link(stack, drone);
            player.displayClientMessage(
                    Component.translatable("message.fpvdrone.linked", drone.getName()), true);
        }

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        player.swing(event.getHand(), true);
    }
}
