package net.zailenz.ctwPlugin;

import net.zailenz.ctwPlugin.commands.CTWCommand;
import net.zailenz.ctwPlugin.listeners.BlockPlaceListener;
import net.zailenz.ctwPlugin.managers.GameManager;
import net.zailenz.ctwPlugin.tasks.GlowTask;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class CTWPlugin extends JavaPlugin {

    private GameManager gameManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        gameManager = new GameManager(this);
        gameManager.loadFromConfig();

        CTWCommand ctwCommand = new CTWCommand(this, gameManager);
        PluginCommand cmd = getCommand("ctw");
        if (cmd != null) {
            cmd.setExecutor(ctwCommand);
            cmd.setTabCompleter(ctwCommand);
        } else {
            getLogger().severe("¡No se encontró el comando 'ctw' en plugin.yml!");
        }

        getServer().getPluginManager().registerEvents(
                new BlockPlaceListener(this, gameManager), this
        );

        new GlowTask(gameManager).runTaskTimer(this, 20L, 40L);

        getLogger().info("CTWPlugin habilitado correctamente.");
    }

    @Override
    public void onDisable() {
        if (gameManager != null) {
            if (gameManager.isGameActive()) {
                gameManager.setGameActive(false);
            }
            gameManager.saveToConfig();
        }
        getLogger().info("CTWPlugin deshabilitado.");
    }

    public GameManager getGameManager() {
        return gameManager;
    }
}