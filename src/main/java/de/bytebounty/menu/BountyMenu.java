package de.bytebounty.menu;

import de.bytebounty.ByteBounty;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class BountyMenu {

    public static void openBountyMenu(Player player, ByteBounty plugin) {
        Map<UUID, Double> bounties = plugin.getBountyManager().getBounties();

        int size = Math.max(9, (int) Math.ceil(bounties.size() / 9.0) * 9);
        if (size > 54) size = 54;

        Inventory gui = Bukkit.createInventory(null, size, "§8§lAktuelle Kopfgelder");

        int slot = 0;
        for (Map.Entry<UUID, Double> entry : bounties.entrySet()) {
            if (slot >= size) break;

            UUID targetUUID = entry.getKey();
            double amount = entry.getValue();
            String targetName = Bukkit.getOfflinePlayer(targetUUID).getName();
            if (targetName == null) targetName = "Unbekannt";

            ItemStack playerHead = new ItemStack(Material.PLAYER_HEAD);
            SkullMeta meta = (SkullMeta) playerHead.getItemMeta();

            if (meta != null) {
                meta.setOwningPlayer(Bukkit.getOfflinePlayer(targetUUID));
                meta.setDisplayName("§c§l" + targetName);

                List<String> lore = new ArrayList<>();
                lore.add("§7--------------------");
                lore.add("§7Kopfgeld: §e" + plugin.getEconomy().format(amount));
                lore.add("§7--------------------");
                meta.setLore(lore);
                playerHead.setItemMeta(meta);
            }

            gui.setItem(slot, playerHead);
            slot++;
        }

        player.openInventory(gui);
    }
}