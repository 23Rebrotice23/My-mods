package com.btr;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

/** Temporary particle markers for the chalk and beacon. Cleared when the server stops. */
public final class Markers {
    private record Marker(List<Vec3> points, int expiresAt, boolean beacon) {}

    private static final Map<GlobalPos, Marker> ACTIVE = new HashMap<>();

    public static void line(ServerLevel level, BlockPos from, BlockPos to) {
        Vec3 a = Vec3.atCenterOf(from);
        Vec3 b = Vec3.atCenterOf(to);
        int steps = Math.max(1, (int) Math.ceil(a.distanceTo(b) * 2));
        List<Vec3> points = new ArrayList<>();
        for (int i = 0; i <= steps; i++) points.add(a.lerp(b, (double) i / steps));
        ACTIVE.put(GlobalPos.of(level.dimension(), from),
                new Marker(points, level.getServer().getTickCount() + 20 * 60, false));
    }

    /** Returns true if the beam is now on. */
    public static boolean toggleBeacon(ServerLevel level, BlockPos pos) {
        GlobalPos key = GlobalPos.of(level.dimension(), pos);
        if (ACTIVE.remove(key) != null) return false;
        List<Vec3> points = new ArrayList<>();
        for (int y = 1; y <= 48; y++) points.add(Vec3.atCenterOf(pos.above(y)));
        ACTIVE.put(key, new Marker(points, level.getServer().getTickCount() + 20 * 600, true));
        return true;
    }

    public static void register() {
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> ACTIVE.clear());
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            int now = server.getTickCount();
            if (now % 20 != 0) return;
            ACTIVE.entrySet().removeIf(entry -> {
                Marker m = entry.getValue();
                ServerLevel level = server.getLevel(entry.getKey().dimension());
                BlockPos pos = entry.getKey().pos();
                if (level == null || now >= m.expiresAt()) return true;
                if (m.beacon() && level.isLoaded(pos) && !level.getBlockState(pos).is(Content.SURVEY_BEACON)) return true;
                for (Vec3 p : m.points()) {
                    level.sendParticles(m.beacon() ? ParticleTypes.END_ROD : ParticleTypes.WAX_ON,
                            m.beacon(), false, p.x, p.y, p.z, 1, 0, 0, 0, 0);
                }
                return false;
            });
        });
    }
}
