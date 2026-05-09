package me.reboot.autostop;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.jetbrains.annotations.NotNull;

import java.time.LocalTime;

public class AutoStop extends JavaPlugin implements CommandExecutor {

    private boolean isTesting = false;
    private boolean skipNextRestart = false;

    @Override
    public void onEnable() {
        getLogger().info("AutoStop plugin (Paper 1.21.1) has been enabled!");
        getCommand("testrestart").setExecutor(this);
        getCommand("skiprestart").setExecutor(this);
        startChecker();
    }

    private void startChecker() {
        new BukkitRunnable() {
            @Override
            public void run() {
                if (isTesting) return; // Skip midnight check if a test is running

                LocalTime now = LocalTime.now();
                int hour = now.getHour();
                int minute = now.getMinute();
                int second = now.getSecond();

                // Check if it's midnight (00:00:00)
                if (hour == 0 && minute == 0 && second == 0) {
                    if (skipNextRestart) {
                        Bukkit.broadcast(Component.text("[系統] 檢測到跳過請求，本次午夜重啟已跳過。", NamedTextColor.GREEN));
                        getLogger().info("Midnight restart skipped due to /skiprestart command.");
                        skipNextRestart = false; // Reset for next day
                        return;
                    }
                    stopServer();
                    return;
                }

                // Countdown logic for the minute before midnight (23:59:xx)
                if (hour == 23 && minute == 59) {
                    if (skipNextRestart) return; // Don't announce if we are skipping

                    int secondsLeft = 60 - second;

                    if (shouldAnnounce(secondsLeft)) {
                        announceCountdown(secondsLeft);
                    }
                }
            }
        }.runTaskTimer(this, 0L, 20L); // Check every second (20 ticks)
    }

    private boolean shouldAnnounce(int secondsLeft) {
        return secondsLeft == 60 || secondsLeft == 30 || secondsLeft == 15 || 
               (secondsLeft <= 10 && secondsLeft >= 1);
    }

    private void announceCountdown(int secondsLeft) {
        Component message = Component.text("正在重啟服務器 (" + secondsLeft + "秒)", NamedTextColor.GOLD);
        Bukkit.broadcast(message);
        getLogger().info("Announcing countdown: " + secondsLeft + " seconds left.");
    }

    private void stopServer() {
        getLogger().info("Stopping the server...");
        Bukkit.broadcast(Component.text("執行 stop 命令中...", NamedTextColor.RED));
        Bukkit.getScheduler().runTask(this, () -> {
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "stop");
        });
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (command.getName().equalsIgnoreCase("testrestart")) {
            if (isTesting) {
                sender.sendMessage(Component.text("測試已經在進行中！", NamedTextColor.RED));
                return true;
            }

            isTesting = true;
            sender.sendMessage(Component.text("開始測試 60 秒倒計時...", NamedTextColor.GREEN));
            
            new BukkitRunnable() {
                int secondsLeft = 60;

                @Override
                public void run() {
                    if (secondsLeft <= 0) {
                        stopServer();
                        this.cancel();
                        isTesting = false;
                        return;
                    }

                    if (shouldAnnounce(secondsLeft)) {
                        announceCountdown(secondsLeft);
                    }

                    secondsLeft--;
                }
            }.runTaskTimer(this, 0L, 20L);
            
            return true;
        }

        if (command.getName().equalsIgnoreCase("skiprestart")) {
            if (skipNextRestart) {
                sender.sendMessage(Component.text("下一次重啟已經設定為跳過狀態。", NamedTextColor.YELLOW));
            } else {
                skipNextRestart = true;
                Bukkit.broadcast(Component.text("[系統] " + sender.getName() + " 已觸發跳過下一次午夜重啟。", NamedTextColor.YELLOW));
            }
            return true;
        }

        return false;
    }

    @Override
    public void onDisable() {
        getLogger().info("AutoStop plugin has been disabled!");
    }
}
