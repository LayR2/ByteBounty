package de.bytebounty.listeners;

import de.bytebounty.ByteBounty;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;

public class BountyListener implements Listener {

    private final ByteBounty plugin;

    public BountyListener(ByteBounty plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        Player killer = victim.getKiller();

        if (plugin.getBountyManager().hasBounty(victim.getUniqueId())) {
            double amount = plugin.getBountyManager().getBounty(victim.getUniqueId());

            if (killer != null && !killer.equals(victim)) {
                plugin.getEconomy().depositPlayer(killer, amount);
                plugin.getBountyManager().removeBounty(victim.getUniqueId());

                Bukkit.broadcastMessage("§6§l[ByteBounty] §e" + killer.getName() + " §7hat §c" + victim.getName() + " §7getötet und das Kopfgeld von §a" + plugin.getEconomy().format(amount) + " §7kassiert!");
                killer.sendMessage("§aDir wurden §e" + plugin.getEconomy().format(amount) + " §afür den Kill gutgeschrieben.");
            }
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getView().getTitle().equals("§8§lAktuelle Kopfgelder")) {
            event.setCancelled(true);
        }
    }
}