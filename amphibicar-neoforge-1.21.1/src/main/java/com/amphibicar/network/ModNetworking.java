package com.amphibicar.network;

import com.amphibicar.entity.AmphibiousCarEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class ModNetworking {
    private ModNetworking() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(
                CarControlPayload.TYPE,
                CarControlPayload.STREAM_CODEC,
                ModNetworking::handleCarControl
        );
    }

    private static void handleCarControl(CarControlPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            if (player != null
                    && player.getVehicle() instanceof AmphibiousCarEntity car
                    && car.getId() == payload.entityId()
                    && car.getControllingPassenger() == player) {
                car.setInput(
                        payload.forward(),
                        payload.backward(),
                        payload.left(),
                        payload.right(),
                        payload.boost()
                );
                car.setSyncedForwardSpeed(payload.forwardSpeed());
            }
        });
    }
}
