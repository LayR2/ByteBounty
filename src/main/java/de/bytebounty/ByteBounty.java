package de.bytebounty;

import de.bytebounty.commands.BountyCommand;
import de.bytebounty.listeners.BountyListener;
import de.bytebounty.manager.BountyManager;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

public final class ByteBounty extends JavaPlugin {

    private static ByteBounty instance;
    private BountyManager bountyManager;
    private Economy econ = null;

    @Override
    public void onEnable() {
        instance = this;

        if (!setupEconomy()) {
            getLogger().severe("Vault oder ein Economy-Plugin wurde nicht gefunden! Plugin wird deaktiviert.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        saveDefaultConfig();
        this.bountyManager = new BountyManager(this);
        this.bountyManager.loadBounties();

        getCommand("bounty").setExecutor(new BountyCommand(this));
        getServer().getPluginManager().registerEvents(new BountyListener(this), this);

        getLogger().info("ByteBounty v1.0.0 erfolgreich aktiviert!");
    }

    @Override
    public void onDisable() {
        if (bountyManager != null) {
            bountyManager.saveBounties();
        }
    }

    private boolean setupEconomy() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) {
            return false;
        }
        RegisteredServiceProvider<Economy> rsp = getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            return false;
        }
        econ = rsp.getProvider();
        return econ != null;
    }

    public static ByteBounty getInstance() { return instance; }
    public BountyManager getBountyManager() { return bountyManager; }
    public Economy getEconomy() { return econ; }
}