package com.example.fpvdrone.item;

import com.example.fpvdrone.entity.DroneEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.Comparator;
import java.util.List;

public class GogglesItem extends Item implements LinkableItem {
    public GogglesItem(Properties props) {
        super(props);
    }

    /** PKM po ochkam - vkhod v FPV-rezhim. Esli ochki privyazany k dronu - podklyuchaemssya k nemu. */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            if (player.getVehicle() instanceof DroneEntity) {
                player.displayClientMessage(Component.translatable("message.fpvdrone.already"), true);
                return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
            }

            DroneEntity target = LinkableItem.findLinked(level, stack);

            if (target == null) {
                // privyazki net (ili dron razbitsya) - berem blizhayshiy svobodnyy svoy dron
                List<DroneEntity> drones = level.getEntitiesOfClass(DroneEntity.class,
                        AABB.ofSize(player.position(), 256, 256, 256),
                        d -> player.getUUID().equals(d.getOwnerUuid()) && d.getFirstPassenger() == null);
                drones.sort(Comparator.comparingDouble(d -> d.distanceToSqr(player)));
                target = drones.isEmpty() ? null : drones.get(0);
            }

            if (target == null) {
                player.displayClientMessage(Component.translatable("message.fpvdrone.no_drone"), true);
            } else if (target.getFirstPassenger() != null) {
                player.displayClientMessage(Component.translatable("message.fpvdrone.already"), true);
            } else {
                player.startRiding(target, true);
                player.displayClientMessage(Component.translatable("message.fpvdrone.piloting"), true);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
