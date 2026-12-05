package com.example.fpvdrone;

import com.example.fpvdrone.client.DroneModel;
import com.example.fpvdrone.client.DroneRenderer;
import com.example.fpvdrone.network.ModNetwork;
import com.example.fpvdrone.registry.ModEntities;
import com.example.fpvdrone.registry.ModItems;
import com.example.fpvdrone.registry.ModSounds;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(FpvDroneMod.MODID)
public class FpvDroneMod {
    public static final String MODID = "fpvdrone";

    public FpvDroneMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.ITEMS.register(bus);
        ModSounds.SOUNDS.register(bus);
        ModEntities.ENTITIES.register(bus);
        ModNetwork.register();

        if (FMLEnvironment.dist == Dist.CLIENT) {
            bus.addListener(this::registerRenderers);
            bus.addListener(this::registerLayers);
        }
    }

    private void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.SHAHED.get(),
                ctx -> new DroneRenderer(ctx, "shahed", 1.6F));
        event.registerEntityRenderer(ModEntities.LYUTYY.get(),
                ctx -> new DroneRenderer(ctx, "lyutyy", 0.85F));
        event.registerEntityRenderer(ModEntities.FP1.get(),
                ctx -> new DroneRenderer(ctx, "fp1", 1.0F));
    }

    private void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(DroneModel.LAYER_LOCATION, DroneModel::createBodyLayer);
    }
}
