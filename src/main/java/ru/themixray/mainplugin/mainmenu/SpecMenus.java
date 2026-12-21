package ru.themixray.mainplugin.mainmenu;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.money.MoneyBalance;
import ru.themixray.mainplugin.util.CustomTextures;
import ru.themixray.mainplugin.util.MapBuilder;
import ru.themixray.mainplugin.util.menu.ButtonMenu;
import ru.themixray.mainplugin.util.SomeUtil;
import ru.themixray.mainplugin.util.LegacyColor;
import ru.themixray.mainplugin.util.menu.ItemShopMenu;
import ru.themixray.mainplugin.util.menu.ShopMenu;

import java.util.List;
import java.util.Map;

import static ru.themixray.mainplugin.util.Icons.blins;
import static ru.themixray.mainplugin.util.Icons.money;
import static ru.themixray.mainplugin.util.SomeUtil.*;

public class SpecMenus {
    public static void hatsShopMenu(Player player) {
        new ShopMenu("Магазин " + LegacyColor.GRAY + "шляп") {
            public void addHat(Player player, String hat) {
                List<Object> hat_options = MainPlugin.me.sgplus.hat_options.get(hat);
                ItemStack item = CustomTextures.me.setCustomModel(new ItemStack(Material.RED_STAINED_GLASS),hat);
                int cost = (int)hat_options.get(1);
                Map<String,Object> data = new MapBuilder<String,Object>().put("type","hat").put("hat",hat).put("cost",cost).build();
                int b = MainPlugin.me.player.getPlayer(player.getName()).getBlins();
                if (MainPlugin.me.sgplus.getElement(player.getName()).getHats().contains(hat) || player.hasPermission("mainplugin.benefits")) {
                    add(item, data, (String) hat_options.get(0), LegacyColor.GRAY + "Куплено!");
                } else {
                    if (b < cost) {
                        add(item, data, (String) hat_options.get(0),
                                LegacyColor.YELLOW + "Цена: " + LegacyColor.GOLD +
                                        LegacyColor.BOLD + cost + blins(player), "",
                                LegacyColor.RED + "У вас недостаточно блинов!");
                    } else {
                        add(item, data, (String) hat_options.get(0),
                                LegacyColor.YELLOW + "Цена: " + LegacyColor.GOLD +
                                        LegacyColor.BOLD + cost + blins(player));
                    }
                }
            }

            public void addClearHat() {
                add(CustomTextures.me.setCustomModel(new ItemStack(Material.RED_DYE),"no"),
                    new MapBuilder<String,Object>().put("type","reset").build(),
                    LegacyColor.RED +"Снять шляпу");
            }

            @Override
            public void onOpen(Player player) {
                addClearHat();
                addSplitter();
                addHat(player,"my_hat");
                addHat(player,"crown");
                addHat(player,"kaska");
                addHat(player,"hat_pan");
                addHat(player,"clown");
                addHat(player,"new_year");
                addHat(player,"blat");
                addSplitter();
                addHat(player,"winterphones");
                addHat(player,"sunglasses");
                addHat(player,"anonimus");
                addHat(player,"kitty");
                addHat(player,"amogus_mask");
                addHat(player,"siga");
                addHat(player,"small_hat");
            }

            @Override
            public boolean onClick(Player player, ItemStack item, Map<String, Object> data) {
                switch ((String) data.get("type")) {
                    case "hat" -> MainPlugin.me.sgplus.changeHat(player, (String) data.get("hat"));
                    case "reset" -> {
                        if (player.getWorld().getName().endsWith("hub")) {
                            MainPlugin.me.sgplus.getElement(player.getName()).setHatNow("");
                            player.getInventory().setHelmet(null);
                            SomeUtil.sendActionBar(player, LegacyColor.RED + "С вас снята шляпа!");
                        }
                    }
                }
                return true;
            }
        }.open(player);
    }

