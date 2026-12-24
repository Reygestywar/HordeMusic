package dev.serinasya.hordemusic;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record StatePayload(boolean active, float distance) implements CustomPacketPayload {
    public static final Type<StatePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(HordeMusic.MODID, "state"));
    public static final StreamCodec<RegistryFriendlyByteBuf, StatePayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, StatePayload::active,
            ByteBufCodecs.FLOAT, StatePayload::distance,
            StatePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
