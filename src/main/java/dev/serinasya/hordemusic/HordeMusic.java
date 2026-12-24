package dev.serinasya.hordemusic;

import com.mojang.logging.LogUtils;
import dev.serinasya.hordemusic.client.ClientInit;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.slf4j.Logger;

@Mod(HordeMusic.MODID)
public class HordeMusic {
    public static final String MODID = "hordemusic";
    public static final Logger LOG = LogUtils.getLogger();
    public static final ResourceLocation HORDE_MARKER = ResourceLocation.fromNamespaceAndPath("hordes", "horde_range");

    public HordeMusic(IEventBus modBus, ModContainer container) {
        modBus.addListener(HordeMusic::registerPayloads);
        modBus.addListener(HordeMusic::commonSetup);
        NeoForge.EVENT_BUS.addListener(ServerLogic::onServerTick);
        NeoForge.EVENT_BUS.addListener(HordeMusic::onLogout);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            container.registerConfig(ModConfig.Type.CLIENT, dev.serinasya.hordemusic.client.ClientConfig.SPEC);
            ClientInit.init(modBus);
        }
    }

    private static void commonSetup(FMLCommonSetupEvent e) {
        e.enqueueWork(() -> {
            if (ModList.get().isLoaded("hordes")) ServerLogic.register(new HordesSource());
            if (!ServerLogic.hasSources()) {
                LOG.warn("[HordeMusic] The Hordes is not installed. This mod will do nothing.");
            }
        });
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent e) {
        e.registrar("1").optional().playToClient(StatePayload.TYPE, StatePayload.CODEC, ClientPayloadHandler::handle);
    }

    private static void onLogout(PlayerEvent.PlayerLoggedOutEvent e) {
        if (e.getEntity() instanceof ServerPlayer sp) ServerLogic.forget(sp);
    }
}
