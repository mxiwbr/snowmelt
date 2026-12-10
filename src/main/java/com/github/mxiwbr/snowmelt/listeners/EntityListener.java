package com.github.mxiwbr.snowmelt.listeners;

import com.github.mxiwbr.snowmelt.SnowMelt;
import com.github.mxiwbr.snowmelt.services.UpdateService;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

/**
 * Listener class for entity events
 */
public class EntityListener implements Listener {

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {

        Player player = event.getPlayer();
        if (player.isOp() && SnowMelt.newVersionAvailable) {
            UpdateService.sendUpdateMessageToPlayer(player);
        }

    }

}
