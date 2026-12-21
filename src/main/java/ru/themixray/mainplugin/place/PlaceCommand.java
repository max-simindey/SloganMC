

package ru.themixray.mainplugin.place;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.money.MoneyBalance;
import ru.themixray.mainplugin.util.LegacyColor;
import ru.themixray.mainplugin.util.errorUsage;
import ru.themixray.mainplugin.util.menu.ButtonMenu;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static org.bukkit.Bukkit.getServer;
import static ru.themixray.mainplugin.util.Icons.money;
import static ru.themixray.mainplugin.util.SendLog.*;

public class PlaceCommand implements CommandExecutor, TabCompleter {
    private JavaPlugin plugin;
    private PlacesManager mngr;

    public PlaceCommand(JavaPlugin plugin, PlacesManager mngr) {
        this.plugin = plugin;
        this.mngr = mngr;

        PluginCommand cmd = plugin.getCommand("place");
        cmd.setTabCompleter(this); cmd.setExecutor(this);
    }

    public void getAll(Player player) {
        sendSuccess(player,"Список всех точек:");
        for (Place p : mngr.places) {
            String name = p.getName();
            String owner = p.getPlayer();
            if (p.isPrivate() && !player.getName().equals(owner) && !player.isOp()) continue;
            String soc = LegacyColor.RED;
            if (getServer().getPlayerExact(owner) != null)
                soc = LegacyColor.GREEN;
            Location l = p.getLoc();
            String[] pos = {
                    String.valueOf(l.getBlockX()),
                    String.valueOf(l.getBlockY()),
                    String.valueOf(l.getBlockZ()),
                    l.getWorld().getName()};
            sendList(player, focus(name) + LegacyColor.GRAY + ": (" +
                    LegacyColor.WHITE + String.join(",",pos) +
                    LegacyColor.GRAY + ") "+ soc + owner);
        }
    }

    public void setPlace(Player player, String title, boolean isprivate) {
        boolean contains = false;
        MainPlugin.me.getLogger().info(mngr.places.toString());
        for (Place p:mngr.places) {
            MainPlugin.me.getLogger().info(p.getName()+" "+title);
            if (p.getName().equals(title)) {
                contains = true;
                break;
            }
        }

        if (!contains) {
            if (!isprivate) {
                MoneyBalance b = MainPlugin.me.money.getBalance(player.getName());
                if (b.count < 20) {
                    sendError(player, "У вас недостаточно монет для создания точки! (" + LegacyColor.GOLD + LegacyColor.BOLD + "20"+money(player) + LegacyColor.RESET + LegacyColor.RED + ")");
                    MainPlugin.sendSgplusAD(player, "Создание точек бесплатно для ");
                    return;
                }
                b.minus(20);
            }
            mngr.createPlace(player,title,player.getLocation(),isprivate);
            String[] pos = {
                    Integer.toString(player.getLocation().getBlockX()),
                    Integer.toString(player.getLocation().getBlockY()),
                    Integer.toString(player.getLocation().getBlockZ()),
                    player.getLocation().getWorld().getName()};
            sendSuccess(player, "Точка " + focus(title) + " установлена в " + focus(String.join(",", pos)));
        } else {
            sendError(player,"Точка " + focus(title) + " уже существует!");
        }
    }

    public void setPlace(Player player, String title) {
        setPlace(player, title, false);
    }

    public void teleportToPlace(Player player, String title) {
        Place i = null;
        for (Place p:mngr.places) {
            if (p.getName().equals(title)) {
                i = p;
                break;
            }
        }
        Place info = i;

        if (info != null && (!info.isPrivate() || info.getPlayer().equals(player.getName()))) {
            Location location = info.getLoc();

            if (!info.isPrivate()) {
                MoneyBalance b = MainPlugin.me.money.getBalance(player.getName());
                if (b.count < 1) {
                    sendError(player, "У вас недостаточно монет для телепортации! (" + LegacyColor.GOLD + LegacyColor.BOLD + "1"+money(player) + LegacyColor.RESET + LegacyColor.RED + ")");
                    MainPlugin.sendSgplusAD(player, "Телепортация на точки бесплатна для ");
                    return;
                }
                b.minus(1);
            }

            String[] pos = {
                    Integer.toString(location.getBlockX()),
                    Integer.toString(location.getBlockY()),
                    Integer.toString(location.getBlockZ()),
                    location.getWorld().getName()};
            sendSuccess(player,"Вы были телепортированы в "
                    +focus(String.join(",", pos)));

            PlacesManager.beautyTeleport(player,location);
        }
    }

