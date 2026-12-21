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

import java.util.*;

import static org.bukkit.Bukkit.getServer;

public class InventoryCommand implements CommandExecutor, TabCompleter, Listener {
    public JavaPlugin plugin;
    public List<lastView> last_views;

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String label,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                Player player = (Player) sender;
                if (args.length == 1) {
                    Player owner = getServer().getPlayer(args[0]);
                    Inventory inventory = null;
                    if (owner != null) {
                        inventory = owner.getInventory();
                        player.openInventory(inventory);
                        return true;
                    } else {
                        inventory = Bukkit.createInventory(null,36,"Player");
                        inventory.setContents(Arrays.copyOfRange(
                                MainPlugin.me.saves.getSection(args[0])
                                .getLocation(player.getWorld().getName()).getItems(),0,36));
                        last_views.add(new lastView(args[0],
                            player.getWorld().getName(),
                            player.openInventory(inventory)));
                        return true;
                    }
                }
            }
        } catch (Exception e) {e.printStackTrace();}
        errorUsage.send(command,sender);
        return true;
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
            ItemStack[] old_items = loc.getItems();
            ItemStack[] new_items = e.getInventory().getContents();
            for (int i = 0; i < new_items.length; i++)
                old_items[i] = new_items[i];
            loc.setItems(old_items);
        }
    }

    public InventoryCommand(JavaPlugin plugin) {
        this.plugin = plugin;
        this.last_views = new ArrayList<>();

        PluginCommand cmd = plugin.getCommand("inventory");
        cmd.setTabCompleter(this); cmd.setExecutor(this);

        getServer().getPluginManager()
            .registerEvents(this,plugin);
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