    public static void bomzhShopMenu(Player player) {
        ButtonMenu menu = new ButtonMenu("Меню " + LegacyColor.GRAY + "бомжика",3,MainPlugin.me);

        menu.add((p) -> {
            MainPlugin.me.bottles.getBuyerMenu().openBuyerMenu(p);
            return true;
        }, CustomTextures.me.setCustomModel(new ItemStack(Material.GLASS_BOTTLE),"green_spray"),
        3, 1, LegacyColor.GREEN + "Сдать бутылки",
        LegacyColor.DARK_GREEN + "Синие бутылки дороже!");

        menu.add((p) -> {
            new ItemShopMenu("Магазин " + LegacyColor.GRAY + "бомжика") {
                @Override
                public void onOpen(Player player) {
                    add(player,new ItemStack(Material.SPYGLASS),30);
                    add(player,new ItemStack(Material.CLOCK),20);
                    add(player,new ItemStack(Material.POISONOUS_POTATO),30);
                    add(player,new ItemStack(Material.HONEY_BOTTLE),10);
                    add(player,new ItemStack(Material.STICK),100);
                    add(player,new ItemStack(Material.IRON_NUGGET),30);
                    add(player,new ItemStack(Material.BEDROCK),250);
                    add(player,new ItemStack(Material.MILK_BUCKET),30);
                    add(player,new ItemStack(Material.BRUSH),30);
                    add(player,new ItemStack(Material.SNOWBALL,16),30);
                    add(player,new ItemStack(Material.GOAT_HORN),50);
                    add(player,new ItemStack(Material.LEATHER_LEGGINGS),20);
                    add(player,new ItemStack(Material.IRON_SHOVEL),50);

                    add(player,renameItem(CustomTextures.me.setCustomModel(new ItemStack(Material.GLOW_BERRIES,1),"mandarin"), LegacyColor.WHITE +"Мандарин"),1);
                    add(player,renameItem(CustomTextures.me.setCustomModel(new ItemStack(Material.GLOW_BERRIES,1),"christmas_candy"), LegacyColor.WHITE +"Сахарная трость"),5);
                    add(player,renameItem(CustomTextures.me.setCustomModel(new ItemStack(Material.PUMPKIN_PIE,5),"pizza"), LegacyColor.WHITE +"Пицца"),20);
                    add(player,renameItem(new ItemStack(Material.BROWN_DYE), LegacyColor.WHITE +"Коричневый краситель"+ LegacyColor.GRAY + LegacyColor.ITALIC +" (изменено)"),15);
                    add(player,renameItem(new ItemStack(Material.AMETHYST_SHARD), LegacyColor.WHITE +"На что я деньги просрал?"),500);
                    add(player,renameItem(new ItemStack(Material.OXEYE_DAISY), LegacyColor.WHITE +"Цветочек >_<"),20);
                    add(player,renameItem(new ItemStack(Material.STRING), LegacyColor.WHITE +"Шерсть лысого горного козла"),250);
                }
            }.open(player);
            return true;
        }, new ItemStack(Material.COOKIE),
        5, 1, LegacyColor.YELLOW + "Магазин бомжика",
        LegacyColor.GOLD + "Всякое барахло");

        menu.open(player);
    }

