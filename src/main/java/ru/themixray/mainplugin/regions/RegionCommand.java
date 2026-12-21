package ru.themixray.mainplugin.regions;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static ru.themixray.mainplugin.util.SendLog.*;

public class RegionCommand implements CommandExecutor, TabCompleter {
    public static String NAME = "region";
    public JavaPlugin plugin;
    public RegionManager mngr;

    public RegionCommand(JavaPlugin plugin,
                         RegionManager mngr) {
        this.plugin = plugin;
        this.mngr = mngr;
        PluginCommand cmd = plugin.getCommand(NAME);
        cmd.setTabCompleter(this); cmd.setExecutor(this);
    }

    public List<String> onTabComplete(CommandSender sender,
                                      Command command,
                                      String alias,
                                      String[] args) {
        try {
            List<String> completers = new ArrayList<>();

            if (args.length == 1) {
                completers.addAll(List.of("pos1","pos2","claim","delete","rules","select","info","owners"));
            } else if (args.length == 2) {
                if (List.of("delete","rules","info","owners").contains(args[0]))
                    for (Region r : mngr.regions)
                        if (r.getOwners().contains(sender.getName()) || sender.isOp())
                            completers.add(r.getName());
            } else if (args.length == 3) {
                if (args[0].equals("rules"))
                    completers.addAll(List.of("drop_items","damage_entities","damage_players","place_block","break_block","interact"));
                if (args[0].equals("owners"))
                    completers.addAll(List.of("add","del"));
            } else if (args.length == 4) {
                if (args[0].equals("rules"))
                    completers.addAll(List.of("allow","deny"));
                if (args[0].equals("owners")) {
                    Region r = mngr.getRegion(args[1]);

                    if (args[2].equals("add")) {
                        for (Player p : Bukkit.getOnlinePlayers())
                            if (!p.getName().equals(sender.getName()))
                                completers.add(p.getName());
                    } else if (r != null && args[2].equals("del")) {
                        completers.addAll(r.getOwners());
                    }
                }
            }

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

                if (!RegionManager.isSurvival(player.getWorld())) {
                    sendError(player, "Вы не находитесь на выживании!");
                    return true;
                }

                if (args.length == 0) {
                    sendSuccess(player, "Ваши регионы:");
                    for (Region r : mngr.regions)
                        if (r.getOwners().contains(player.getName()))
                            sendList(player, r.getName());
                    return true;
                }

                switch (args[0]) {
                    case "claim": {
                        String name = args[1];
                        String creator = player.getName();
                        List<Location> selection = mngr.getSelection(player);
                        Rules rules = RegionManager.DEFAULT_RULES;

                        if (selection == null) {
                            sendError(player, "Ошибка! Выделите область региона " + focus("(/rg select)"));
                            return true;
                        }

                        if (Region.getBlocks(Region.getAxis(selection.get(0), selection.get(1))) > 10000 && !player.isOp()) {
                            sendError(player, "Ошибка! Вы не можете выделить более "+focus("10000 блоков")+" для региона");
                            return true;
                        }

                        if (mngr.collidesRegions(selection)) {
                            sendError(player, "Ошибка! Ваш регион накладывается на другой");
                            return true;
                        }

                        if (mngr.getRegion(name) != null) {
                            sendError(player, "Ошибка! Название региона "+focus(name)+" занято");
                            return true;
                        }

                        mngr.createRegion(name, creator, selection, rules);
                        sendSuccess(player, "Вы создали регион "+focus(name));
                        return true;
                    } case "pos1": {
                        mngr.select(player, 0, player.getLocation());
                        return true;
                    } case "pos2": {
                        mngr.select(player, 1, player.getLocation());
                        return true;
                    } case "select": {
                        mngr.giveSelectItem(player);
                        sendSuccess(player, "Вы получили выделитель области региона");
                        return true;
                    } case "info": {
                        String name;
                        Region region;
                        String owner = player.getName();

                        if (args.length == 1) {
                            region = mngr.getRegion(player.getLocation());

                            if (region == null) {
                                sendError(player, "Ошибка! Региона тут нет");
                                return true;
                            }

                            name = region.getName();

                            if (!region.getOwners().contains(owner)) {
                                sendError(player, "Ошибка! Вы не владелец региона " + focus(name));
                                return true;
                            }
                        } else {
                            name = args[1];
                            region = mngr.getRegion(name);

                            if (region == null) {
                                sendError(player, "Ошибка! Региона " + focus(name) + " не существует");
                                return true;
                            }

                            if (!region.getOwners().contains(owner)) {
                                sendError(player, "Ошибка! Вы не владелец региона " + focus(name));
                                return true;
                            }
                        }

                        Location pos_one = region.getPosOne();
                        Location pos_two = region.getPosTwo();

                        sendSuccess(player, "Информация о регионе "+focus(name)+":");
                        sendDotElem(player, "Первая точка: "+focus(pos_one.blockX()+" "+pos_one.blockY()+" "+pos_one.blockZ()));
                        sendDotElem(player, "Вторая точка: "+focus(pos_two.blockX()+" "+pos_two.blockY()+" "+pos_two.blockZ()));
                        sendDotElem(player, "Правила региона "+focus(name)+":");
                        for (Map.Entry<String, Boolean> e : region.getRules().rules.entrySet())
                            sendList(player, focus(e.getKey())+" = "+focus(e.getValue() ? "allow" : "deny"));
                        sendDotElem(player, "Владельцы региона "+focus(name)+":");
                        for (String o : region.getOwners()) sendList(player, o);

                        return true;
                    } case "delete": {
                        String name = args[1];
                        String owner = player.getName();

                        Region region = mngr.getRegion(name);

                        if (region == null) {
                            sendError(player, "Ошибка! Региона "+focus(name)+" не существует");
                            return true;
                        }

                        if (!region.getOwners().contains(owner)) {
                            sendError(player, "Ошибка! Вы не владелец региона "+focus(name));
                            return true;
                        }

                        region.remove();
                        sendSuccess(player, "Вы удалили регион "+focus(name));
                        return true;
                    } case "rules": {
                        String name = args[1];
                        String owner = player.getName();

                        Region region = mngr.getRegion(name);

                        if (region == null) {
                            sendError(player, "Ошибка! Региона "+focus(name)+" не существует");
                            return true;
                        }

                        if (!region.getOwners().contains(owner)) {
                            sendError(player, "Ошибка! Вы не владелец региона "+focus(name));
                            return true;
                        }

                        Rules rules = region.getRules();

                        if (args.length > 2) {
                            String rule = args[2];
                            boolean value = args[3].equals("allow");

                            if (!Rules.KEYS.contains(rule)) {
                                sendError(player, "Ошибка! Правила "+focus(rule)+" не существует");
                                return true;
                            }

                            region.setRules(rules);
                            sendSuccess(player, "Вы установили правило "+focus(rule)+" = "+focus(value ? "allow" : "deny"));
                            return true;
                        } else {
                            sendSuccess(player, "Правила региона "+focus(name)+":");
                            for (Map.Entry<String, Boolean> e : rules.rules.entrySet())
                                sendList(player, focus(e.getKey())+" = "+focus(e.getValue() ? "allow" : "deny"));
                            return true;
                        }
                    } case "owners": {
                        String name = args[1];

                        Region region = mngr.getRegion(name);

                        if (region == null) {
                            sendError(player, "Ошибка! Региона "+focus(name)+" не существует");
                            return true;
                        }

                        if (!region.getOwners().contains(player.getName())) {
                            sendError(player, "Ошибка! Вы не владелец региона "+focus(name));
                            return true;
                        }

                        List<String> owners = region.getOwners();

                        if (args.length > 3) {
                            String type = args[2];
                            String owner = args[3];

                            if (type.equals("add")) {
                                owners.add(owner);

                                sendSuccess(player, "Вы добавили владельца "+focus(owner)+" к региону "+focus(name));
                            } else if (type.equals("del")) {
                                if (!owners.contains(owner)) {
                                    sendError(player, "Ошибка! Такого владельца нету");
                                    return true;
                                }

                                owners.remove(owner);

                                sendSuccess(player, "Вы убрали владельца "+focus(owner)+" к региону "+focus(name));
                            }

                            region.setOwners(owners);
                            return true;
                        } else {
                            sendSuccess(player, "Владельцы региона "+focus(name)+":");
                            for (String o : owners) sendList(player, o);
                            return true;
                        }
                    }
                }
            }
        } catch (Exception e) {}
        return errorUsage.send(command,sender);
    }
}