    public void deletePlace(Player player, String title) {
        Place i = null;
        for (Place p:mngr.places) {
            if (p.getName().equals(title)) {
                i = p;
                break;
            }
        }
        Place info = i;

        if (!info.getPlayer().equals(player.getName()) && !player.isOp()) {
            sendError(player,"Вы не владелец этой точки!");
            return;
        }
        mngr.removePlace(i);
        sendSuccess(player,"Точка " + focus(title) + " была удалена");
    }

    public ButtonMenu genplaceinfo(Player player, String title, List<Place> places) {
        Place i = null;
        for (Place p:places) {
            if (p.getName().equals(title)) {
                i = p;
                break;
            }
        }
        Place info = i;

        ButtonMenu menu = new ButtonMenu("Меню точки "+ LegacyColor.GRAY +title,3,plugin);

        menu.add(p -> {
            genplacesmenu(mngr.places,"",p).open(p);
            return true;
        }, new ItemStack(Material.ORANGE_CONCRETE), 1,1,
        LegacyColor.YELLOW + "Назад",
        LegacyColor.GOLD + "Вернуться к списку точек");

        String[] pos = {
                String.valueOf(info.getLoc().getBlockX()),
                String.valueOf(info.getLoc().getBlockY()),
                String.valueOf(info.getLoc().getBlockZ()),
                info.getLoc().getWorld().getName()
        };

        menu.add(p -> {
            teleportToPlace(p,title);
            return true;
        }, new ItemStack(Material.LIGHT_BLUE_CONCRETE), 3,1,
        LegacyColor.AQUA +"Телепортироваться",
        LegacyColor.BLUE +String.join(",",pos));

        menu.add(p -> {
            genplacesmenu(mngr.places,info.getPlayer(),player).open(player);
            return true;
        }, PlacesManager.getPlayerHead(info.getPlayer()), 5,1,
        LegacyColor.YELLOW +info.getPlayer(), LegacyColor.GOLD +"Получить его точки");

        if (Objects.equals(info.getPlayer(),player.getName()) || player.isOp()) {
            menu.add(p -> {
                if (info.getPlayer().equals(p.getName()) || p.isOp())
                    deletePlace(p,title);
                return true;
            }, new ItemStack(Material.RED_CONCRETE), 7,1,
                    LegacyColor.RED + "Удалить точку", LegacyColor.LIGHT_PURPLE +"/place del " + title);
        }

        return menu;
    }

