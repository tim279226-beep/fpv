package com.example.fpvdrone.item;

import com.example.fpvdrone.client.ClientHooks;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

public class MonitorItem extends Item implements LinkableItem {
    public MonitorItem(Properties props) {
        super(props);
    }

    /** PKM po monitoru - ekran nastroyki dalnosti polyota. */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> ClientHooks.openRangeScreen(stack.getOrCreateTag().getInt("Range")));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
