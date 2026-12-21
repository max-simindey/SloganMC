package ru.themixray.mainplugin.privileges;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.json.JSONComponentSerializer;
import net.minecraft.network.protocol.game.ClientboundSetPlayerTeamPacket;
import net.minecraft.world.scores.PlayerTeam;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.v1_21_R5.entity.CraftPlayer;
import org.bukkit.craftbukkit.v1_21_R5.scoreboard.CraftScoreboard;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.auth.PlayerLoginPassedEvent;
import ru.themixray.mainplugin.event.ResourcePackLoadedEvent;
import ru.themixray.mainplugin.event.WorldTeleportEvent;
import ru.themixray.mainplugin.listeners.PlayerManager;
import ru.themixray.mainplugin.util.CustomTextures;
import ru.themixray.mainplugin.util.MapBuilder;
import ru.themixray.mainplugin.util.PermsUtil;
import ru.themixray.mainplugin.util.UnrealConfig;
import ru.themixray.mainplugin.util.*;
import ru.themixray.mainplugin.worlds.WorldSection;

import java.util.*;

import static org.bukkit.Bukkit.getPluginManager;
import static ru.themixray.mainplugin.util.SomeUtil.componentFromJson;

public class RolesManager implements Listener {
    public JavaPlugin plugin;
    public UnrealConfig config;

    public List<Role> roles;
    public Map<Player,String> temp_prefixes = new HashMap<>();

    public static PermsUtil util = new PermsUtil();

    public RolesManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.config = new UnrealConfig(plugin, "roles.yml");
        this.roles = new ArrayList<>();

        for (Map.Entry<String, Object> e : config.entrySet()) {
            Map<String,Object> data = ((Map<String, Object>) e.getValue());

            roles.add(new Role(e.getKey(),
                    getPrefix(
                        (String) data.get("prefix"),
                        (String) data.get("prefix_color")),
                    Component.text(
                        CustomTextures.me.getCustomChar((String) data.get("resourcepack_prefix"))),
                    (List<String>) data.get("permissions")
            ));
        }