    public static void sprayAndPetsShopMenu(Player player) {
        ButtonMenu menu = new ButtonMenu(
                MainPlugin.me.resourcepack.hasResourcePack(player) ?
                    CustomTextures.me.getCustomMenu("shop_menu") :
                    "Продавец "+ LegacyColor.GRAY +"петов и спреев",
                3,MainPlugin.me);

        int l = MainPlugin.me.player.getPlayer(player).getBalance();

        menu.add((p) -> {
            MoneyBalance b = MainPlugin.me.money.getBalance(p.getName());
            if (b.count >= 150) {
                b.minus(150);
                SomeUtil.giveItem(player, MainPlugin.me.pets.getItem("pig_pet"));
                return true;
            }
            return false;
        },MainPlugin.me.pets.getItem("pig_pet"),0,0,
        LegacyColor.LIGHT_PURPLE +"Свинья",l >= 150 ?
                        new String[]{LegacyColor.YELLOW + "Цена: " + LegacyColor.GOLD + LegacyColor.BOLD +"150"+money(player)} :
                        new String[]{LegacyColor.YELLOW + "Цена: " + LegacyColor.GOLD + LegacyColor.BOLD +"150"+money(player),
                                "", LegacyColor.RED + "У вас недостаточно монет!"});

        menu.add((p) -> {
            MoneyBalance b = MainPlugin.me.money.getBalance(p.getName());
            if (b.count >= 150) {
                b.minus(150);
                SomeUtil.giveItem(player, MainPlugin.me.pets.getItem("creeper_pet"));
                return true;
            }
            return false;
        },MainPlugin.me.pets.getItem("creeper_pet"),1,0,
        LegacyColor.GREEN +"Крипер",l >= 150 ?
                        new String[]{LegacyColor.YELLOW + "Цена: " + LegacyColor.GOLD + LegacyColor.BOLD +"150"+money(player)} :
                        new String[]{LegacyColor.YELLOW + "Цена: " + LegacyColor.GOLD + LegacyColor.BOLD +"150"+money(player),
                                "", LegacyColor.RED + "У вас недостаточно монет!"});

        menu.add((p) -> {
            MoneyBalance b = MainPlugin.me.money.getBalance(p.getName());
            if (b.count >= 150) {
                b.minus(150);
                SomeUtil.giveItem(player, MainPlugin.me.pets.getItem("zombie_pet"));
                return true;
            }
            return false;
        },MainPlugin.me.pets.getItem("zombie_pet"),2,0,
        LegacyColor.BLUE +"Зомби",l >= 150 ?
                        new String[]{LegacyColor.YELLOW + "Цена: " + LegacyColor.GOLD + LegacyColor.BOLD +"150"+money(player)} :
                        new String[]{LegacyColor.YELLOW + "Цена: " + LegacyColor.GOLD + LegacyColor.BOLD +"150"+money(player),
                                "", LegacyColor.RED + "У вас недостаточно монет!"});

        menu.add((p) -> {
            MoneyBalance b = MainPlugin.me.money.getBalance(p.getName());
            if (b.count >= 150) {
                b.minus(150);
                SomeUtil.giveItem(player, MainPlugin.me.pets.getItem("dog_pet"));
                return true;
            }
            return false;
        },MainPlugin.me.pets.getItem("dog_pet"),3,0,
        LegacyColor.WHITE +"Собака",l >= 150 ?
                        new String[]{LegacyColor.YELLOW + "Цена: " + LegacyColor.GOLD + LegacyColor.BOLD +"150"+money(player)} :
                        new String[]{LegacyColor.YELLOW + "Цена: " + LegacyColor.GOLD + LegacyColor.BOLD +"150"+money(player),
                                "", LegacyColor.RED + "У вас недостаточно монет!"});

        menu.add((p) -> {
            MoneyBalance b = MainPlugin.me.money.getBalance(p.getName());
            if (b.count >= 150) {
                b.minus(150);
                SomeUtil.giveItem(player, MainPlugin.me.pets.getItem("cat_pet"));
                return true;
            }
            return false;
        },MainPlugin.me.pets.getItem("cat_pet"),4,0,
        LegacyColor.GRAY +"Кошка",l >= 150 ?
                        new String[]{LegacyColor.YELLOW + "Цена: " + LegacyColor.GOLD + LegacyColor.BOLD +"150"+money(player)} :
                        new String[]{LegacyColor.YELLOW + "Цена: " + LegacyColor.GOLD + LegacyColor.BOLD +"150"+money(player),
                                "", LegacyColor.RED + "У вас недостаточно монет!"});

        menu.add((p) -> {
            MoneyBalance b = MainPlugin.me.money.getBalance(p.getName());
            if (b.count >= 250) {
                b.minus(250);
                SomeUtil.giveItem(player, MainPlugin.me.pets.getItem("parrot_pet"));
                return true;
            }
            return false;
        },MainPlugin.me.pets.getItem("parrot_pet"),5,0,
        LegacyColor.RED +"Попугай", l >= 250 ?
                new String[]{LegacyColor.YELLOW + "Цена: " + LegacyColor.GOLD + LegacyColor.BOLD +"250"+money(player)} :
                new String[]{LegacyColor.YELLOW + "Цена: " + LegacyColor.GOLD + LegacyColor.BOLD +"250"+money(player),
                        "", LegacyColor.RED + "У вас недостаточно монет!"});

        menu.add((p) -> {
            MoneyBalance b = MainPlugin.me.money.getBalance(p.getName());
            if (b.count >= 100) {
                b.minus(100);
                SomeUtil.giveItem(player, MainPlugin.me.graffiti.getSpray("red_spray"));
                return true;
            }
            return false;
        },MainPlugin.me.graffiti.getViewSpray("red_spray"),0,1,
        LegacyColor.RED +"Красный баллончик",l >= 100 ?
                new String[]{LegacyColor.YELLOW + "Цена: " + LegacyColor.GOLD + LegacyColor.BOLD +"100"+money(player)} :
                new String[]{LegacyColor.YELLOW + "Цена: " + LegacyColor.GOLD + LegacyColor.BOLD +"100"+money(player),
                        "", LegacyColor.RED + "У вас недостаточно монет!"});

        menu.add((p) -> {
            MoneyBalance b = MainPlugin.me.money.getBalance(p.getName());
            if (b.count >= 100) {
                b.minus(100);
                SomeUtil.giveItem(player, MainPlugin.me.graffiti.getSpray("green_spray"));
                return true;
            }
            return false;
        },MainPlugin.me.graffiti.getViewSpray("green_spray"),1,1,
        LegacyColor.GREEN +"Зеленый баллончик",l >= 100 ?
                new String[]{LegacyColor.YELLOW + "Цена: " + LegacyColor.GOLD + LegacyColor.BOLD +"100"+money(player)} :
                new String[]{LegacyColor.YELLOW + "Цена: " + LegacyColor.GOLD + LegacyColor.BOLD +"100"+money(player),
                        "", LegacyColor.RED + "У вас недостаточно монет!"});

        menu.add((p) -> {
            MoneyBalance b = MainPlugin.me.money.getBalance(p.getName());
            if (b.count >= 100) {
                b.minus(100);
                SomeUtil.giveItem(player, MainPlugin.me.graffiti.getSpray("blue_spray"));
                return true;
            }
            return false;
        },MainPlugin.me.graffiti.getViewSpray("blue_spray"),2,1,
        LegacyColor.BLUE +"Синий баллончик",l >= 100 ?
                new String[]{LegacyColor.YELLOW + "Цена: " + LegacyColor.GOLD + LegacyColor.BOLD +"100"+money(player)} :
                new String[]{LegacyColor.YELLOW + "Цена: " + LegacyColor.GOLD + LegacyColor.BOLD +"100"+money(player),
                        "", LegacyColor.RED + "У вас недостаточно монет!"});

        menu.add((p) -> {
            MoneyBalance b = MainPlugin.me.money.getBalance(p.getName());
            if (b.count >= 100) {
                b.minus(100);
                SomeUtil.giveItem(player, MainPlugin.me.graffiti.getSpray("purple_spray"));
                return true;
            }
            return false;
        },MainPlugin.me.graffiti.getViewSpray("purple_spray"),3,1,
        LegacyColor.DARK_PURPLE +"Фиолетовый баллончик",l >= 100 ?
                new String[]{LegacyColor.YELLOW + "Цена: " + LegacyColor.GOLD + LegacyColor.BOLD +"100"+money(player)} :
                new String[]{LegacyColor.YELLOW + "Цена: " + LegacyColor.GOLD + LegacyColor.BOLD +"100"+money(player),
                        "", LegacyColor.RED + "У вас недостаточно монет!"});

        menu.add((p) -> {
            MoneyBalance b = MainPlugin.me.money.getBalance(p.getName());
            if (b.count >= 300) {
                b.minus(300);
                SomeUtil.giveItem(player, MainPlugin.me.graffiti.getSpray("gold_spray"));
                return true;
            }
            return false;
        },MainPlugin.me.graffiti.getViewSpray("gold_spray"),4,1,
        LegacyColor.GOLD +"Золотой баллончик",l >= 300 ?
                new String[]{LegacyColor.YELLOW + "Цена: " + LegacyColor.GOLD + LegacyColor.BOLD +"300"+money(player)} :
                new String[]{LegacyColor.YELLOW + "Цена: " + LegacyColor.GOLD + LegacyColor.BOLD +"300"+money(player),
                        "", LegacyColor.RED + "У вас недостаточно монет!"});

        menu.open(player, false);
    }

