package dev.serinasya.hordemusic;

import net.minecraft.network.FriendlyByteBuf;

public record StateMessage(boolean active, float distance) {
    static void encode(StateMessage m, FriendlyByteBuf buf) {
        buf.writeBoolean(m.active);
        buf.writeFloat(m.distance);
    }

    static StateMessage decode(FriendlyByteBuf buf) {
        return new StateMessage(buf.readBoolean(), buf.readFloat());
    }
}
