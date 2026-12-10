package com.github.mxiwbr.snowmelt.utils;

import com.github.mxiwbr.snowmelt.SnowMelt;

public final class MeltUtils {

    public static final int TICKS_PER_DAY = 24000;

    /**
     * Checks whether a world time is inside the configured time window (only day or all the time).
     * If start > end, the window wraps around midnight
     * @param worldTime the world time in ticks (any value, it is reduced to one day)
     * @return true if the time is inside the window
     */
    public static boolean isWithinTimeWindow(long worldTime) {

        final long time = Math.floorMod(worldTime, (long) TICKS_PER_DAY);

        if (!SnowMelt.CONFIG.isMeltAtNight() && time >= 12000) {
            return false;
        }

        return true;

    }

    /**
     * Packs two chunk coordinates into one long (used to de-duplicate chunks of several players).
     */
    public static long packChunk(int chunkX, int chunkZ) {
        return ((long) chunkX << 32) | (chunkZ & 0xFFFFFFFFL);
    }

    public static int unpackChunkX(long packed) {
        return (int) (packed >> 32);
    }

    public static int unpackChunkZ(long packed) {
        return (int) packed;
    }

}
