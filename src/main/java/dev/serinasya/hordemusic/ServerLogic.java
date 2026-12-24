package dev.serinasya.hordemusic;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public final class ServerLogic {
    private static final int INTERVAL = 10;
    private static final double SEARCH_RADIUS = 160.0;
    private static final List<HordeSource> SOURCES = new CopyOnWriteArrayList<>();
    private static final Set<UUID> ACTIVE = ConcurrentHashMap.newKeySet();
    private static final Set<UUID> WARNED = ConcurrentHashMap.newKeySet();

    private static final Set<String> FAILED = ConcurrentHashMap.newKeySet();

    private ServerLogic() {}

    static void register(HordeSource s) {
        SOURCES.add(s);
        HordeMusic.LOG.info("[HordeMusic] Event source registered: {}", s.name());
    }

    static boolean hasSources() { return !SOURCES.isEmpty(); }

    static void onServerTick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || SOURCES.isEmpty()) return;
        MinecraftServer server = e.getServer();
        if (server.getTickCount() % INTERVAL != 0) return;
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            try {
                update(server, p);
            } catch (RuntimeException ex) {
                warnOnce(p, "Skipping the horde state for {} this tick: {}", ex.toString());
            }
        }
    }

    private static void update(MinecraftServer server, ServerPlayer p) {
        UUID id = p.getUUID();
        boolean on = isHordeActive(server, p);
        boolean was = ACTIVE.contains(id);

        if (!canReceive(p)) {
            if (on) warnOnce(p, "{} cannot receive the horde music state yet (still joining, or no Horde Music on the client). Will retry.", null);
            if (!on && was) ACTIVE.remove(id);
            return;
        }

        if (on) {
            // resent every poll so players who rejoin mid-horde get it too
            if (send(p, new StateMessage(true, nearestHordeMob(p)))) ACTIVE.add(id);
            else ACTIVE.remove(id);
        } else if (was) {
            ACTIVE.remove(id);
            send(p, new StateMessage(false, 0f));
        }
    }

    private static boolean isHordeActive(MinecraftServer server, ServerPlayer p) {
        for (HordeSource s : SOURCES) {
            try {
                if (s.isActive(server, p)) return true;
            } catch (Throwable t) { sourceFailed(s, t); }
        }
        return false;
    }

    private static boolean canReceive(ServerPlayer p) {
        return p.connection != null
                && !p.hasDisconnected()
                && Network.isPresent(p);
    }

    private static boolean send(ServerPlayer p, StateMessage message) {
        try {
            Network.send(p, message);
            WARNED.remove(p.getUUID());
            return true;
        } catch (RuntimeException ex) {
            warnOnce(p, "Could not send the horde music state to {}: {}", ex.toString());
            return false;
        }
    }

    private static void warnOnce(ServerPlayer p, String text, String detail) {
        if (!WARNED.add(p.getUUID())) return;
        String name = p.getGameProfile().getName();
        if (detail == null) HordeMusic.LOG.warn("[HordeMusic] " + text, name);
        else HordeMusic.LOG.warn("[HordeMusic] " + text, name, detail);
    }

    private static void sourceFailed(HordeSource s, Throwable t) {
        if (FAILED.add(s.name())) HordeMusic.LOG.error("[HordeMusic] Cannot read the horde state of {}. Is this version supported?", s.name(), t);
    }

    static void forget(ServerPlayer p) {
        ACTIVE.remove(p.getUUID());
        WARNED.remove(p.getUUID());
    }

    private static float nearestHordeMob(ServerPlayer p) {
        AABB box = p.getBoundingBox().inflate(SEARCH_RADIUS);
        double best = Double.MAX_VALUE;
        for (Mob m : p.level().getEntitiesOfClass(Mob.class, box)) {
            if (!m.isAlive()) continue;
            double d = m.distanceToSqr(p);
            if (d >= best) continue;
            for (HordeSource s : SOURCES) {
                boolean hit;
                try { hit = s.isHordeMob(m); } catch (Throwable t) { hit = false; sourceFailed(s, t); }
                if (hit) { best = d; break; }
            }
        }
        return best == Double.MAX_VALUE ? Float.MAX_VALUE : (float) Math.sqrt(best);
    }
}
