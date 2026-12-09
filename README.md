# SnowMelt

[![Java](https://img.shields.io/badge/Java-25-brightgreen)](https://www.java.com/)
[![Minecraft](https://img.shields.io/badge/Minecraft_Java_Edition-26.3-blue)](https://www.minecraft.net/)
[![API](https://img.shields.io/badge/API-PaperMC-white)](https://papermc.io/)
[![bStats](https://img.shields.io/badge/bStats-Active-blue)](https://bstats.org/plugin/bukkit/SnowMelt/35949)
[![Plugin](https://img.shields.io/badge/Type-Plugin-yellow)](#)
[![License](https://img.shields.io/badge/License-GPLv3-lightgrey)](https://www.gnu.org/licenses/gpl-3.0.en.html#license-text)
[![Open Source](https://img.shields.io/badge/Open%20Source-Yes-brightgreen)](https://opensource.org/)
[![Modrinth](https://img.shields.io/badge/Available%20on-Modrinth-00AF5C?logo=modrinth)](https://modrinth.com/project/snowmelt)

In vanilla Minecraft, snow layers only melt next to bright light sources (block light level 12 or more), never in sunlight.
SnowMelt lets snow (and optionally ice) melt during the day in configurable biomes.


## Features

* Snow layers melt one layer at a time in daylight (no rain, open sky)
* Frozen biomes (snowy plains, ice spikes, snowy taiga, peaks, ...) are immune (configurable)
* Melting of snow layers, snow blocks and ice can each be switched off separately
* Only works on loaded chunks around online players, with configurable speed
* Compatible with plugins like WorldGuard

## Installation

1. Download the latest .jar from [Modrinth](https://modrinth.com/project/snowmelt/versions) or [GitHub](https://github.com/mxiwbr/snowmelt/releases)
2. Place it in your server's `plugins` folder
3. Start the server once to generate the `config.yml`
4. (Optional) Configure the plugin via `config.yml` and restart the server or use the plugin's reload command

## Commands

| Command                    | Description                                                                    | Permission |
|----------------------------|--------------------------------------------------------------------------------|------------|
| `/snowmelt disable`        | Disables the plugin.                                                           | OP         |
| `/snowmelt enable`         | Enables the plugin.                                                            | OP         |
| `/snowmelt version`        | Shows the current plugin version in the ingame chat and checks for updates.    | OP         |
| `/snowmelt reloadconfig`   | Reloads the plugin's configuration (`config.yml`).                             | OP         |
| `/snowmelt resetconfig`    | Resets the plugin's configuration (`config.yml`) and automatically reloads it. | OP         |
| `/snowmelt help`           | Shows this command overview in the ingame chat.                                | OP   |
| `/biome`           | Shows the biome you are currently standing in. | Everyone |

## Supported Versions

- PaperMC on Minecraft Versions 26.3 - 26.4
- PurpurMC on Minecraft Versions 26.3 - 26.4

## Config

Edit the `config.yml` in the plugin's folder to adapt it to your preferences:

```
# =========================================
# SnowMelt - Configuration
# =========================================

enabled: true # Enable/disable plugin functionality

melting:

  # -----------------------------------------
  # What is allowed to melt
  # Only the topmost block of a column that is open to the sky is ever affected.
  # -----------------------------------------
  snow-layers: true   # Snow layers (the thin snow that accumulates on roofs/ground): lose one layer per melt, the last layer disappears
  snow-blocks: false  # Full snow blocks (building material!): melt down to 7 snow layers first
  ice: false          # Normal ice (NOT packed ice / blue ice): turns into a water source block

  # -----------------------------------------
  # When it melts
  # -----------------------------------------
  min-sky-light: 15                  # Sky light (0-15) required in the block above the snow/ice. 15 = fully open sky
  daytime-only: true                 # Only melt during the daytime window below
  daytime-start-tick: 0              # World time tick (0-23999). 0 = sunrise, 6000 = noon, 12000 = sunset
  daytime-end-tick: 12000            # World time tick (1-24000, exclusive). If start > end the window wraps around midnight
  melt-during-precipitation: false   # false = nothing melts while it rains, snows or thunders in the world

  # -----------------------------------------
  # Where it melts
  # -----------------------------------------
  # Snow/ice in these biomes NEVER melts (the "snow everywhere" biomes).
  # Everything else (the "half cold" biomes like taiga, windswept hills, ...) melts.
  # Use the full biome key. Check the biome at your position with /snowmelt biome
  immune-biomes:
    - minecraft:snowy_plains
    - minecraft:ice_spikes
    - minecraft:snowy_taiga
    - minecraft:snowy_beach
    - minecraft:frozen_river
    - minecraft:grove
    - minecraft:snowy_slopes
    - minecraft:jagged_peaks
    - minecraft:frozen_peaks
    - minecraft:frozen_ocean
    - minecraft:deep_frozen_ocean

  # Worlds in which the plugin does nothing (world names, e.g. "world_nether"). Only normal (overworld-type) worlds are processed anyway.
  disabled-worlds: []

  # -----------------------------------------
  # Speed & performance
  # The plugin only works on loaded chunks around online players.
  # -----------------------------------------
  interval-ticks: 20      # How often a melting cycle runs (20 ticks = 1 second)
  chunk-radius: 8         # Chunks around each player that are processed (1-32)
  samples-per-chunk: 4    # Random columns checked per chunk per cycle (1-256)
  melt-chance: 0.5        # Chance (0.0-1.0) that a checked column is really processed. Lower = slower melting

  # -----------------------------------------
  # Compatibility
  # -----------------------------------------
  # Fires a BlockFadeEvent before each melt so protection plugins (e.g. WorldGuard) can cancel it.
  fire-block-fade-event: true

# =========================================
# Advanced Settings – only modify if you know what you're doing!
# Misconfiguring these could potentially break the plugin or cause unexpected behavior.
# =========================================

console:
  enable-logging: true
  enable-additional-logging: false # Extra debug logs

# Keep this disabled until your own bStats plugin id is set in SnowMelt.java.
bstats:
  enabled: false

```

#### Resetting the config

In order to reset the plugin's config to its default values, either use the `/snowmelt resetconfig` command or delete the
`config.yml` file in the plugin's folder and restart the server.

## Help

If you need any help, please feel free to open an issue: [Open an issue](https://github.com/mxiwbr/snowmelt/mxiwbrissues)

## bStats

This plugin uses [bStats](https://bstats.org/) to collect **anonymous statistics** like player counts and server
versions.  
All data collected is **anonymous and secure**, helping to improve the plugin.  
If you don't want the plugin to send data, disable bStats in the config.yml.

## License

This plugin is licensed under the **GNU General Public License v3**.

- You are free to **use, modify, and redistribute** the plugin **under the same GPLv3 license**.
- **Uploading** or sharing the plugin **without proper modifications** is **strictly prohibited**.
- You must always provide **credit to the original author**.
- For more information, see the full license: [GNU GPL v3](https://www.gnu.org/licenses/gpl-3.0.en.html)

## Credits & Dependencies

### Author

Developed with ❤ by [**mxiwbr**](https://github.com/mxiwbr)
