package ru.themixray.mainplugin.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.listeners.SavesManager;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.bukkit.Bukkit.getPlayer;
import static org.bukkit.Bukkit.getServer;

public class EnderChestCommand implements CommandExecutor, TabCompleter, Listener {
    public static String NAME = "enderchest";
    public JavaPlugin plugin;
    public List<lastView> last_views;

    public EnderChestCommand(JavaPlugin plugin) {
        this.plugin = plugin;
        this.last_views = new ArrayList<>();

        PluginCommand cmd = plugin.getCommand(NAME);
        cmd.setTabCompleter(this); cmd.setExecutor(this);

        getServer().getPluginManager()
                .registerEvents(this,plugin);
    }

    @EventHandler
    public void onInvClose(InventoryCloseEvent e) {
        lastView lv = null;
        for (lastView l:last_views) {
            if (l.view.equals(e.getView())) {
                lv = l;
                break;
            }
        }

        if (lv != null) {
            SavesManager.lastLocation loc = MainPlugin.me.saves
                    .getSection(lv.name).getLocation(lv.world);
            ItemStack[] old_items = loc.getEnder();
            ItemStack[] new_items = e.getInventory().getContents();
            for (int i = 0; i < new_items.length; i++)
                old_items[i] = new_items[i];
            loc.setEnder(old_items);
        }
    }

    public List<String> onTabComplete(CommandSender sender,
                                      Command command,
                                      String alias,
                                      String[] args) {
        try {
            List<String> completers = new ArrayList<>();
            if (args.length == 1)
                for (Player p:Bukkit.getOnlinePlayers())
                    completers.add(p.getName());
            return completers;
        } catch (Exception e) {}
        return new ArrayList<>();
    }

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String label,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                Player player = (Player) sender;
                Player owner = player;
                if (args.length == 1 && sender.hasPermission("mainplugin.open_alien_enderchest"))
                    owner = getPlayer(args[0]);

                Inventory ender;
                if (owner != null) {
                    ender = owner.getEnderChest();
                    player.openInventory(ender);
                    return true;
                } else {
                    ender = Bukkit.createInventory(null,27,"Player");
                    ender.setContents(Arrays.copyOfRange(
                            MainPlugin.me.saves.getSection(args[0])
                                    .getLocation(player.getWorld().getName()).getEnder(),0,27));
                    last_views.add(new lastView(args[0],
                            player.getWorld().getName(),
                            player.openInventory(ender)));
                    return true;
                }
            }
        } catch (Exception e) {}
        errorUsage.send(command,sender);
        return true;
    }

    class lastView {
        public String name;
        public String world;
        public InventoryView view;

        public lastView(String name,
                        String world,
                        InventoryView view) {
            this.name = name;
            this.world = world;
            this.view = view;
        }
    }
}