    public ButtonMenu genplacesmenu(List<Place> places, String only, Player player) {
        for (int i = 0; i < places.size(); i++) {
            Place p = places.get(i);
            if (p.isPrivate() && !p.getPlayer()
                    .equals(player.getName())) {
                places.remove(i);
                i--;
            }
        }

        ButtonMenu menu = new ButtonMenu("Меню "+ LegacyColor.GRAY +"точек",2+((int)places.size()/9),plugin);

        int i = 0;
        for (Place e: places) {
            if (Objects.equals(only, "") || Objects.equals(e.getPlayer(),only)) {
                String[] pos = {
                        String.valueOf(e.getLoc().getBlockX()),
                        String.valueOf(e.getLoc().getBlockY()),
                        String.valueOf(e.getLoc().getBlockZ()),
                        e.getLoc().getWorld().getName()};
                menu.add(new ButtonMenu.onClick() {
                    public boolean run(Player p, ButtonMenu.button b, ClickType ct) {
                        genplaceinfo(p,b.item.getItemMeta().getDisplayName().replaceFirst(LegacyColor.YELLOW,""),places).open(p);
                        return true;
                    }
                    public boolean run(Player p) { return false; }
                }, new ItemStack(Material.YELLOW_CONCRETE), i-(i/9)*9,1+i/9,
                LegacyColor.YELLOW +e.getName(), LegacyColor.GOLD +String.join(",",pos),e.getPlayer());
                i++;
            }
        }

        menu.add((p) -> false,new ItemStack(Material.GRAY_STAINED_GLASS_PANE),0,0, LegacyColor.GRAY +"Пусто");
        menu.add(p -> {
            sendAlert(p,"Напишите "+focus("/place tp <название>"));
            return true;
        }, new ItemStack(Material.LIGHT_BLUE_STAINED_GLASS_PANE), 1,0,
        LegacyColor.AQUA +"Как телепортироваться на точку?",
        LegacyColor.BLUE +"/place tp <название>");
        menu.add((p) -> false,new ItemStack(Material.GRAY_STAINED_GLASS_PANE),2,0, LegacyColor.GRAY +"Пусто");

        menu.add(p -> {
                    sendAlert(p,"Напишите "+focus("/place set <название>"));
            return true;
        }, new ItemStack(Material.LIME_STAINED_GLASS_PANE), 3,0,
        LegacyColor.GREEN +"Как создать точку?",
        LegacyColor.DARK_GREEN +"/place set <название>");
        menu.add((p) -> false,new ItemStack(Material.GRAY_STAINED_GLASS_PANE),4,0, LegacyColor.GRAY +"Пусто");

        menu.add(p -> {
                    sendAlert(p,"Напишите "+focus("/place del <название>"));
            return true;
        }, new ItemStack(Material.RED_STAINED_GLASS_PANE), 5,0,
        LegacyColor.RED +"Как удалить точку?",
        LegacyColor.LIGHT_PURPLE +"/place del <название>");
        menu.add((p) -> false,new ItemStack(Material.GRAY_STAINED_GLASS_PANE),6,0, LegacyColor.GRAY +"Пусто");

        if (only.isEmpty()) {
            menu.add(p -> {
                genplacesmenu(places, p.getName(), p).open(p);
                return true;
            }, new ItemStack(Material.ORANGE_STAINED_GLASS_PANE), 7,0,
            LegacyColor.GOLD +"Мои точки",
            LegacyColor.YELLOW +"Открыть мои точки");
        } else {
            menu.add(p -> {
                genplacesmenu(places,"", p).open(p);
                return true;
            }, new ItemStack(Material.ORANGE_STAINED_GLASS_PANE), 7,0,
            LegacyColor.GOLD +"Все точки",
            LegacyColor.YELLOW +"Открыть все точки");
        }
        menu.add((p) -> false,new ItemStack(Material.GRAY_STAINED_GLASS_PANE),8,0, LegacyColor.GRAY +"Пусто");
        return menu;
    }
    
    public boolean onCommand(CommandSender sender,
                             Command command,
                             String label,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                Player player = (Player) sender;
                if (args.length > 0) {
                    if (Objects.equals(args[0],"all")) {
                        getAll(player);
                        return true;
                    } else if (Objects.equals(args[0],"set")) {
                        String title = args[1];
                        boolean alert = false;
                        if (title.startsWith("home_")) {
                            title = "_"+title;
                            alert = true;
                        }
                        boolean isprivate = false;
                        if (args.length == 3)
                            isprivate = args[2].equals("home");
                        setPlace(player,title,isprivate);
                        if (alert) sendAlert(sender,"Префикс "+focus("home")+
                                " зарезервирован под дома, название изменено на "+focus("_home_"));
                        return true;
                    } else if (Objects.equals(args[0],"tp")) {
                        teleportToPlace(player,args[1]);
                        return true;
                    } else if (Objects.equals(args[0],"del")) {
                        deletePlace(player,args[1]);
                        return true;
                    }
                } else {
                    genplacesmenu(mngr.places,"",player).open(player);
                    return true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        errorUsage.send(command,sender);
        return true;
    }
    public List<String> onTabComplete(CommandSender sender,
                                      Command command,
                                      String alias,
                                      String[] args) {
        List<String> completers = new ArrayList<>();
        if (args.length == 1) {
            completers.add("set");
            completers.add("tp");
            completers.add("del");
            completers.add("all");
        }
        if (args.length == 2) {
            if (Objects.equals(args[0], "tp")) {
                for (Place p:mngr.places) {
                    if (!p.isPrivate() || p.getPlayer().equals(sender.getName())) {
                        completers.add(p.getName());
                    }
                }
            } else if (Objects.equals(args[0], "del")) {
                for (Place p:mngr.places) {
                    if (p.getPlayer().equals(sender.getName())) {
                        completers.add(p.getName());
                    }
                }
            }
        } else if (args.length == 3) {
            if (Objects.equals(args[0], "set")) {
                completers.add("home");
            }
        }
        return completers;
    }
}
