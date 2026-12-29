package dev.serinasya.hordemusic;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.smileycorp.hordes.hordeevent.capability.HordeEvent;
import net.smileycorp.hordes.hordeevent.capability.HordeSavedData;

import java.util.UUID;

final class HordesSource implements HordeSource {
    private static final UUID HORDE_MARKER = UUID.fromString("51cfe045-4248-409e-be37-556d67de4b97");

    @Override public String name() { return "The Hordes"; }

    @Override
    public boolean isActive(MinecraftServer server, ServerPlayer player) {
        ServerLevel overworld = server.overworld();
        // The Hordes pauses the event while the player is in another dimension
        if (overworld == null || player.serverLevel() != overworld) return false;
        HordeEvent ev = HordeSavedData.getData(overworld).getEvent(player);
        return ev != null && ev.isActive(player);
    }

    @Override
    public boolean isHordeMob(Mob mob) {
        AttributeInstance inst = mob.getAttribute(Attributes.FOLLOW_RANGE);
        return inst != null && inst.getModifier(HORDE_MARKER) != null;
    }
}
