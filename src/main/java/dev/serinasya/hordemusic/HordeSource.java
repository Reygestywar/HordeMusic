package dev.serinasya.hordemusic;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;

public interface HordeSource {
    String name();

    boolean isActive(MinecraftServer server, ServerPlayer player);

    boolean isHordeMob(Mob mob);
}
