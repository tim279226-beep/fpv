package com.example.fpvdrone.registry;

import com.example.fpvdrone.FpvDroneMod;
import com.example.fpvdrone.item.ControllerItem;
import com.example.fpvdrone.item.GogglesItem;
import com.example.fpvdrone.item.LauncherItem;
import com.example.fpvdrone.item.MonitorItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, FpvDroneMod.MODID);

    // Tri puskovye - po odnoy na kazhdyy variant drona
    public static final RegistryObject<Item> LAUNCHER_SHAHED =
            ITEMS.register("launcher_shahed", () -> new LauncherItem(
                    new Item.Properties().durability(64), () -> ModEntities.SHAHED.get()));
    public static final RegistryObject<Item> LAUNCHER_LYUTYY =
            ITEMS.register("launcher_lyutyy", () -> new LauncherItem(
                    new Item.Properties().durability(64), () -> ModEntities.LYUTYY.get()));
    public static final RegistryObject<Item> LAUNCHER_FP1 =
            ITEMS.register("launcher_fp1", () -> new LauncherItem(
                    new Item.Properties().durability(64), () -> ModEntities.FP1.get()));

    // Staraya puskovaya ostayetsya dlya sovmestimosti so starymi mirami (zapuskaet FP-1)
    public static final RegistryObject<Item> LAUNCHER =
            ITEMS.register("launcher", () -> new LauncherItem(
                    new Item.Properties().durability(64), () -> ModEntities.FP1.get()));

    public static final RegistryObject<Item> MONITOR =
            ITEMS.register("monitor", () -> new MonitorItem(new Item.Properties()));

    public static final RegistryObject<Item> GOGGLES =
            ITEMS.register("goggles", () -> new GogglesItem(new Item.Properties()));

    public static final RegistryObject<Item> CONTROLLER =
            ITEMS.register("controller", () -> new ControllerItem(new Item.Properties()));
}