    public static void fisherShopMenu(Player player) {
        ButtonMenu menu = new ButtonMenu("Меню " + LegacyColor.GRAY + "рыбака",3,MainPlugin.me);

        menu.add((p) -> {
            MainPlugin.me.hubFeatures.openFishBuyer(p);
            return true;
        }, new ItemStack(Material.TROPICAL_FISH),
        3, 1, LegacyColor.AQUA + "Сдать рыбу",
        LegacyColor.BLUE + "Тропическая рыба дороже!");

        int l = MainPlugin.me.player.getPlayer(player).getBalance();

        menu.add((p) -> {
            MoneyBalance b = MainPlugin.me.money.getBalance(p.getName());
            if (b.count >= 100) {
                b.minus(100);
                SomeUtil.giveItem(player, new ItemStack(Material.FISHING_ROD));
                return true;
            }
            return false;
        },new ItemStack(Material.FISHING_ROD),5,1,
        LegacyColor.WHITE +"Купить удочку",l >= 100 ?
                new String[]{LegacyColor.YELLOW + "Цена: " + LegacyColor.GOLD + LegacyColor.BOLD +"100"+money(player)} :
                new String[]{LegacyColor.YELLOW + "Цена: " + LegacyColor.GOLD + LegacyColor.BOLD +"100"+money(player),
                        "", LegacyColor.RED + "У вас недостаточно монет!"});

        menu.open(player);
    }

