package dev.serinasya.hordemusic;

import dev.serinasya.hordemusic.client.MusicController;

final class ClientMessageHandler {
    private ClientMessageHandler() {}

    static void handle(StateMessage m) {
        MusicController.onState(m.active(), m.distance());
    }
}
