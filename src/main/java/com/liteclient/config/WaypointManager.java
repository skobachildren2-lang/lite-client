package com.liteclient.config;

import com.liteclient.ClientConfig;
import net.minecraft.util.math.BlockPos;

import java.util.Collections;
import java.util.List;

public class WaypointManager {
    public static class Waypoint {
        public String name;
        public int x;
        public int y;
        public int z;

        public Waypoint() {
        }

        public Waypoint(String name, int x, int y, int z) {
            this.name = name;
            this.x = x;
            this.y = y;
            this.z = z;
        }

        public double distanceTo(BlockPos pos) {
            double dx = this.x - pos.getX();
            double dy = this.y - pos.getY();
            double dz = this.z - pos.getZ();
            return Math.sqrt(dx * dx + dy * dy + dz * dz);
        }
    }

    public static Waypoint add(String name, int x, int y, int z) {
        String label = (name == null || name.isBlank())
                ? "Mark " + (ClientConfig.waypoints.size() + 1)
                : name.trim();
        Waypoint wp = new Waypoint(label, x, y, z);
        ClientConfig.waypoints.add(wp);
        return wp;
    }

    public static boolean remove(String name) {
        if (name == null) return false;
        String clean = name.trim();
        return ClientConfig.waypoints.removeIf(w -> w.name != null && w.name.equalsIgnoreCase(clean));
    }

    public static void clear() {
        ClientConfig.waypoints.clear();
    }

    public static List<Waypoint> getWaypoints() {
        return Collections.unmodifiableList(ClientConfig.waypoints);
    }
}
