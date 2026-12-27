package com.btr;

import net.minecraft.core.BlockPos;

final class Directions {
    /** Rough bearing and distance, without exact coordinates. */
    static String describe(BlockPos from, BlockPos to) {
        int dx = to.getX() - from.getX();
        int dz = to.getZ() - from.getZ();
        int dy = to.getY() - from.getY();
        String ns = dz < -4 ? "north" : dz > 4 ? "south" : "";
        String ew = dx > 4 ? "east" : dx < -4 ? "west" : "";
        String way = (ns + ew).isEmpty() ? "here" : ns + ew;
        String height = dy > 4 ? ", above" : dy < -4 ? ", below" : "";
        return way + ", about " + (int) Math.sqrt(dx * dx + dz * dz) + " blocks" + height;
    }
}
