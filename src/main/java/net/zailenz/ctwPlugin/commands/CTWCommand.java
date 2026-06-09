package net.zailenz.ctwPlugin.commands;

import net.zailenz.ctwPlugin.CTWPlugin;
import net.zailenz.ctwPlugin.managers.GameManager;
import net.zailenz.ctwPlugin.models.CaptureLocation;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CTWCommand implements CommandExecutor, TabCompleter {

    private final CTWPlugin plugin;
    private final GameManager gameManager;

    public CTWCommand(CTWPlugin plugin, GameManager gameManager) {
        this.plugin = plugin;
        this.gameManager = gameManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }
        switch (args[0].toLowerCase()) {
            case "set"   -> handleSet(sender, args);
            case "info"  -> handleInfo(sender);
            case "start" -> handleStart(sender);
            case "stop"  -> handleStop(sender);
            default      -> sendHelp(sender);
        }
        return true;
    }

    private void handleSet(CommandSender sender, String[] args) {
        if (args.length != 6) {
            sender.sendMessage(ChatColor.YELLOW + "Uso: /ctw set <equipoCapturador> <equipoLana> <x> <y> <z>");
            return;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "Este comando solo puede ejecutarlo un jugador.");
            return;
        }

        String capTeam  = args[1].toLowerCase();
        String woolTeam = args[2].toLowerCase();

        if (!GameManager.TEAMS.contains(capTeam)) {
            sender.sendMessage(ChatColor.RED + "Equipo capturador inválido: " + capTeam + ". Usa: blue, red, green, yellow");
            return;
        }
        if (!GameManager.TEAMS.contains(woolTeam)) {
            sender.sendMessage(ChatColor.RED + "Equipo de lana inválido: " + woolTeam + ". Usa: blue, red, green, yellow");
            return;
        }
        if (capTeam.equals(woolTeam)) {
            sender.sendMessage(ChatColor.RED + "El equipo capturador y el equipo de lana no pueden ser el mismo.");
            return;
        }

        int x, y, z;
        try {
            x = Integer.parseInt(args[3]);
            y = Integer.parseInt(args[4]);
            z = Integer.parseInt(args[5]);
        } catch (NumberFormatException e) {
            sender.sendMessage(ChatColor.RED + "Las coordenadas deben ser números enteros.");
            return;
        }

        String world = player.getWorld().getName();

        gameManager.setLocation(capTeam, woolTeam, world, x, y, z);

        sender.sendMessage(ChatColor.GREEN + "✔ Zona guardada: "
                + teamColor(capTeam) + ChatColor.BOLD + capTeam.toUpperCase()
                + ChatColor.RESET + ChatColor.WHITE + " coloca lana de "
                + teamColor(woolTeam) + ChatColor.BOLD + woolTeam.toUpperCase()
                + ChatColor.RESET + ChatColor.GRAY + " en (" + x + ", " + y + ", " + z + ") [" + world + "]");
    }

    private void handleInfo(CommandSender sender) {
        sender.sendMessage(ChatColor.GOLD + "" + ChatColor.BOLD + "══════════ CTW - Estado del juego ══════════");

        String estadoStr    = gameManager.isGameActive() ? "ACTIVO" : "INACTIVO";
        ChatColor estadoCol = gameManager.isGameActive() ? ChatColor.GREEN : ChatColor.RED;
        sender.sendMessage(ChatColor.WHITE + "Estado: " + estadoCol + ChatColor.BOLD + estadoStr);

        Map<String, Map<String, CaptureLocation>> allLocs = gameManager.getAllLocations();

        if (allLocs.isEmpty()) {
            sender.sendMessage(ChatColor.GRAY + "No hay zonas de captura configuradas.");
            return;
        }

        for (String capTeam : GameManager.TEAMS) {
            Map<String, CaptureLocation> teamLocs = allLocs.get(capTeam);
            if (teamLocs == null || teamLocs.isEmpty()) continue;

            sender.sendMessage(ChatColor.WHITE + "▶ Equipo "
                    + teamColor(capTeam) + ChatColor.BOLD + capTeam.toUpperCase()
                    + ChatColor.RESET + ChatColor.WHITE + " captura en:");

            for (String woolTeam : GameManager.TEAMS) {
                if (woolTeam.equals(capTeam)) continue;
                CaptureLocation loc = teamLocs.get(woolTeam);

                if (loc == null) {
                    sender.sendMessage(ChatColor.GRAY + "  • Lana "
                            + teamColor(woolTeam) + woolTeam.toUpperCase()
                            + ChatColor.DARK_GRAY + ": No configurada");
                } else {
                    String capturedTag  = loc.isCaptured() ? " ✔ CAPTURADA" : " ✘ Pendiente";
                    ChatColor capColor  = loc.isCaptured() ? ChatColor.GREEN : ChatColor.RED;

                    sender.sendMessage(ChatColor.GRAY + "  • Lana "
                            + teamColor(woolTeam) + ChatColor.BOLD + woolTeam.toUpperCase()
                            + ChatColor.RESET + ChatColor.WHITE
                            + ": (" + loc.getX() + ", " + loc.getY() + ", " + loc.getZ() + ") [" + loc.getWorld() + "]"
                            + capColor + ChatColor.ITALIC + capturedTag);
                }
            }
        }

        sender.sendMessage(ChatColor.GOLD + "" + ChatColor.BOLD + "════════════════════════════════════════════");
    }

    private void handleStart(CommandSender sender) {
        if (gameManager.isGameActive()) {
            sender.sendMessage(ChatColor.YELLOW + "El juego ya está activo. Usa /ctw stop para detenerlo.");
            return;
        }
        gameManager.setGameActive(true);
    }

    private void handleStop(CommandSender sender) {
        if (!gameManager.isGameActive()) {
            sender.sendMessage(ChatColor.YELLOW + "El juego no está activo.");
            return;
        }
        gameManager.setGameActive(false);
        Bukkit.broadcastMessage(ChatColor.RED + "" + ChatColor.BOLD + "■ "
                + ChatColor.WHITE + "El juego de "
                + ChatColor.GOLD + ChatColor.BOLD + "Capture The Wool"
                + ChatColor.WHITE + " ha sido detenido.");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            completions.addAll(List.of("set", "info", "start", "stop"));
        } else if (args.length == 2 && args[0].equalsIgnoreCase("set")) {
            completions.addAll(GameManager.TEAMS);
        } else if (args.length == 3 && args[0].equalsIgnoreCase("set")) {
            String capTeam = args[1].toLowerCase();
            for (String t : GameManager.TEAMS) {
                if (!t.equals(capTeam)) completions.add(t);
            }
        } else if (args.length >= 4 && args.length <= 6 && args[0].equalsIgnoreCase("set")) {
            completions.add(List.of("<x>", "<y>", "<z>").get(args.length - 4));
        }

        String current = args[args.length - 1].toLowerCase();
        completions.removeIf(c -> !c.toLowerCase().startsWith(current));
        return completions;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(ChatColor.GOLD + "" + ChatColor.BOLD + "════ CTW Comandos ════");
        sender.sendMessage(ChatColor.YELLOW + "/ctw set <equipoCapturador> <equipoLana> <x> <y> <z>");
        sender.sendMessage(ChatColor.GRAY   + "  → El mundo se toma automáticamente del jugador que ejecuta el comando");
        sender.sendMessage(ChatColor.GRAY   + "  → Asigna dónde el equipo capturador coloca la Lana enemiga");
        sender.sendMessage(ChatColor.YELLOW + "/ctw info");
        sender.sendMessage(ChatColor.GRAY   + "  → Muestra el estado del juego y todas las zonas");
        sender.sendMessage(ChatColor.YELLOW + "/ctw start");
        sender.sendMessage(ChatColor.GRAY   + "  → Inicia el juego");
        sender.sendMessage(ChatColor.YELLOW + "/ctw stop");
        sender.sendMessage(ChatColor.GRAY   + "  → Detiene el juego");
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