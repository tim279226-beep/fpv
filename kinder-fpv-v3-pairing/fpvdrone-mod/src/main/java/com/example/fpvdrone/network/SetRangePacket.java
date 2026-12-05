package com.example.fpvdrone.network;

import com.example.fpvdrone.entity.DroneEntity;
import com.example.fpvdrone.item.LinkableItem;
import com.example.fpvdrone.item.MonitorItem;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.network.NetworkEvent;

import java.util.List;
import java.util.function.Supplier;

/** Klient -> server: novaya dalnost polyota, vystavlennaya na monitore. */
public class SetRangePacket {
    private final int range;

    public SetRangePacket(int range) {
        this.range = range;
    }

    public static void encode(SetRangePacket pkt, FriendlyByteBuf buf) {
        buf.writeVarInt(pkt.range);
    }

    public static SetRangePacket decode(FriendlyByteBuf buf) {
        return new SetRangePacket(buf.readVarInt());
    }

    public static void handle(SetRangePacket pkt, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player == null) {
                return;
            }
            int range = Mth.clamp(pkt.range, 16, 4096);

            // pishem v monitor v rukakh i ishem ego privyazannogo drona
            DroneEntity linked = null;
            for (ItemStack s : new ItemStack[]{player.getMainHandItem(), player.getOffhandItem()}) {
                if (s.getItem() instanceof MonitorItem) {
                    s.getOrCreateTag().putInt("Range", range);
                    if (linked == null) {
                        linked = LinkableItem.findLinked(player.level(), s);
                    }
                }
            }

            if (linked != null) {
                // monitor privyazan k dronu - dalnost menyaetsya tolko u nego
                linked.setMaxRange(range);
                player.displayClientMessage(
                        Component.translatable("message.fpvdrone.range_set", range), true);
            } else {
                // privyazki net - kak i prezhde, obnovlyaem vsekh svoikh dronov ryadom
                List<DroneEntity> drones = player.level().getEntitiesOfClass(DroneEntity.class,
                        AABB.ofSize(player.position(), 256, 256, 256),
                        d -> player.getUUID().equals(d.getOwnerUuid()));
                drones.forEach(d -> d.setMaxRange(range));
                player.displayClientMessage(
                        Component.translatable("message.fpvdrone.range_set", range), true);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
