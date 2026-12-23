package com.amphibicar.client;

import com.amphibicar.AmphibiCarMod;
import com.amphibicar.entity.AmphibiousCarEntity;
import com.amphibicar.network.CarControlPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = AmphibiCarMod.MODID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class ClientInputHandler {
    private ClientInputHandler() {}

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.isPaused()) return;

        if (player.getVehicle() instanceof AmphibiousCarEntity car && car.getControllingPassenger() == player) {
            boolean forward = player.input.up;
            boolean backward = player.input.down;
            boolean left = player.input.left;
            boolean right = player.input.right;
            boolean boost = player.input.jumping;

            car.setInput(forward, backward, left, right, boost);
            PacketDistributor.sendToServer(CarControlPayload.of(
                    car.getId(),
                    forward,
                    backward,
                    left,
                    right,
                    boost,
                    car.getCurrentForwardSpeed()
            ));
        }
    }
}
