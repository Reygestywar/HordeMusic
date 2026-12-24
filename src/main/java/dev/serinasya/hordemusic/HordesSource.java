package dev.serinasya.hordemusic;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.smileycorp.hordes.hordeevent.capability.HordeEvent;
import net.smileycorp.hordes.hordeevent.capability.HordeSavedData;

final class HordesSource implements HordeSource {
    @Override public String name() { return "The Hordes"; }

    @Override
    public boolean isActive(MinecraftServer server, ServerPlayer player) {
        ServerLevel overworld = server.overworld();
        if (overworld == null) return false;
        HordeEvent ev = HordeSavedData.getData(overworld).getEvent(player);
        return ev != null && ev.isActive();
    }

    @Override
    public boolean isHordeMob(Mob mob) {
        AttributeInstance inst = mob.getAttribute(Attributes.FOLLOW_RANGE);
        return inst != null && inst.hasModifier(HordeMusic.HORDE_MARKER);
    }
}
