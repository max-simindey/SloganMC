package ru.themixray.mainplugin.listeners;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.event.PlayerChatEvent;

public class LogsListener implements Listener {
    public JavaPlugin plugin;

    public LogsListener(JavaPlugin plugin) {
        this.plugin = plugin;
        Bukkit.getPluginManager().registerEvents(this,plugin);
        MainPlugin.me.loggerCord.send_notify("Сервер включился");
        MainPlugin.me.loggerCord.status("\uD83C\uDF40┃0 игроков");
        MainPlugin.me.onDisable.add(()->{
            MainPlugin.me.loggerCord.send_notify("Сервер выключился");
            MainPlugin.me.loggerCord.status("\uD83D\uDCA5┃выключен");
            MainPlugin.me.loggerCord.stop();
        });
        new BukkitRunnable() {
            public int last_online = 0;

            public void run() {
                int online = MainPlugin.me.getOnline(null);
                if (online != last_online) {
                    MainPlugin.me.loggerCord.status("\uD83C\uDF40┃" + online + " игроков");
                    last_online = online;
                }
            }
        }.runTaskTimer(plugin,20*60,20*60);
    }
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent e) {
        MainPlugin.me.loggerCord.send("`"+e.getPlayer().getName()+"` зашел на сервер");
    }
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent e) {
        MainPlugin.me.loggerCord.send("`" + e.getPlayer().getName() + "` вышел с сервера");
    }
    @EventHandler(ignoreCancelled = true)
    public void onTeleport(PlayerTeleportEvent e) {
        Location to = e.getTo();
        Location from = e.getFrom();
        String t = to.getWorld().getName()+" "+(int)to.getX()+" "+(int)to.getY()+" "+(int)to.getZ();
        String f = from.getWorld().getName()+" "+(int)from.getX()+" "+(int)from.getY()+" "+(int)from.getZ();
        if (!f.equals(t)) MainPlugin.me.loggerCord.send("`"+e.getPlayer().getName()+"` телепортировался\n`"+f+"`\n`"+t+"`");
    }
    @EventHandler
    public void onCommand(PlayerCommandPreprocessEvent e) {
        MainPlugin.me.loggerCord.send(
                "`" + e.getPlayer().getName() +
                "` написал команду\n`" + e.getMessage() + "`");
    }
    @EventHandler
    public void onMessage(PlayerChatEvent e) {
        if (!MainPlugin.me.auth.isLogged(e.getPlayer())) return;
        MainPlugin.me.loggerCord.send("`"+e.getPlayer().getName()+"` отправил сообщение\n`"+e.getRawMessage()+"`");
    }
}
