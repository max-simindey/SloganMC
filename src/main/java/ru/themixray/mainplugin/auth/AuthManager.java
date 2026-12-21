package ru.themixray.mainplugin.auth;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.*;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.listeners.PlayerManager;
import ru.themixray.mainplugin.util.LegacyColor;

import java.util.*;

import static org.bukkit.Bukkit.getServer;
import static ru.themixray.mainplugin.util.SendLog.sendError;
import static ru.themixray.mainplugin.util.SendLog.sendSuccess;

public class AuthManager implements Listener {
    public JavaPlugin plugin;
    public Set<AuthSession> sessions;
    public List<String> delay_logged;
    public boolean delay_after_restart;

    public AuthManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.sessions = new HashSet<>();
        this.delay_logged = new ArrayList<>();
        this.delay_after_restart = true;

        MainPlugin.me.onDisable.add(() -> {
            for (AuthSession s:sessions) {
                s.giveAfterLogin();
            }
        });

        new BukkitRunnable() {
            public void run() {
                delay_after_restart = false;
            }
        }.runTaskLater(plugin, 20 * 60 * 2);

        new ChangePasswordCommand(plugin);

        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    public AuthSession getSession(String player) {
        for (AuthSession s : sessions)
            if (s.getPlayer().getName().equals(player))
                return s;
        return null;
    }

    public AuthSession getSession(Player player) {
        for (AuthSession s : sessions)
            if (s.getPlayer().equals(player))
                return s;
        return null;
    }

    public boolean isLogged(String player) {
        return getSession(player) == null;
    }

    public boolean isLogged(Player player) {
        return getSession(player) == null;
    }

    public void sendToHub(AuthSession session) { // выход в хаб или выход с сервера во время авторизации
        sessions.remove(session);

        Player p = session.getPlayer();
        session.giveAfterLogin();

        p.resetTitle();

        new BukkitRunnable() {
            public void run() {
                MainPlugin.me.worlds.teleport(p, "hub", true);
            }
        }.runTaskLater(plugin, 1);

        new BukkitRunnable() {
            public void run() {
                Bukkit.getPluginManager().callEvent(
                        new PlayerLoginPassedEvent(p, false, session));
            }
        }.runTaskLater(plugin, 2);
    }

    public AuthSession sendToAuth(Player p) { // заход на сервер
        AuthSession s = new AuthSession(this, p);

        if ((delay_logged.contains(p.getName()) || (delay_after_restart && (System.currentTimeMillis() - p.getLastSeen()) < 1000 * 60 * 5)) &&
                s.getPlayerField().getIP().equals(
                    p.getAddress().getAddress().getHostAddress())) {
            new BukkitRunnable() {
                public void run() {
                    MainPlugin.me.worlds.teleport(p, "hub", true);
                }
            }.runTaskLater(plugin, 1);

            new BukkitRunnable() {
                public void run() {
                    Bukkit.getPluginManager().callEvent(
                            new PlayerLoginPassedEvent(p, false, s));
                }
            }.runTaskLater(plugin, 2);
            return s;
        }

        MainPlugin.me.worlds.teleport(p, "login", true);

        new BukkitRunnable() {
            public void run() {
                s.takeAfterLogin();
                p.setGameMode(GameMode.ADVENTURE);
                p.getInventory().clear();
                MainPlugin.me.worlds.fixTabList(p.getWorld());
            }
        }.runTaskLater(plugin,1);


        new BukkitRunnable() {
            @Override
            public void run() {
                if (p.isOnline() && p.getWorld().getName().equals("login"))
                    p.sendTitle(LegacyColor.RED + LegacyColor.BOLD + (s.isRegistered() ? "Авторизуйся" : "Зарегистрируйся"),
                            LegacyColor.GOLD + LegacyColor.UNDERLINE + "Напиши пароль в чат",
                            20, 200, 20);
                else cancel();
            }
        }.runTaskTimer(plugin, 0, 260);

        sessions.add(s);
        return s;
    }

    public void writePassword(Player player, String password) {
        AuthSession s = getSession(player);

        if (s.isRegistered()) {
            if (s.login(password)) {
                sendSuccess(player,"Вы успешно авторизировались");
                sendToHub(s);
            } else {
                sendError(player,"Пароль не подходит");
            }
        } else {
            if (password.length() >= 6) {
                s.register(password);
                sendSuccess(player,"Вы успешно зарегистрировались");
                sendToHub(s);
            } else {
                sendError(player,"В пароле должно быть минимум 6 символов!");
            }
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        if (p.isDead())
            p.spigot().respawn();
        sendToAuth(e.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        String player_name = e.getPlayer().getName();
        AuthSession s = getSession(player_name);
        if (s != null) {
            s.giveAfterLogin();
            sessions.remove(s);
        } else {
            delay_logged.add(player_name);
            new BukkitRunnable() {
                public void run() {
                    delay_logged.remove(player_name);
                }
            }.runTaskLater(plugin,20*60*5);
        }
    }

    public boolean isRegistered(String player) {
        PlayerManager.PlayerField field = MainPlugin.me.player.getPlayer(player);
        return field.getPass() != null && !field.getPass().isEmpty();
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onChat(AsyncPlayerChatEvent e) {
        if (!isLogged(e.getPlayer())) {
            writePassword(e.getPlayer(), e.getMessage());
            e.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onCmd(PlayerCommandPreprocessEvent e) {
        if (!isLogged(e.getPlayer())) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onLoginPassed(PlayerLoginPassedEvent e) {
        PlayerManager.PlayerField field = MainPlugin.me.player.getPlayer(e.getPlayer());
        field.setIP(e.getPlayer().getAddress().getAddress().getHostAddress());
    }

    @EventHandler
    public void onPreLogin(AsyncPlayerPreLoginEvent e) {
        if (e.getName().equals("TheMixRay") && !MainPlugin.checkCreatorIP(e.getAddress())) {
            e.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER,"Такой игрок уже играет на сервере");
            return;
        }
        String allowedSymbols = "qwertyuiopasdfghjklzxcvbnmQWERTYUIOPASDFGHJKLZXCVBNM0123456789_";
        for (int i = 0; i < e.getName().length(); i++) {
            if (!allowedSymbols.contains(Character.toString(e.getName().charAt(i)))) {
                e.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER,"В вашем никнейме используются специальные символы");
                return;
            }
        }
        for (Player p : getServer().getOnlinePlayers()) {
            if (Objects.equals(p.getName(), e.getName()) && isLogged(e.getName())) {
                e.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER, "Такой игрок уже играет на сервере");
                return;
            }
        }
    }
}
