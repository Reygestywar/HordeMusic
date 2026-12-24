package dev.serinasya.hordemusic.client;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;

public final class ClientInit {
    private ClientInit() {}

    public static void init(IEventBus modBus) {
        modBus.addListener(ConfigPack::onAddPacks);
        MinecraftForge.EVENT_BUS.addListener(MusicController::onClientTick);
        MinecraftForge.EVENT_BUS.addListener(MusicController::onPlaySound);
        MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> MusicController.hardStop());
    }
}
