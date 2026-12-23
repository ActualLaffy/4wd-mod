package com.amphibicar.network;

import com.amphibicar.AmphibiCarMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record CarControlPayload(int entityId, byte inputFlags, float forwardSpeed) implements CustomPacketPayload {
    public static final Type<CarControlPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(AmphibiCarMod.MODID, "car_control"));

    public static final StreamCodec<ByteBuf, CarControlPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, CarControlPayload::entityId,
            ByteBufCodecs.BYTE, CarControlPayload::inputFlags,
            ByteBufCodecs.FLOAT, CarControlPayload::forwardSpeed,
            CarControlPayload::new
    );

    public static CarControlPayload of(int entityId, boolean forward, boolean backward, boolean left, boolean right, boolean boost, float forwardSpeed) {
        byte flags = 0;
        if (forward)  flags |= 1;
        if (backward) flags |= 1 << 1;
        if (left)     flags |= 1 << 2;
        if (right)    flags |= 1 << 3;
        if (boost)    flags |= 1 << 4;
        return new CarControlPayload(entityId, flags, forwardSpeed);
    }

    public boolean forward()  { return (inputFlags & 1) != 0; }
    public boolean backward() { return (inputFlags & (1 << 1)) != 0; }
    public boolean left()     { return (inputFlags & (1 << 2)) != 0; }
    public boolean right()    { return (inputFlags & (1 << 3)) != 0; }
    public boolean boost()    { return (inputFlags & (1 << 4)) != 0; }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
