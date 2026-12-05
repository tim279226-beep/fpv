package com.example.fpvdrone.item;

import com.example.fpvdrone.entity.DroneEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.UUID;

/** Predmety, kotorye privyazyvayutsya k dronu pravoy knopkoy (ochki, monitor, puskovaya, pult). */
public interface LinkableItem {
    String TAG = "LinkedDrone";

    @Nullable
    static UUID getLinked(ItemStack stack) {
        return stack.hasTag(TAG) && stack.getTag().hasUUID(TAG) ? stack.getTag().getUUID(TAG) : null;
    }

    static void link(ItemStack stack, DroneEntity drone) {
        stack.getOrCreateTag().putUUID(TAG, drone.getUUID());
    }

    @Nullable
    static DroneEntity findLinked(Level level, ItemStack stack) {
        UUID id = getLinked(stack);
        if (id == null) {
            return null;
        }
        if (level instanceof ServerLevel server
                && server.getEntity(id) instanceof DroneEntity drone) {
            return drone;
        }
        return null;
    }
}
