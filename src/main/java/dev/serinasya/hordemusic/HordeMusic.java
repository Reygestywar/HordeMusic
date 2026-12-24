package dev.serinasya.hordemusic;

import com.mojang.logging.LogUtils;
import dev.serinasya.hordemusic.client.ClientConfig;
import dev.serinasya.hordemusic.client.ClientInit;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

@Mod(HordeMusic.MODID)
public class HordeMusic {
    public static final String MODID = "hordemusic";
    public static final Logger LOG = LogUtils.getLogger();

    public HordeMusic() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener(HordeMusic::commonSetup);
        MinecraftForge.EVENT_BUS.addListener(ServerLogic::onServerTick);
        MinecraftForge.EVENT_BUS.addListener(HordeMusic::onLogout);
        Network.register();
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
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

    private static void onLogout(PlayerEvent.PlayerLoggedOutEvent e) {
        if (e.getEntity() instanceof ServerPlayer sp) ServerLogic.forget(sp);
    }
}
