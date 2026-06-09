package net.zailenz.ctwPlugin.tasks;

import net.zailenz.ctwPlugin.managers.GameManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

public class GlowTask extends BukkitRunnable {

    private final GameManager gameManager;

    public GlowTask(GameManager gameManager) {
        this.gameManager = gameManager;
    }

    @Override
    public void run() {
        if (!gameManager.isGameActive()) return;

        for (Player player : Bukkit.getOnlinePlayers()) {
            if (gameManager.hasTerracottaInInventory(player)) {
                player.addPotionEffect(new PotionEffect(
                        PotionEffectType.GLOWING,
                        60,
                        0,
                        false,
                        false
                ));
            } else {
                player.removePotionEffect(PotionEffectType.GLOWING);
            }
        }
    }
}