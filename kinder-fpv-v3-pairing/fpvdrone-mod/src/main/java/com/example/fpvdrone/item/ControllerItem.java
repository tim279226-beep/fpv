package com.example.fpvdrone.item;

import com.example.fpvdrone.entity.DroneEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class ControllerItem extends Item implements LinkableItem {
    public ControllerItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            Vec3 look = player.getLookAngle();
            BlockHitResult hit = level.clip(new ClipContext(
                    player.getEyePosition(),
                    player.getEyePosition().add(look.scale(150)),
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            BlockPos target = hit.getBlockPos();

            DroneEntity linked = LinkableItem.findLinked(level, stack);
            if (linked != null) {
                linked.setTarget(target);
                player.displayClientMessage(
                        Component.translatable("message.fpvdrone.retarget_one"), true);
            } else {
                List<DroneEntity> drones = level.getEntitiesOfClass(DroneEntity.class,
                        AABB.ofSize(player.position(), 128, 128, 128),
                        d -> player.getUUID().equals(d.getOwnerUuid()));
                drones.forEach(d -> d.setTarget(target));
                player.displayClientMessage(
                        Component.translatable("message.fpvdrone.retarget_all", drones.size()), true);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
