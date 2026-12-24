package dev.serinasya.hordemusic;

import dev.serinasya.hordemusic.client.MusicController;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class ClientPayloadHandler {
    private ClientPayloadHandler() {}

    public static void handle(StatePayload p, IPayloadContext ctx) {
        ctx.enqueueWork(() -> MusicController.onState(p.active(), p.distance()));
    }
}
