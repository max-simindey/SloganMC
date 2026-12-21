package ru.themixray.mainplugin.npc;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import net.minecraft.world.entity.EquipmentSlot;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.configuration.MemorySection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import ru.themixray.mainplugin.mainmenu.SpecMenus;
import ru.themixray.mainplugin.minigames.abc.Minigames;
import ru.themixray.mainplugin.minigames.abc.QuickGameManager;
import ru.themixray.mainplugin.util.CustomTextures;
import ru.themixray.mainplugin.util.ConfigReader;
import ru.themixray.mainplugin.MainPlugin;

import java.util.*;

public class NPCEvents {
    private JavaPlugin plugin;
    private ConfigReader conf;
    private Map<String,npcEvent> events;
    private FileConfiguration file;

    public void createEvents() {
        create(new npcEvent() {
            private Map<Integer,String> portals;

            public List<String> getCompleters(List<String> args) {
                List<String> completers = new ArrayList<>();
                if (args.size() == 1)
                    for (World w:Bukkit.getWorlds())
                        completers.add(w.getName());
                return completers;
            }
            public String getName() {
                return "teleport";
            }
            public Map<String,Object> serialize(){
                Map<String,Object> m = new HashMap<>();
                for (Map.Entry e:portals.entrySet())
                    m.put(String.valueOf(e.getKey()),e.getValue());
                return m;
            }

            public void onSetting(Player player,
                                  NPC npc,
                                  List<String> args) {
                String w = player.getWorld().getName();
                if (args.size() > 0) w = args.get(0);
                portals.put(npc.getId(),w);
            }
            public void onClick(Player player,
                                NPC npc) {
                MainPlugin.me.worlds.teleport(
                        player,portals.get(npc.getId()));
            }
            public void onEnable() {
                portals = new HashMap<>();
                for (Map.Entry e:load(getName()).entrySet())
                    portals.put(Integer.valueOf((String)e.getKey()),(String)e.getValue());
            }
        });

        create(new npcEvent() {
            private Map<Integer,String> portals;

            public List<String> getCompleters(List<String> args) {
                return new ArrayList<>();
            }
            public String getName() {
                return "server";
            }
            public Map<String,Object> serialize(){
                Map<String,Object> m = new HashMap<>();
                for (Map.Entry e:portals.entrySet())
                    m.put(String.valueOf(e.getKey()),e.getValue());
                return m;
            }

            public void onSetting(Player player,
                                  NPC npc,
                                  List<String> args) {
                String w = player.getWorld().getName();
                if (args.size() > 0) w = args.get(0);
                portals.put(npc.getId(),w);
            }
            public void onClick(Player player,
                                NPC npc) {
                MainPlugin.me.connectServer(player,portals.get(npc.getId()));
            }
            public void onEnable() {
                portals = new HashMap<>();
                for (Map.Entry e:load(getName()).entrySet())
                    portals.put(Integer.valueOf((String)e.getKey()),(String)e.getValue());
            }
        });

        create(new npcEvent() {
            private Map<Integer,String> portals;

            public List<String> getCompleters(List<String> args) {
                return new ArrayList<>();
            }
            public String getName() {
                return "server-ip";
            }
            public Map<String,Object> serialize(){
                Map<String,Object> m = new HashMap<>();
                for (Map.Entry e:portals.entrySet())
                    m.put(String.valueOf(e.getKey()),e.getValue());
                return m;
            }

            public void onSetting(Player player,
                                  NPC npc,
                                  List<String> args) {
                String w = player.getWorld().getName();
                if (args.size() > 0) w = args.get(0);
                portals.put(npc.getId(),w);
            }
            public void onClick(Player player,
                                NPC npc) {
                MainPlugin.me.connectServerIP(player,portals.get(npc.getId()));
            }
            public void onEnable() {
                portals = new HashMap<>();
                for (Map.Entry e:load(getName()).entrySet())
                    portals.put(Integer.valueOf((String)e.getKey()),(String)e.getValue());
            }
        });

        create(new npcEvent() {
            private Map<Integer,String> cmds;

            public List<String> getCompleters(List<String> args) {
                List<String> completers = new ArrayList<>();
                if (args.size() == 1) completers.add("say");
                return completers;
            }

            public String getName() {
                return "command";
            }

            public Map<String,Object> serialize(){
                Map<String,Object> m = new HashMap<>();
                for (Map.Entry e:cmds.entrySet())
                    m.put(String.valueOf(e.getKey()),e.getValue());
                return m;
            }

            public void onSetting(Player player,
                                  NPC npc,
                                  List<String> args) {
                cmds.put(npc.getId(),String.join(" ",args));
            }
            public void onClick(Player player,
                                NPC npc) {
                player.chat("/"+cmds.get(npc.getId()));
            }
            public void onEnable() {
                cmds = new HashMap<>();
                for (Map.Entry e:load(getName()).entrySet())
                    cmds.put(Integer.valueOf((String)e.getKey()),(String)e.getValue());
            }
        });

        create(new npcEvent() {
            private Map<Integer,String> msgs;

            public List<String> getCompleters(List<String> args) {
                List<String> completers = new ArrayList<>();
                if (args.size() == 1) completers.add("привет");
                return completers;
            }

            public String getName() {
                return "message";
            }

            public Map<String,Object> serialize(){
                Map<String,Object> m = new HashMap<>();
                for (Map.Entry e:msgs.entrySet())
                    m.put(String.valueOf(e.getKey()),e.getValue());
                return m;
            }

            public void onSetting(Player player,
                                  NPC npc,
                                  List<String> args) {
                msgs.put(npc.getId(),String.join(" ",args));
            }
            public void onClick(Player player,
                                NPC npc) {
                player.sendMessage(msgs.get(npc.getId()));
            }
            public void onEnable() {
                msgs = new HashMap<>();
                for (Map.Entry e:load(getName()).entrySet())
                    msgs.put(Integer.valueOf((String)e.getKey()),(String)e.getValue());
            }
        });

        create(new npcEvent() {
            private Map<Integer,String> msgs;

            public List<String> getCompleters(List<String> args) {
                List<String> completers = new ArrayList<>();
                if (args.size() == 1) completers.add("привет");
                return completers;
            }

            public String getName() {
                return "action";
            }

            public Map<String,Object> serialize(){
                Map<String,Object> m = new HashMap<>();
                for (Map.Entry e:msgs.entrySet())
                    m.put(String.valueOf(e.getKey()),e.getValue());
                return m;
            }

            public void onSetting(Player player,
                                  NPC npc,
                                  List<String> args) {
                msgs.put(npc.getId(),String.join(" ",args));
            }
            public void onClick(Player player,
                                NPC npc) {
                player.spigot().sendMessage(ChatMessageType.ACTION_BAR,new TextComponent(msgs.get(npc.getId())));
            }
            public void onEnable() {
                msgs = new HashMap<>();
                for (Map.Entry e:load(getName()).entrySet())
                    msgs.put(Integer.valueOf((String)e.getKey()),(String)e.getValue());
            }
        });

        create(new npcEvent() {
            public List<String> getCompleters(List<String> args) {
                return new ArrayList<>();
            }
            public String getName() {
                return "join-randomrush";
            }
            public Map<String,Object> serialize(){
                return new HashMap<>();
            }
            public void onSetting(Player player,
                                  NPC npc,
                                  List<String> args) {}
            public void onClick(Player player,
                                NPC npc) {
                Minigames.joinMinigame("randomrush",player);
            }
            public void onEnable() {}
        });

        create(new npcEvent() {
            public List<String> getCompleters(List<String> args) {
                return new ArrayList<>();
            }
            public String getName() {
                return "join-bedwars";
            }
            public Map<String,Object> serialize(){
                return new HashMap<>();
            }
            public void onSetting(Player player,
                                  NPC npc,
                                  List<String> args) {}
            public void onClick(Player player,
                                NPC npc) {
                Minigames.joinMinigame("bedwars",player);
            }
            public void onEnable() {}
        });

        create(new npcEvent() {
            public List<String> getCompleters(List<String> args) {
                return new ArrayList<>();
            }
            public String getName() {
                return "join-skywars";
            }
            public Map<String,Object> serialize(){
                return new HashMap<>();
            }
            public void onSetting(Player player,
                                  NPC npc,
                                  List<String> args) {}
            public void onClick(Player player,
                                NPC npc) {
                MainPlugin.me.skywars.joinPlayer(player);
            }
            public void onEnable() {}
        });

        create(new npcEvent() {
            public List<String> getCompleters(List<String> args) {
                return new ArrayList<>();
            }
            public String getName() {
                return "join-hidenseek";
            }
            public Map<String,Object> serialize(){
                return new HashMap<>();
            }
            public void onSetting(Player player,
                                  NPC npc,
                                  List<String> args) {}
            public void onClick(Player player,
                                NPC npc) {
                MainPlugin.me.hidenseek.joinPlayer(player);
            }
            public void onEnable() {}
        });

        create(new npcEvent() {
            public List<String> getCompleters(List<String> args) {
                return new ArrayList<>();
            }
            public String getName() {
                return "join-colorbattle";
            }
            public Map<String,Object> serialize(){
                return new HashMap<>();
            }
            public void onSetting(Player player,
                                  NPC npc,
                                  List<String> args) {}
            public void onClick(Player player,
                                NPC npc) {
                MainPlugin.me.colorbattle.joinPlayer(player);
            }
            public void onEnable() {}
        });

        create(new npcEvent() {
            private Map<Integer,List<Integer>> sizes;
            public List<String> getCompleters(List<String> args) {
                List<String> completers = new ArrayList<>();
                if (args.size() == 1) {
                    completers.add("15");
                    completers.add("5");
                    completers.add("3");
                } else if (args.size() == 2) {
                    completers.add("30");
                    completers.add("15");
                    completers.add("5");
                }
                return completers;
            }
            public String getName() {
                return "join-tntrun";
            }
            public Map<String,Object> serialize(){
                Map<String,Object> m = new HashMap<>();
                for (Map.Entry e:sizes.entrySet())
                    m.put(String.valueOf(e.getKey()),e.getValue());
                return m;
            }
            public void onSetting(Player player,
                                  NPC npc,
                                  List<String> args) {
                sizes.put(npc.getId(),List.of(
                    Integer.parseInt(args.get(0)),
                    Integer.parseInt(args.get(1))));
            }
            public void onClick(Player player,
                                NPC npc) {
                List<Integer> s = sizes.get(npc.getId());
                MainPlugin.me.tntrun.join(player,s.get(0),s.get(1));
            }
            public void onEnable() {
                sizes = new HashMap<>();
                for (Map.Entry e:load(getName()).entrySet())
                    sizes.put(Integer.valueOf((String)e.getKey()),(List<Integer>)e.getValue());
            }
        });

        create(new npcEvent() {
            public List<String> getCompleters(List<String> args) {
                return new ArrayList<>();
            }
            public String getName() {
                return "referral";
            }
            public Map<String,Object> serialize(){
                return new HashMap<>();
            }
            public void onSetting(Player player,
                                  NPC npc,
                                  List<String> args) {}
            public void onClick(Player player,
                                NPC npc) {
                MainPlugin.me.menu.genReferralMainMenu(player,false);
            }
            public void onEnable() {}
        });

//        create(new npcEvent() {
//            public List<String> getCompleters(List<String> args) {
//                return new ArrayList<>();
//            }
//            public String getName() {
//                return "event";
//            }
//            public Map<String,Object> serialize(){
//                return new HashMap<>();
//            }
//            public void onSetting(Player player,
//                                  NPC npc,
//                                  List<String> args) {}
//            public void onClick(Player player,
//                                NPC npc) {
//                MainPlugin.me.menu.genEventMainMenu(player,false);
//            }
//            public void onEnable() {}
//        });

        create(new npcEvent() {
            public List<String> getCompleters(List<String> args) {
                return new ArrayList<>();
            }
            public String getName() {
                return "skypvp";
            }
            public Map<String,Object> serialize(){
                return new HashMap<>();
            }
            public void onSetting(Player player,
                                  NPC npc,
                                  List<String> args) {}
            public void onClick(Player player,
                                NPC npc) {
                MainPlugin.me.skypvp.genMenu(player);
            }
            public void onEnable() {}
        });

        create(new npcEvent() {
            public List<String> getCompleters(List<String> args) {
                return new ArrayList<>();
            }
            public String getName() {
                return "quick-game";
            }
            public Map<String,Object> serialize(){
                return new HashMap<>();
            }
            public void onSetting(Player player,
                                  NPC npc,
                                  List<String> args) {}
            public void onClick(Player player,
                                NPC npc) {
                QuickGameManager.teleportToGame(player);
            }
            public void onEnable() {}
        });

        create(new npcEvent() {
            public List<String> hats;
            public Map<String,Integer> players_hat;
            public List<String> players_cant;

            public List<String> getCompleters(List<String> args) {
                return new ArrayList<>();
            }
            public String getName() {
                return "hats-preview";
            }
            public Map<String,Object> serialize(){
                return new HashMap<>();
            }
            public void onSetting(Player player,
                                  NPC npc,
                                  List<String> args) {}
            public void onClick(Player player,
                                NPC npc) {
                if (players_cant.contains(player.getName())) return;
                if (!players_hat.containsKey(player.getName())) {
                    players_hat.put(player.getName(),0);
                } else {
                    players_hat.put(player.getName(), players_hat.get(player.getName())+1);
                    if (players_hat.get(player.getName()) >= hats.size())
                        players_hat.put(player.getName(), 0);
                }
                players_cant.add(player.getName());
                new BukkitRunnable() {
                    public void run() {
                        players_cant.remove(player.getName());
                    }
                }.runTaskLater(plugin,5);

                npc.equipItem(EquipmentSlot.HEAD,
                        CustomTextures.me.setCustomModel(new ItemStack(Material.RED_STAINED_GLASS),
                                hats.get(players_hat.get(player.getName()))),
                        player);
            }
            public void onEnable() {
                players_hat = new HashMap<>();
                players_cant = new ArrayList<>();
                hats = new ArrayList<>();
                hats.add("amogus_mask");
                hats.add("anonimus");
                hats.add("blat");
                hats.add("clown");
                hats.add("crown");
                hats.add("hat_pan");
                hats.add("kaska");
                hats.add("kitty");
                hats.add("my_hat");
                hats.add("new_year");
                hats.add("siga");
                hats.add("small_hat");
                hats.add("sunglasses");
                hats.add("winterphones");
            }
        });

        create(new npcEvent() {
            public List<String> getCompleters(List<String> args) {
                return new ArrayList<>();
            }
            public String getName() {
                return "bottles-buyer";
            }
            public Map<String,Object> serialize(){
                return new HashMap<>();
            }
            public void onSetting(Player player,
                                  NPC npc,
                                  List<String> args) {}
            public void onClick(Player player,
                                NPC npc) {
                MainPlugin.me.bottles.getBuyerMenu().openBuyerMenu(player);
            }
            public void onEnable() {}
        });

        create(new npcEvent() {
            public List<String> getCompleters(List<String> args) {
                return new ArrayList<>();
            }
            public String getName() {
                return "sprays-seller";
            }
            public Map<String,Object> serialize(){
                return new HashMap<>();
            }
            public void onSetting(Player player,
                                  NPC npc,
                                  List<String> args) {}
            public void onClick(Player player,
                                NPC npc) {
                MainPlugin.me.graffiti.genSellerMenu(player);
            }
            public void onEnable() {}
        });

        create(new npcEvent() {
            public List<String> getCompleters(List<String> args) {
                return new ArrayList<>();
            }
            public String getName() {
                return "pets-seller";
            }
            public Map<String,Object> serialize(){
                return new HashMap<>();
            }
            public void onSetting(Player player,
                                  NPC npc,
                                  List<String> args) {}
            public void onClick(Player player,
                                NPC npc) {
                MainPlugin.me.pets.genSellerMenu(player);
            }
            public void onEnable() {}
        });

        create(new npcEvent() {
            public List<String> getCompleters(List<String> args) {
                return new ArrayList<>();
            }
            public String getName() {
                return "capybara";
            }
            public Map<String,Object> serialize(){
                return new HashMap<>();
            }
            public void onSetting(Player player,
                                  NPC npc,
                                  List<String> args) {}
            public void onClick(Player player,
                                NPC npc) {
                MainPlugin.me.capybara.teleportToPlot(player);
            }
            public void onEnable() {}
        });

        create(new npcEvent() {
            public List<String> getCompleters(List<String> args) {
                return new ArrayList<>();
            }
            public String getName() {
                return "dance";
            }
            public Map<String,Object> serialize(){
                return new HashMap<>();
            }
            public void onSetting(Player player,
                                  NPC npc,
                                  List<String> args) {}
            public void onClick(Player player,
                                NPC npc) {
                MainPlugin.me.richestPlayers.dance(npc);
            }
            public void onEnable() {}
        });

        create(new npcEvent() {
            public List<String> getCompleters(List<String> args) {
                return new ArrayList<>();
            }
            public String getName() {
                return "create-duels";
            }
            public Map<String,Object> serialize(){
                return new HashMap<>();
            }
            public void onSetting(Player player,
                                  NPC npc,
                                  List<String> args) {}
            public void onClick(Player player,
                                NPC npc) {
                MainPlugin.me.duels.genDuelsCreateMainMenu(player);
            }
            public void onEnable() {}
        });

        create(new npcEvent() {
            public List<String> getCompleters(List<String> args) {
                return new ArrayList<>();
            }
            public String getName() {
                return "join-duels";
            }
            public Map<String,Object> serialize(){
                return new HashMap<>();
            }
            public void onSetting(Player player,
                                  NPC npc,
                                  List<String> args) {}
            public void onClick(Player player,
                                NPC npc) {
                MainPlugin.me.duels.genDuelsQueueMainMenu(player);
            }
            public void onEnable() {}
        });

        create(new npcEvent() {
            public List<String> getCompleters(List<String> args) {
                return new ArrayList<>();
            }
            public String getName() {
                return "quests";
            }
            public Map<String,Object> serialize(){
                return new HashMap<>();
            }
            public void onSetting(Player player,
                                  NPC npc,
                                  List<String> args) {}
            public void onClick(Player player,
                                NPC npc) {
                MainPlugin.me.quests.genMenu(player);
            }
            public void onEnable() {}
        });

        create(new npcEvent() {
            public List<String> getCompleters(List<String> args) {
                return new ArrayList<>();
            }
            public String getName() {
                return "single-menu";
            }
            public Map<String,Object> serialize(){
                return new HashMap<>();
            }
            public void onSetting(Player player,
                                  NPC npc,
                                  List<String> args) {}
            public void onClick(Player player,
                                NPC npc) {
                MainPlugin.me.menu.genHubSingleMainMenu(player);
            }
            public void onEnable() {}
        });

        create(new npcEvent() {
            public List<String> getCompleters(List<String> args) {
                return new ArrayList<>();
            }
            public String getName() {
                return "arcade-menu";
            }
            public Map<String,Object> serialize(){
                return new HashMap<>();
            }
            public void onSetting(Player player,
                                  NPC npc,
                                  List<String> args) {}
            public void onClick(Player player,
                                NPC npc) {
                MainPlugin.me.menu.genHubArcadesMainMenu(player);
            }
            public void onEnable() {}
        });

        create(new npcEvent() {
            public List<String> getCompleters(List<String> args) {
                return new ArrayList<>();
            }
            public String getName() {
                return "survival-menu";
            }
            public Map<String,Object> serialize(){
                return new HashMap<>();
            }
            public void onSetting(Player player,
                                  NPC npc,
                                  List<String> args) {}
            public void onClick(Player player,
                                NPC npc) {
                MainPlugin.me.menu.genHubSurvivalMainMenu(player);
            }
            public void onEnable() {}
        });

        create(new npcEvent() {
            public List<String> getCompleters(List<String> args) {
                return new ArrayList<>();
            }
            public String getName() {
                return "pvp-menu";
            }
            public Map<String,Object> serialize(){
                return new HashMap<>();
            }
            public void onSetting(Player player,
                                  NPC npc,
                                  List<String> args) {}
            public void onClick(Player player,
                                NPC npc) {
                MainPlugin.me.menu.genHubPvpMainMenu(player);
            }
            public void onEnable() {}
        });

        create(new npcEvent() {
            public List<String> getCompleters(List<String> args) {
                return new ArrayList<>();
            }
            public String getName() {
                return "hats-shop";
            }
            public Map<String,Object> serialize(){
                return new HashMap<>();
            }
            public void onSetting(Player player,
                                  NPC npc,
                                  List<String> args) {}
            public void onClick(Player player,
                                NPC npc) {
                SpecMenus.hatsShopMenu(player);
            }
            public void onEnable() {}
        });

        create(new npcEvent() {
            public List<String> getCompleters(List<String> args) {
                return new ArrayList<>();
            }
            public String getName() {
                return "bomzh-shop";
            }
            public Map<String,Object> serialize(){
                return new HashMap<>();
            }
            public void onSetting(Player player,
                                  NPC npc,
                                  List<String> args) {}
            public void onClick(Player player,
                                NPC npc) {
                SpecMenus.bomzhShopMenu(player);
            }
            public void onEnable() {}
        });

        create(new npcEvent() {
            public List<String> getCompleters(List<String> args) {
                return new ArrayList<>();
            }
            public String getName() {
                return "spray-and-pets-shop";
            }
            public Map<String,Object> serialize(){
                return new HashMap<>();
            }
            public void onSetting(Player player,
                                  NPC npc,
                                  List<String> args) {}
            public void onClick(Player player,
                                NPC npc) {
                SpecMenus.sprayAndPetsShopMenu(player);
            }
            public void onEnable() {}
        });

        create(new npcEvent() {
            public List<String> getCompleters(List<String> args) {
                return new ArrayList<>();
            }
            public String getName() {
                return "fisher-shop";
            }
            public Map<String,Object> serialize(){
                return new HashMap<>();
            }
            public void onSetting(Player player,
                                  NPC npc,
                                  List<String> args) {}
            public void onClick(Player player,
                                NPC npc) {
                SpecMenus.fisherShopMenu(player);
            }
            public void onEnable() {}
        });

        create(new npcEvent() {
            public List<String> getCompleters(List<String> args) {
                return new ArrayList<>();
            }
            public String getName() {
                return "bogach-shop";
            }
            public Map<String,Object> serialize(){
                return new HashMap<>();
            }
            public void onSetting(Player player,
                                  NPC npc,
                                  List<String> args) {}
            public void onClick(Player player,
                                NPC npc) {
                SpecMenus.bogachShopMenu(player);
            }
            public void onEnable() {}
        });

        create(new npcEvent() {
            public List<String> getCompleters(List<String> args) {
                return new ArrayList<>();
            }
            public String getName() {
                return "boat-menu";
            }
            public Map<String,Object> serialize(){
                return new HashMap<>();
            }
            public void onSetting(Player player,
                                  NPC npc,
                                  List<String> args) {}
            public void onClick(Player player,
                                NPC npc) {
                SpecMenus.boatmanMenu(player);
            }
            public void onEnable() {}
        });

        create(new npcEvent() {
            public List<String> getCompleters(List<String> args) {
                return new ArrayList<>();
            }
            public String getName() {
                return "music-shop";
            }
            public Map<String,Object> serialize(){
                return new HashMap<>();
            }
            public void onSetting(Player player,
                                  NPC npc,
                                  List<String> args) {}
            public void onClick(Player player,
                                NPC npc) {
                SpecMenus.musicShopMenu(player);
            }
            public void onEnable() {}
        });
    }

