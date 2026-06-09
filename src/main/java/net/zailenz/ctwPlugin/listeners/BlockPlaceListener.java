package net.zailenz.ctwPlugin.listeners;

import net.zailenz.ctwPlugin.CTWPlugin;
import net.zailenz.ctwPlugin.managers.GameManager;
import net.zailenz.ctwPlugin.models.CaptureLocation;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.event.block.BlockBreakEvent;
import java.util.Map;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Score;
import org.bukkit.scoreboard.Scoreboard;

public class BlockPlaceListener implements Listener {

    private final CTWPlugin plugin;
    private final GameManager gameManager;

    public BlockPlaceListener(CTWPlugin plugin, GameManager gameManager) {
        this.plugin = plugin;
        this.gameManager = gameManager;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        if (!gameManager.isGameActive()) return;

        Material material = event.getBlock().getType();
        if (!gameManager.isTeamTerracotta(material)) return;

        Location loc = event.getBlock().getLocation();

        for (Map.Entry<String, Map<String, CaptureLocation>> outer : gameManager.getAllLocations().entrySet()) {
            for (Map.Entry<String, CaptureLocation> inner : outer.getValue().entrySet()) {
                CaptureLocation capLoc = inner.getValue();
                if (capLoc.matches(loc) && capLoc.isCaptured()) {
                    event.setCancelled(true);
                    event.getPlayer().sendMessage(ChatColor.RED + "✗ Esta lana ya fue capturada y no puede romperse.");
                    return;
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        if (!gameManager.isGameActive()) return;

        Player player     = event.getPlayer();
        Material material = event.getBlockPlaced().getType();

        if (!gameManager.isTeamTerracotta(material)) return;

        String playerTeam = gameManager.getPlayerTeam(player);
        String woolTeam   = GameManager.MATERIAL_TEAM.get(material);

        if (playerTeam == null) {
            event.setCancelled(true);
            player.sendMessage(ChatColor.RED + "✗ No perteneces a ningún equipo. No puedes colocar este bloque.");
            return;
        }

        if (playerTeam.equals(woolTeam)) {
            event.setCancelled(true);
            player.sendMessage(ChatColor.RED + "✗ No puedes colocar la Lana de tu propio equipo.");
            return;
        }

        CaptureLocation capLoc = gameManager.getLocation(playerTeam, woolTeam);
        Location placed = event.getBlockPlaced().getLocation();

        if (capLoc == null || !capLoc.matches(placed)) {
            event.setCancelled(true);
            player.sendMessage(ChatColor.RED + "✗ No puedes colocar la Lana "
                    + woolTeam.toUpperCase() + " aquí. Llévala a la zona de captura correcta.");
            return;
        }

        if (capLoc.isCaptured()) {
            event.setCancelled(true);
            player.sendMessage(ChatColor.YELLOW + "✗ La Lana " + woolTeam.toUpperCase()
                    + " ya fue capturada por tu equipo.");
            return;
        }

        capLoc.setCaptured(true);
        broadcastCapture(player, playerTeam, woolTeam);

        if (gameManager.hasCapturedAll(playerTeam)) {
            broadcastVictory(playerTeam);
            gameManager.setGameActive(false);
        }
    }

    private void broadcastCapture(Player player, String playerTeam, String woolTeam) {
        Bukkit.broadcastMessage(
                ChatColor.GOLD + "" + ChatColor.BOLD + "☆ "
                        + teamColor(playerTeam) + ChatColor.BOLD + player.getName()
                        + ChatColor.RESET + ChatColor.WHITE + " del equipo "
                        + teamColor(playerTeam) + ChatColor.BOLD + playerTeam.toUpperCase()
                        + ChatColor.RESET + ChatColor.WHITE + " capturó la lana "
                        + teamColor(woolTeam) + ChatColor.BOLD + woolTeam.toUpperCase()
                        + ChatColor.GOLD + "!");

        for (Player online : Bukkit.getOnlinePlayers()) {
            online.playSound(online.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1f, 1f);
        }
    }

    private void broadcastVictory(String winnerTeam) {
        String line = teamColor(winnerTeam) + "═══════════════════════════════";
        Bukkit.broadcastMessage(line);
        Bukkit.broadcastMessage(ChatColor.GOLD + "" + ChatColor.BOLD + "★ ¡EL EQUIPO "
                + teamColor(winnerTeam) + ChatColor.BOLD + winnerTeam.toUpperCase()
                + ChatColor.GOLD + "" + ChatColor.BOLD + " HA GANADO LA PARTIDA! ★");
        Bukkit.broadcastMessage(line);

        String scoreEntry = switch (winnerTeam) {
            case "azul"     -> "Azul";
            case "rojo"     -> "Rojo";
            case "verde"    -> "Verde";
            case "amarillo" -> "Amarillo";
            default         -> winnerTeam;
        };

        Scoreboard scoreboard = Bukkit.getScoreboardManager().getMainScoreboard();
        Objective objective = scoreboard.getObjective("Puntaje");
        if (objective != null) {
            Score score = objective.getScore(scoreEntry);
            score.setScore(score.getScore() + 1);
        } else {
            plugin.getLogger().warning("No se encontró el objetivo 'Puntaje' en el scoreboard.");
        }

        String titleText    = teamColor(winnerTeam) + "" + ChatColor.BOLD + "GANÓ EL EQUIPO " + winnerTeam.toUpperCase();
        String subtitleText = ChatColor.WHITE + "Ganaron 1 pt";

        for (Player online : Bukkit.getOnlinePlayers()) {
            online.sendTitle(titleText, subtitleText, 20, 40, 20);
            online.playSound(online.getLocation(), "minecraft:effect.round.end", SoundCategory.MASTER, 1f, 1f);
        }
    }

    private ChatColor teamColor(String team) {
        return switch (team) {
            case "azul"     -> ChatColor.BLUE;
            case "rojo"     -> ChatColor.RED;
            case "verde"    -> ChatColor.GREEN;
            case "amarillo" -> ChatColor.YELLOW;
            default         -> ChatColor.WHITE;
        };
    }
}