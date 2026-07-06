package de.bytebounty.commands;

import de.bytebounty.ByteBounty;
import de.bytebounty.menu.BountyMenu;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class BountyCommand implements CommandExecutor {

    private final ByteBounty plugin;

    public BountyCommand(ByteBounty plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("bounty.admin")) {
                sender.sendMessage("§cDazu hast du keine Rechte.");
                return true;
            }
            plugin.reloadConfig();
            plugin.getBountyManager().loadBounties();
            sender.sendMessage("§a[ByteBounty] Konfiguration erfolgreich neu geladen!");
            return true;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cDieser Befehl kann nur von Spielern genutzt werden.");
            return true;
        }

        if (!player.hasPermission("bounty.use")) {
            player.sendMessage("§cDazu hast du keine Rechte.");
            return true;
        }

        if (args.length == 0) {
            BountyMenu.openBountyMenu(player, plugin);
            return true;
        }

        if (args.length == 3 && args[0].equalsIgnoreCase("set")) {
            String targetName = args[1];

            if (player.getName().equalsIgnoreCase(targetName)) {
                player.sendMessage("§cFehler: Du kannst kein Kopfgeld auf dich selbst aussetzen!");
                return true;
            }

            double amount;
            try {
                amount = Double.parseDouble(args[2]);
                if (amount <= 0) throw new NumberFormatException();
            } catch (NumberFormatException e) {
                player.sendMessage("§cFehler: Bitte gib einen gültigen, positiven Betrag ein.");
                return true;
            }

            @SuppressWarnings("deprecation")
            OfflinePlayer target = Bukkit.getOfflinePlayer(targetName);
            if (!target.hasPlayedBefore() && !target.isOnline()) {
                player.sendMessage("§cFehler: Dieser Spieler wurde nicht gefunden.");
                return true;
            }

            if (!plugin.getEconomy().has(player, amount)) {
                player.sendMessage("§cFehler: Du hast nicht genügend Geld.");
                return true;
            }

            plugin.getEconomy().withdrawPlayer(player, amount);
            plugin.getBountyManager().addBounty(target.getUniqueId(), amount);

            player.sendMessage("§aDu hast ein Kopfgeld von §e" + plugin.getEconomy().format(amount) + " §aauf §c" + target.getName() + " §agesetzt.");
            Bukkit.broadcastMessage("§6[ByteBounty] §e" + player.getName() + " §7hat ein Kopfgeld auf §c" + target.getName() + " §7ausgesetzt! §aBetrag: §e" + plugin.getEconomy().format(amount));
            return true;
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("remove")) {
            if (!player.hasPermission("bounty.admin")) {
                player.sendMessage("§cDazu hast du keine Rechte.");
                return true;
            }

            @SuppressWarnings("deprecation")
            OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);
            if (!plugin.getBountyManager().hasBounty(target.getUniqueId())) {
                player.sendMessage("§cDieser Spieler hat aktuell kein Kopfgeld.");
                return true;
            }

            plugin.getBountyManager().removeBounty(target.getUniqueId());
            player.sendMessage("§aKopfgeld für §e" + target.getName() + " §aerfolgreich entfernt.");
            return true;
        }

        player.sendMessage("§cVerwendung: /bounty [set <Spieler> <Betrag> | remove <Spieler> | reload]");
        return true;
    }
}