    public NPCEvents(JavaPlugin plugin) {
        this.plugin = plugin;
        this.conf = new ConfigReader(plugin,
                "./","events.yml");
        this.conf.saveDefaultConfig();
        this.file = this.conf.getConfig();
        events = new HashMap<>();
        createEvents();
    }

    public void saveAll() {
        for (npcEvent e:events.values())
            file.set(e.getName(),e.serialize());
        conf.saveConfig();
    }

    public Map<String,Object> load(String name) {
        Object g = file.get(name);
        if (g == null) return new HashMap<>();
        else return ((MemorySection)g).getValues(true);
    }
    private void create(npcEvent e) {
        events.put(e.getName(),e);
        e.onEnable();
    }

    public npcEvent getEvent(String name) {
        return events.getOrDefault(name,new npcEvent(){
            public String getName(){return"null";}
            public List<String> getCompleters(List<String> args){return new ArrayList<>();}
            public void onSetting(Player player, NPC npc, List<String>args){}
            public void onClick(Player player, NPC npc){}
            public void onEnable(){}
            public Map<String,Object> serialize(){return new HashMap<>();}
        });
    }

    public boolean isExists(String name) {
        return events.containsKey(name);
    }
    public List<npcEvent> getEvents() {
        return new ArrayList<>(events.values());
    }

    public interface npcEvent {
        default void onClick(Player player, NPC npc) {}

        String getName();
        List<String> getCompleters(List<String> args);
        void onSetting(Player player, NPC npc, List<String> args);
        void onEnable();
        Map<String,Object> serialize();
    }
}