        new BukkitRunnable() {
            public void run() {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    sendPrefix(player);
                    MainPlugin.me.worlds.fixTabList(player.getWorld());
                }
            }
        }.runTaskTimer(plugin, 60, 60);

        new PrivilegeCommand(plugin, this);

        getPluginManager().registerEvents(this,plugin);
    }

    private TextComponent getPrefix(String prefix, String color) {
        TextColor textColor;
        if (color.startsWith("#")) {
            String hex = color.substring(1);
            textColor = TextColor.color(
                    Integer.valueOf(hex.substring(0, 2), 16),
                    Integer.valueOf(hex.substring(2, 4), 16),
                    Integer.valueOf(hex.substring(4, 6), 16)
            );
        } else {
            textColor = new MapBuilder<String,TextColor>()
                    .put("black",       TextColor.color(0, 0, 0))
                    .put("dark_blue",   TextColor.color(0, 0, 170))
                    .put("dark_green",  TextColor.color(0, 170, 0))
                    .put("dark_aqua",   TextColor.color(0, 170, 170))
                    .put("dark_red",    TextColor.color(170, 0, 0))
                    .put("dark_purple", TextColor.color(170, 0, 170))
                    .put("gold",        TextColor.color(255, 170, 0))
                    .put("gray",        TextColor.color(170, 170, 170))
                    .put("dark_gray",   TextColor.color(85, 85, 85))
                    .put("blue",        TextColor.color(85, 85, 255))
                    .put("green",       TextColor.color(85, 255, 85))
                    .put("aqua",        TextColor.color(85, 255, 255))
                    .put("red",         TextColor.color(255, 85, 85))
                    .put("light_purple",TextColor.color(255, 85, 255))
                    .put("yellow",      TextColor.color(255, 255, 85))
                    .put("white",       TextColor.color(255, 255, 255))
                    .build().get(color);
        }
        return Component.text(prefix, textColor).decorate(TextDecoration.BOLD);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent e) {
        temp_prefixes.remove(e.getPlayer());
    }

    public boolean hasRole(Player player, String role) {
        List<Role> roles = getRoles(player);
        for (Role r : roles)
            if (r.getName().equals(role))
                return true;
        return false;
    }

    public void setTempPrefix(Player p, String prefix) {
        if (prefix == null) {
            temp_prefixes.remove(p);
        } else {
            temp_prefixes.put(p,prefix);
        }
        sendPrefix(p);
    }

    public Role getRole(String name) {
        for (Role role : roles)
            if (role.getName().equals(name))
                return role;
        return null;
    }

    public String setRoles(List<Role> roles) {
        StringBuilder privilege = new StringBuilder();
        int i = 0;
        for (Role role : roles) {
            privilege.append(role.getName());
            if (i != roles.size() - 1)
                privilege.append(",");
            i++;
        }
        return privilege.toString();
    }

    public void setRoles(PlayerManager.PlayerField field, Role... roles) {
        List<Role> rlist = Arrays.asList(roles);

        field.setPrivilege(setRoles(rlist));
        Player player = Bukkit.getPlayer(field.getName());
        if (player != null) updatePermissions(player, rlist);
    }

    public void setRoles(Player player, Role... roles) {
        List<Role> rlist = Arrays.asList(roles);

        MainPlugin.me.player.getPlayer(player).setPrivilege(setRoles(rlist));
        updatePermissions(player, rlist);
    }

    public void setRoles(Player player, List<Role> roles) {
        MainPlugin.me.player.getPlayer(player).setPrivilege(setRoles(roles));
        updatePermissions(player, roles);
    }

    public void setRoles(PlayerManager.PlayerField field, List<Role> roles) {
        field.setPrivilege(setRoles(roles));

        Player player = Bukkit.getPlayer(field.getName());
        if (player != null) updatePermissions(player, roles);
    }

    public void addRole(String player, String role_name) {
        List<Role> roles = getRoles(MainPlugin.me.player.getPlayer(player));
        Role role = getRole(role_name);
        if (roles.contains(role)) return;
        roles.add(role);
        setRoles(roles);
    }

    public void addRole(Player player, String role) {
        if (hasRole(player, role)) return;
        List<Role> roles = getRoles(player);
        roles.add(getRole(role));
        setRoles(roles);
    }

    public void removeRole(Player player, String role) {
        if (!hasRole(player, role)) return;
        List<Role> roles = getRoles(player);
        roles.removeIf((r) -> role.equals(r.getName()));
        setRoles(roles);
    }

    public void addRole(Player player, Role role) {
        if (hasRole(player, role.getName())) return;
        List<Role> roles = getRoles(player);
        roles.add(role);
        setRoles(roles);
    }

    public void removeRole(Player player, Role role) {
        if (!hasRole(player, role.getName())) return;
        List<Role> roles = getRoles(player);
        roles.removeIf((r) -> role.getName().equals(r.getName()));
        setRoles(roles);
    }

    public List<Role> getRoles(PlayerManager.PlayerField field) {
        return getRoles(field.getPrivilege());
    }

    public List<Role> getRoles(Player player) {
        return getRoles(MainPlugin.me.player.getPlayer(player).getPrivilege());
    }

    public List<Role> getRoles(String privilege) {
        List<Role> roles = new ArrayList<>();
        for (String s : privilege.split(",")) {
            if (s.isEmpty()) continue;

            Role r = getRole(s);
            if (r == null) continue;

            roles.add(r);
        }
        return roles;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        sendPrefix(e.getPlayer());
        MainPlugin.me.worlds.fixTabList(e.getPlayer().getWorld());
        updatePermissions(e.getPlayer());
    }

    @EventHandler
    public void onLogin(PlayerLoginPassedEvent e) {
        sendPrefix(e.getPlayer());
        MainPlugin.me.worlds.fixTabList(e.getPlayer().getWorld());
        updatePermissions(e.getPlayer());
    }

    @EventHandler
    public void onRPLoad(ResourcePackLoadedEvent e) {
        sendPrefix(e.getPlayer());
        MainPlugin.me.worlds.fixTabList(e.getPlayer().getWorld());
        updatePermissions(e.getPlayer());
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onWorldTP(WorldTeleportEvent e) {
        sendPrefix(e.getPlayer());
        MainPlugin.me.worlds.fixTabList(e.getTo().getWorld());
        updatePermissions(e.getPlayer());
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onTeleport(PlayerTeleportEvent e) {
        sendPrefix(e.getPlayer());
        MainPlugin.me.worlds.fixTabList(e.getTo().getWorld());
        updatePermissions(e.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        sendPrefix(e.getPlayer());
        MainPlugin.me.worlds.fixTabList(e.getPlayer().getWorld());
    }

    public TextComponent getPrefixFor(Player p, boolean has_resourcepack) {
        List<Role> roles = getRoles(p);
        TextComponent prefix = Component.empty();
        int i = 0;
        for (Role role : roles) {
            if (!role.getName().equals("default") || roles.size() == 1)
                prefix = prefix.append(has_resourcepack ? role.getResourcepackPrefix() : role.getDefaultPrefix());
            if (i == roles.size() - 1 || !has_resourcepack)
                prefix = prefix.append(Component.text(" "));
            i++;
        }
        return prefix;
    }

    public ClientboundSetPlayerTeamPacket getPacketTeam(Player player, boolean has_resourcepack) {
        String name = UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        PlayerTeam team = new PlayerTeam(((CraftScoreboard)player.getScoreboard()).getHandle(), name);
        team.setDisplayName(net.minecraft.network.chat.Component.literal(name));
        team.setPlayerPrefix(componentFromJson(
            JSONComponentSerializer.json().serialize(
                getPrefixFor(player, has_resourcepack).append(
                        Component.text(temp_prefixes.getOrDefault(player, "")))
        )));
        team.getPlayers().add(player.getName());
        return ClientboundSetPlayerTeamPacket.createAddOrModifyPacket(team, true);
    }

    public void sendPrefix(Player player) {
//        String tab_name = player.getName();
//        tab_name = getPrefixFor(player,false) + tab_name;
//        if (temp_prefixes.containsKey(player))
//            tab_name = tab_name + " " + temp_prefixes.get(player);
//
//        player.setPlayerListName(tab_name);

        for (Player receiver : player.getWorld().getPlayers()) {
            ((CraftPlayer)receiver).getHandle().connection.send(
                MainPlugin.me.resourcepack.hasResourcePack(receiver) ?
                        getPacketTeam(player, true) :
                        getPacketTeam(player, false));
            ((CraftPlayer)player).getHandle().connection.send(
                    MainPlugin.me.resourcepack.hasResourcePack(player) ?
                            getPacketTeam(receiver, true) :
                            getPacketTeam(receiver, false));
        }
    }

    public static void updatePermissions(Player player) {
        List<String> perms = new ArrayList<>();
        for (Role role : MainPlugin.me.roles.getRoles(player)) perms.addAll(role.getPermissions());
        WorldSection section = MainPlugin.me.worlds.getSection(player.getWorld().getName());
        if (section != null) perms.addAll(section.getPerms());
        util.givePerms(player, perms);
    }

    public static void updatePermissions(Player player, List<Role> roles) {
        List<String> perms = new ArrayList<>();
        for (Role role : roles) perms.addAll(role.getPermissions());
        WorldSection section = MainPlugin.me.worlds.getSection(player.getWorld().getName());
        if (section != null) perms.addAll(section.getPerms());
        util.givePerms(player, perms);
    }

    public static void updatePermissions(Player player, WorldSection section) {
        List<String> perms = new ArrayList<>();
        for (Role role : MainPlugin.me.roles.getRoles(player)) perms.addAll(role.getPermissions());
        if (section != null) perms.addAll(section.getPerms());
        util.givePerms(player, perms);
    }
}
