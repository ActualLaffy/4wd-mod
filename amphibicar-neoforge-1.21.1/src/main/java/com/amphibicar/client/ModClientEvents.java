package com.amphibicar.client;

import com.amphibicar.AmphibiCarMod;
import com.amphibicar.client.model.AmphibiousCarModel;
import com.amphibicar.client.renderer.AmphibiousCarRenderer;
import com.amphibicar.registry.ModEntities;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = AmphibiCarMod.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ModClientEvents {
    private ModClientEvents() {}

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.AMPHIBIOUS_CAR.get(), AmphibiousCarRenderer::new);
    }

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(AmphibiousCarModel.LAYER_LOCATION, AmphibiousCarModel::createBodyLayer);
    }
}
