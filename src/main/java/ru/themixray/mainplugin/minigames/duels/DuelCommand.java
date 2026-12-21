package ru.themixray.mainplugin.minigames.duels;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.ClickEvent;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.util.*;
import ru.themixray.mainplugin.util.*;
import ru.themixray.mainplugin.util.menu.ButtonMenu;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static ru.themixray.mainplugin.util.SendLog.*;

public class DuelCommand implements CommandExecutor, TabCompleter, Listener {
    public Map<String,String> calls = new HashMap<>();
    public static String NAME = "duel";
    public JavaPlugin plugin;

    public DuelCommand(JavaPlugin plugin) {
        this.plugin = plugin;
        PluginCommand cmd = plugin.getCommand(NAME);
        cmd.setTabCompleter(this); cmd.setExecutor(this);
    }

    public List<String> onTabComplete(CommandSender sender,
                                      Command command,
                                      String alias,
                                      String[] args) {
        try {
            List<String> completers = new ArrayList<>();

            if (args.length == 1)
                for (Player p:Bukkit.getWorld("duels_hub").getPlayers())
                    completers.add(p.getName());
            return completers;
        } catch (Exception e) {}
        return new ArrayList<>();
    }

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String alias,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                Player player = (Player) sender;
                if (args.length >= 2 && player.getWorld().getName().equals("duels_hub")) {
                    Player to = Bukkit.getPlayer(args[1]);
                    if (to != null && !to.getName().equals(player.getName())) {
                        if (args[0].equals("call")) {
                            if (player.getWorld().getName().equals("duels_hub") &&
                                    to.getWorld().getName().equals("duels_hub")) {
                                KitManager.Kit kit;
                                if (args.length == 3) {
                                    kit = MainPlugin.me.duels.kits.getKit(args[2]);
                                } else {
                                    ButtonMenu menu = new ButtonMenu("Меню " + LegacyColor.GRAY + "дуэли", 3, plugin);

                                    menu.add((p) -> {
                                                player.performCommand("duel call " + args[1] + " classic");
                                                return true;
                                            }, SomeUtil.enchantedItem(new ItemStack(Material.NETHERITE_HELMET)), 1, 1,
                                            LegacyColor.WHITE + "Классик",
                                            LegacyColor.GRAY + "Незеритка, 1 тотем, для классик пвп");

                                    menu.add((p) -> {
                                                player.performCommand("duel call " + args[1] + " noob");
                                                return true;
                                            }, new ItemStack(Material.WOODEN_SWORD), 2, 1,
                                            LegacyColor.WHITE + "Бомжик",
                                            LegacyColor.GRAY + "Кожанка, меч и яблоки");

                                    menu.add((p) -> {
                                                player.performCommand("duel call " + args[1] + " normal");
                                                return true;
                                            }, SomeUtil.enchantedItem(new ItemStack(Material.DIAMOND_HELMET)), 3, 1,
                                            LegacyColor.WHITE + "Нормал",
                                            LegacyColor.GRAY + "Алмазка, меч и геплы");

                                    menu.add((p) -> {
                                                player.performCommand("duel call " + args[1] + " crystal");
                                                return true;
                                            }, new ItemStack(Material.END_CRYSTAL), 4, 1,
                                            LegacyColor.WHITE + "Кристаллы-якори",
                                            LegacyColor.GRAY + "Кристалл-пвп");

                                    menu.add((p) -> {
                                                player.performCommand("duel call " + args[1] + " combo");
                                                return true;
                                            }, new ItemStack(Material.DIAMOND_BOOTS), 5, 1,
                                            LegacyColor.WHITE + "Комбо",
                                            LegacyColor.GRAY + "Кожанка и алмазка, сами решайте как пвпшится");

                                    menu.add((p) -> {
                                                player.performCommand("duel call " + args[1] + " " + List.of("classic", "noob", "normal", "crystal", "combo").get(SomeUtil.randint(0, 4)));
                                                return true;
                                            }, CustomTextures.me.setCustomModel(new ItemStack(Material.BLACK_DYE), "question"), 7, 1,
                                            LegacyColor.WHITE + "Рандом кит",
                                            LegacyColor.GRAY + "Рандомный кит из этих всех");

                                    menu.add((p) -> {
                                                MainPlugin.me.duels.genDuelsCallMainMenu(p);
                                                return true;
                                            }, CustomTextures.me.setCustomModel(
                                                    new ItemStack(Material.RED_DYE), "no"),
                                            8, 0, LegacyColor.RED + "Назад");

                                    player.closeInventory();
                                    player.updateInventory();
                                    new BukkitRunnable() {
                                        public void run() {
                                            menu.open(player);
                                        }
                                    }.runTaskLater(plugin,10);
                                    return true;
                                }

                                if (kit != null) {
                                    MainPlugin.me.duels.create(player, false, kit);
                                    sendAlert(sender,"Запрос на дуэль отправлена " + focus(to.getName()));

                                    SendLog.sendAlert(to,
                                        (TextComponent) Component.text(focus(player.getName()) + " хочет дуэль с вами ")
                                            .append(Component.text(LegacyColor.GREEN + LegacyColor.BOLD + "[✔]")
                                                .clickEvent(net.kyori.adventure.text.event.ClickEvent.runCommand("/duel yes " + player.getName())))
                                            .appendSpace()
                                            .append(Component.text(LegacyColor.RED + LegacyColor.BOLD + "[✖]")
                                                .clickEvent(ClickEvent.runCommand("/duel no " + player.getName()))));

                                    calls.put(player.getName(), to.getName());
                                }
                                return true;
                            }
                        } else if (args[0].equals("yes")) {
                            if (player.getWorld().getName().equals("duels_hub")) {
                                if (calls.containsKey(to.getName()) && calls.get(to.getName()).equals(player.getName())) {
                                    calls.remove(to.getName());
                                    DuelsProcess pr = MainPlugin.me.duels.getProcess(to);
                                    if (pr != null && !pr.getStarted()) {
                                        pr.join(player);
                                        sendSuccess(to,focus(player.getName()) + " принял дуэль с вами");
                                        sendSuccess(player,"Вы приняли дуэль с " + focus(to.getName()));
                                        return true;
                                    }
                                }
                            }
                        } else if (args[0].equals("no")) {
                            if (player.getWorld().getName().equals("duels_hub")) {
                                if (calls.containsKey(to.getName()) && calls.get(to.getName()).equals(player.getName())) {
                                    calls.remove(to.getName());
                                    DuelsProcess pr = MainPlugin.me.duels.getProcess(to);
                                    if (pr != null && !pr.getStarted()) {
                                        pr.quit(to, true);
                                        sendError(to, "Запрос на дуэль отклонен!");
                                        sendSuccess(player, "Вы отклонили дуэль с " + focus(to.getName()));
                                        return true;
                                    }
                                }
                            }
                        }

                    }
                }
            }
        } catch (Exception e) {e.printStackTrace();}
        errorUsage.send(command,sender);
        return true;
    }
}