    public static void bogachShopMenu(Player player) {
        new ItemShopMenu("Магазин " + LegacyColor.GRAY + "мафиози") {
            @Override
            public void onOpen(Player player) {
                add(player,new ItemStack(Material.OAK_CHEST_BOAT),100);
                add(player,new ItemStack(Material.OAK_BOAT),200);
                add(player,new ItemStack(Material.EGG,16),50);
                add(player,new ItemStack(Material.MAP),50);
                add(player,new ItemStack(Material.COMPASS),50);
                add(player,new ItemStack(Material.ENDER_PEARL),200);
                add(player,new ItemStack(Material.TURTLE_HELMET),300);
                add(player,new ItemStack(Material.BUNDLE),100);
            }
        }.open(player);
    }

    public static void musicShopMenu(Player player) {
        new ItemShopMenu("Магазин " + LegacyColor.GRAY + "пластинок") {
            @Override
            public void onOpen(Player player) {
                add(player,new ItemStack(Material.MUSIC_DISC_11),50);
                add(player,new ItemStack(Material.MUSIC_DISC_5),50);
                add(player,new ItemStack(Material.MUSIC_DISC_13),50);
                add(player,new ItemStack(Material.MUSIC_DISC_CAT),50);
                add(player,new ItemStack(Material.MUSIC_DISC_BLOCKS),50);
                add(player,new ItemStack(Material.MUSIC_DISC_CHIRP),50);
                add(player,new ItemStack(Material.MUSIC_DISC_FAR),50);
                add(player,new ItemStack(Material.MUSIC_DISC_MALL),50);
                add(player,new ItemStack(Material.MUSIC_DISC_MELLOHI),50);
                add(player,new ItemStack(Material.MUSIC_DISC_OTHERSIDE),50);
                add(player,new ItemStack(Material.MUSIC_DISC_PIGSTEP),50);
                add(player,new ItemStack(Material.MUSIC_DISC_RELIC),50);
                add(player,new ItemStack(Material.MUSIC_DISC_STAL),50);
                add(player,new ItemStack(Material.MUSIC_DISC_STRAD),50);
                add(player,new ItemStack(Material.MUSIC_DISC_WAIT),50);
                add(player,new ItemStack(Material.MUSIC_DISC_WARD),50);
            }
        }.open(player);
    }

    private static boolean teleportBoatman(Player p, double x, double y, double z, double yaw, double pitch) {
        if (p.getWorld().getName().equals("hub")) {
            new BukkitRunnable() {
                public void run() {
                    if (p.getWorld().getName().equals("hub")) {
                        p.teleport(
                            new Location(Bukkit.getWorld("hub"),
                            x, y, z, (float) yaw, (float) pitch));
                    }
                }
            }.runTaskLater(MainPlugin.me,20);

            p.sendTitle("Телепортация...",
                MainPlugin.me.resourcepack.hasResourcePack(p) ? CustomTextures.me.getCustomChar("ui/darkness") : "",
                15, 10, 15);
            return true;
        }
        return false;
    }

    public static void boatmanMenu(Player player) {
        ButtonMenu menu = new ButtonMenu(
                MainPlugin.me.resourcepack.hasResourcePack(player) ?
                        CustomTextures.me.getCustomMenu("map_menu") :
                        "Меню " + LegacyColor.GRAY + "островов",
                5,MainPlugin.me);

        menu.add((p) -> teleportBoatman(p,92.6,-0.5,9.8,-126,7),
        new ItemStack(Material.LIME_DYE),2, 1, LegacyColor.GREEN + "Паркур остров");

        menu.add((p) -> teleportBoatman(p,237.5,-0.5,-41.2, -176.6, -1.5),
        new ItemStack(Material.NETHER_STAR),4, 2, LegacyColor.WHITE + "Центральный остров");

        menu.add((p) -> teleportBoatman(p,153.9,-1,-82, -145, -7),
        new ItemStack(Material.SPYGLASS),2, 3, LegacyColor.YELLOW + "Необитаемый остров");

        menu.add((p) -> teleportBoatman(p,470.8,-0.5,116.6, 159, 9),
        hideFlags(new ItemStack(Material.MUSIC_DISC_PIGSTEP)),6, 3, LegacyColor.YELLOW + "Музыкальный остров");

        SomeUtil.fillMenuVoid(menu);

        menu.open(player, false);
    }
}
