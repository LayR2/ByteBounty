package de.bytebounty.manager;

import de.bytebounty.ByteBounty;
import org.bukkit.configuration.file.FileConfiguration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class BountyManager {

    private final ByteBounty plugin;
    private final Map<UUID, Double> bounties = new HashMap<>();

    public BountyManager(ByteBounty plugin) {
        this.plugin = plugin;
    }

    public void loadBounties() {
        bounties.clear();
        FileConfiguration config = plugin.getConfig();
        if (config.getConfigurationSection("bounties") == null) return;

        for (String key : config.getConfigurationSection("bounties").getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(key);
                double amount = config.getDouble("bounties." + key);
                bounties.put(uuid, amount);
            } catch (IllegalArgumentException ignored) {}
        }
    }

    public void saveBounties() {
        FileConfiguration config = plugin.getConfig();
        config.set("bounties", null);

        for (Map.Entry<UUID, Double> entry : bounties.entrySet()) {
            config.set("bounties." + entry.getKey().toString(), entry.getValue());
        }
        plugin.saveConfig();
    }

    public void addBounty(UUID target, double amount) {
        bounties.put(target, bounties.getOrDefault(target, 0.0) + amount);
        saveBounties();
    }

    public void removeBounty(UUID target) {
        bounties.remove(target);
        saveBounties();
    }

    public double getBounty(UUID target) {
        return bounties.getOrDefault(target, 0.0);
    }

    public boolean hasBounty(UUID target) {
        return bounties.containsKey(target);
    }

    public Map<UUID, Double> getBounties() {
        return bounties;
    }
}