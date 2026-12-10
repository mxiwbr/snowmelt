package com.github.mxiwbr.snowmelt.utils;

public final class MeltUtils {

    public static final int TICKS_PER_DAY = 24000;

    /**
     * Checks whether a world time is inside a daytime window.
     * If start > end, the window wraps around midnight
     * @param worldTime the world time in ticks (any value, it is reduced to one day)
     * @param start first tick of the window (inclusive)
     * @param end first tick after the window (exclusive)
     * @return true if the time is inside the window
     */
    public static boolean isWithinTimeWindow(long worldTime, int start, int end) {

        final long time = Math.floorMod(worldTime, (long) TICKS_PER_DAY);

        if (start < end) {
            return time >= start && time < end;
        }

        // window wraps around midnight
        return time >= start || time < end;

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
