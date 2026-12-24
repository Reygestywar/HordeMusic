package dev.serinasya.hordemusic.client;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.common.NeoForge;

public final class ClientInit {
    private ClientInit() {}

    public static void init(IEventBus modBus) {
        modBus.addListener(ConfigPack::onAddPacks);
        NeoForge.EVENT_BUS.addListener(MusicController::onClientTick);
        NeoForge.EVENT_BUS.addListener(MusicController::onPlaySound);
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> MusicController.hardStop());
    }
}
