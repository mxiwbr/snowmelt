package com.github.mxiwbr.snowmelt.utils;

import org.bukkit.Color;

import java.util.Locale;

public class BiomeUtils {

    /**
     * Get a matching color for a biome or null, if it couldn't be found
     * @param biomeKey
     * @return Bukkit Color / null
     */
    public static Color getBiomeColor(String biomeKey) {

        // set the potion color depending on the biome
        return (switch (biomeKey) {

            // snowy biomes
            case "snowy_tundra", "snowy_plains", "snowy_slopes", "snowy_beach", "snowy_taiga", "jagged_peaks", "grove" -> Color.WHITE;
            // icy biomes
            case "ice_spikes", "frozen_peaks", "frozen_ocean", "frozen_river", "deep_frozen_ocean", "ice_caves" -> Color.AQUA;

            // hot biomes
            case "desert", "beach" -> Color.YELLOW;
            case "badlands", "eroded_badlands", "wooded_badlands" -> Color.fromRGB(187, 101, 33);
            case "savanna", "savanna_plateau", "windswept_savanna" -> Color.ORANGE;
            case "pale_garden" -> Color.GRAY;

            // forest and plains / meadow
            case "forest", "birch_forest", "dark_forest", "flower_forest",
                 "old_growth_birch_forest", "old_growth_pine_taiga",
                 "old_growth_spruce_taiga", "windswept_forest", "taiga", "meadow", "sunflower_plains", "plains" -> Color.GREEN;
            case "cherry_grove" -> Color.fromRGB(182, 152, 172);
            case "dappled_forest" -> Color.fromRGB(153, 72, 28);

            // jungle
            case "jungle", "bamboo_jungle", "sparse_jungle" -> Color.LIME;

            // oceans and rivers
            case "warm_ocean" -> Color.fromRGB(37, 105, 116);
            case "ocean", "deep_ocean", "lukewarm_ocean",
                 "cold_ocean", "deep_lukewarm_ocean", "deep_cold_ocean", "river" -> Color.fromRGB(35, 63, 124);

            // swamp
            case "swamp", "mangrove_swamp" -> Color.fromRGB(105, 78, 70);

            // stony biomes and mountains
            case "stony_peaks", "stony_shore", "windswept_gravelly_hills", "windswept_hills" -> Color.GRAY;

            // caves / underground
            case "lush_caves" -> Color.fromRGB(199, 158, 33);
            case "dripstone_caves" -> Color.fromRGB(129, 98, 85);
            case "sulfur_caves" -> Color.YELLOW;

            // deep dark
            case "deep_dark" -> Color.BLACK;

            // other
            // mushroom fields
            case "mushroom_fields" -> Color.fromRGB(129, 98, 85);

            default -> null;

        });

    }

    /**
     * Normalizes a biome key from a user input.
     * @param raw the key as written in the config
     * @return the normalized key, or null if the input is blank
     */
    public static String normalizeBiomeKey(String raw) {

        if (raw == null) {
            return null;
        }

        final String trimmed = raw.trim().toLowerCase(Locale.ROOT);

        if (trimmed.isEmpty()) {
            return null;
        }

        return trimmed.contains(":") ? trimmed : "minecraft:" + trimmed;

    }

}
