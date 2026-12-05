package com.example.fpvdrone.item;

import com.example.fpvdrone.entity.DroneEntity;
import com.example.fpvdrone.registry.ModSounds;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.function.Supplier;

public class LauncherItem extends Item implements LinkableItem {
    private final Supplier<? extends net.minecraft.world.entity.EntityType<? extends DroneEntity>> type;

    public LauncherItem(Properties props,
                        Supplier<? extends net.minecraft.world.entity.EntityType<? extends DroneEntity>> type) {
        super(props);
        this.type = type;
    }

    /** PKM po puskovoy - zapusk drona etogo varianta v blok, na kotoryy vy smotrite. */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide) {
            DroneEntity drone = (DroneEntity) this.type.get().create(level);

            Vec3 look = player.getLookAngle();
            drone.setPos(player.getX() + look.x * 2, player.getEyeY() + 0.2D, player.getZ() + look.z * 2);
            drone.setOwner(player);
            drone.setMaxRange(readMonitorRange(player));

            BlockHitResult hit = level.clip(new ClipContext(
                    player.getEyePosition(),
                    player.getEyePosition().add(look.scale(150)),
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            drone.setTarget(hit.getBlockPos());

            level.addFreshEntity(drone);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.DRONE_LAUNCH.get(), SoundSource.PLAYERS, 2.0F, 1.0F);
            stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    /** Dalnost beretsya iz monitora v inventare, esli on est. */
    private static int readMonitorRange(Player player) {
        for (ItemStack s : player.getInventory().items) {
            if (s.getItem() instanceof MonitorItem) {
                int r = s.getOrCreateTag().getInt("Range");
                return r > 0 ? r : 512;
            }
        }
        return 512;
    }
}
