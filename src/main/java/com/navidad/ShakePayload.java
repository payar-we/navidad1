package com.navidad;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Mensaje servidor -> cliente: hace temblar un poco la pantalla. */
public record ShakePayload(int ticks, float strength) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ShakePayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(NavidadMod.MOD_ID, "shake"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ShakePayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ShakePayload::ticks,
            ByteBufCodecs.FLOAT, ShakePayload::strength,
            ShakePayload::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
