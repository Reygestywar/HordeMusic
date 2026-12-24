package dev.serinasya.hordemusic;

import net.minecraft.network.Connection;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.ConnectionData;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;
import java.util.function.Supplier;

final class Network {
    private static final String VERSION = "1";
    private static final ResourceLocation ID = new ResourceLocation(HordeMusic.MODID, "state");
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            ID, () -> VERSION,
            NetworkRegistry.acceptMissingOr(VERSION), NetworkRegistry.acceptMissingOr(VERSION));

    private Network() {}

    static void register() {
        CHANNEL.registerMessage(0, StateMessage.class, StateMessage::encode, StateMessage::decode,
                Network::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    static boolean isPresent(ServerPlayer p) {
        Connection c = p.connection.connection;
        if (c.isMemoryConnection()) return true; // singleplayer or LAN host
        // isRemotePresent() is also true for clients without the mod
        ConnectionData data = NetworkHooks.getConnectionData(c);
        return data != null && data.getChannels().containsKey(ID);
    }

    static void send(ServerPlayer p, StateMessage message) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), message);
    }

    private static void handle(StateMessage m, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> ClientMessageHandler.handle(m));
        ctx.get().setPacketHandled(true);
    }
}
