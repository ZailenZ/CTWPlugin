package net.zailenz.ctwPlugin.managers;

import net.zailenz.ctwPlugin.CTWPlugin;
import net.zailenz.ctwPlugin.models.CaptureLocation;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.*;

public class GameManager {

    public static final List<String> TEAMS = List.of("azul", "rojo", "verde", "amarillo");

    public static final Map<String, Material> TEAM_MATERIAL = Map.of(
            "azul",     Material.BLUE_GLAZED_TERRACOTTA,
            "rojo",     Material.RED_GLAZED_TERRACOTTA,
            "verde",    Material.GREEN_GLAZED_TERRACOTTA,
            "amarillo", Material.YELLOW_GLAZED_TERRACOTTA
    );

    public static final Map<Material, String> MATERIAL_TEAM;
    static {
        Map<Material, String> map = new HashMap<>();
        map.put(Material.BLUE_GLAZED_TERRACOTTA,   "azul");
        map.put(Material.RED_GLAZED_TERRACOTTA,    "rojo");
        map.put(Material.GREEN_GLAZED_TERRACOTTA,  "verde");
        map.put(Material.YELLOW_GLAZED_TERRACOTTA, "amarillo");
        MATERIAL_TEAM = Collections.unmodifiableMap(map);
    }

    private final CTWPlugin plugin;
    private boolean gameActive = false;
    private final Map<String, Map<String, CaptureLocation>> captureLocations = new HashMap<>();

    public GameManager(CTWPlugin plugin) {
        this.plugin = plugin;
    }

    public boolean isGameActive() { return gameActive; }

    public void setGameActive(boolean active) {
        this.gameActive = active;
        if (!active) resetCaptureStates();
    }

    private void resetCaptureStates() {
        captureLocations.values()
                .forEach(m -> m.values().forEach(loc -> loc.setCaptured(false)));
    }

    public void setLocation(String capturingTeam, String woolTeam, String world, int x, int y, int z) {
        captureLocations
                .computeIfAbsent(capturingTeam, k -> new HashMap<>())
                .put(woolTeam, new CaptureLocation(capturingTeam, woolTeam, world, x, y, z));
        saveToConfig();
    }

    public CaptureLocation getLocation(String capturingTeam, String woolTeam) {
        Map<String, CaptureLocation> teamMap = captureLocations.get(capturingTeam);
        return teamMap != null ? teamMap.get(woolTeam) : null;
    }

    public Map<String, Map<String, CaptureLocation>> getAllLocations() {
        return captureLocations;
    }

    public String getPlayerTeam(Player player) {
        Set<String> tags = player.getScoreboardTags();
        for (String team : TEAMS) {
            if (tags.contains(team)) return team;
        }
        return null;
    }

    public boolean isTeamTerracotta(Material material) {
        return MATERIAL_TEAM.containsKey(material);
    }

    public boolean hasTerracottaInInventory(Player player) {
        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && isTeamTerracotta(item.getType())) return true;
        }
        return false;
    }

    public boolean hasCapturedAll(String team) {
        Map<String, CaptureLocation> teamMap = captureLocations.get(team);
        if (teamMap == null) return false;
        for (String other : TEAMS) {
            if (other.equals(team)) continue;
            CaptureLocation loc = teamMap.get(other);
            if (loc == null || !loc.isCaptured()) return false;
        }
        return true;
    }

    public void loadFromConfig() {
        FileConfiguration config = plugin.getConfig();
        if (!config.isConfigurationSection("locations")) return;

        Set<String> capTeams = Objects.requireNonNull(
                config.getConfigurationSection("locations")).getKeys(false);

        for (String capTeam : capTeams) {
            String secPath = "locations." + capTeam;
            if (!config.isConfigurationSection(secPath)) continue;

            Set<String> woolTeams = Objects.requireNonNull(
                    config.getConfigurationSection(secPath)).getKeys(false);

            for (String woolTeam : woolTeams) {
                String path  = secPath + "." + woolTeam;
                String world = config.getString(path + ".world", "world");
                int x = config.getInt(path + ".x", 0);
                int y = config.getInt(path + ".y", 64);
                int z = config.getInt(path + ".z", 0);

                captureLocations
                        .computeIfAbsent(capTeam, k -> new HashMap<>())
                        .put(woolTeam, new CaptureLocation(capTeam, woolTeam, world, x, y, z));
            }
        }

        plugin.getLogger().info("Cargadas " + countLocations() + " ubicaciones desde config.yml");
    }

    public void saveToConfig() {
        FileConfiguration config = plugin.getConfig();
        config.set("locations", null);

        for (Map.Entry<String, Map<String, CaptureLocation>> outer : captureLocations.entrySet()) {
            for (Map.Entry<String, CaptureLocation> inner : outer.getValue().entrySet()) {
                CaptureLocation loc = inner.getValue();
                String path = "locations." + outer.getKey() + "." + inner.getKey();
                config.set(path + ".world", loc.getWorld());
                config.set(path + ".x", loc.getX());
                config.set(path + ".y", loc.getY());
                config.set(path + ".z", loc.getZ());
            }
        }

        plugin.saveConfig();
    }

    private int countLocations() {
        return captureLocations.values().stream().mapToInt(Map::size).sum();
    }
}