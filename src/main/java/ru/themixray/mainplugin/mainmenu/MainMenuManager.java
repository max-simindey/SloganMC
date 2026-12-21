package ru.themixray.mainplugin.mainmenu;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.*;
import ru.themixray.mainplugin.listeners.PlayerManager;
import ru.themixray.mainplugin.listeners.SGplusListener;
import ru.themixray.mainplugin.minigames.abc.Minigame;
import ru.themixray.mainplugin.minigames.abc.Minigames;
import ru.themixray.mainplugin.minigames.abc.QuickGameManager;
import ru.themixray.mainplugin.minigames.bedwars.BedwarsProcess;
import ru.themixray.mainplugin.minigames.colorbattle.ColorbattleProcess;
import ru.themixray.mainplugin.minigames.duels.DuelsProcess;
import ru.themixray.mainplugin.minigames.hidenseek.HidenseekProcess;
import ru.themixray.mainplugin.minigames.skywars.SkywarsProcess;
import ru.themixray.mainplugin.minigames.tntrun.TntrunProcess;
import ru.themixray.mainplugin.site.MainSite;
import ru.themixray.mainplugin.util.CustomTextures;
import ru.themixray.mainplugin.util.SendLog;
import ru.themixray.mainplugin.util.SomeUtil;
import ru.themixray.mainplugin.util.menu.ButtonMenu;
import ru.themixray.mainplugin.util.LegacyColor;
import ru.themixray.mainplugin.event.WorldTeleportEvent;
import ru.themixray.mainplugin.worlds.WorldInfo;
import ru.themixray.mainplugin.worlds.WorldSection;

import java.util.Arrays;
import java.util.List;

import static ru.themixray.mainplugin.util.Icons.blins;
import static ru.themixray.mainplugin.util.Icons.money;
import static ru.themixray.mainplugin.util.SendLog.*;

public class MainMenuManager implements Listener {
    private final ItemStack item;
    private final JavaPlugin plugin;

    public MainMenuManager(JavaPlugin plugin) {
        this.plugin = plugin;

        item = new ItemStack(Material.KNOWLEDGE_BOOK);
        ItemMeta itemmeta = item.getItemMeta();
        itemmeta.setDisplayName(LegacyColor.GREEN +"Главное меню");
        itemmeta.setLore(List.of(LegacyColor.fromHex("#37c537")+"Открыть главную менюшку"));
        item.setItemMeta(itemmeta);

        new MenuCommand(plugin,this);
        new DiscordCommand(plugin,this);
        new SiteCommand(plugin,this);
        new RulesCommand(plugin,this);
        new DonateCommand(plugin,this);
        new VoteCommand(plugin,this);
        new TelegramCommand(plugin,this);

        plugin.getServer()
            .getPluginManager()
            .registerEvents(
            this,plugin);
    }

    public boolean isMenuItem(ItemStack item) {
        return !(item == null) && this.item.getType()
                .equals(item.getType()) && this.item.getItemMeta()
                .getDisplayName().equals(item.getItemMeta().getDisplayName());
    }

    public void setMenu(Player player) {
        if (!MainPlugin.me.player.getPlayer(player).getMenuView()) {
            ItemStack[] items = player.getInventory().getContents();
            for (int i = 0; i < items.length; i++) {
                ItemStack item = items[i];
                if (item != null && isMenuItem(item)) {
                    player.getInventory().setItem(i, null);
                }
            }
        } else {
            if (player.getWorld().getName().endsWith("hub")) {
                if (isMenuItem(player.getInventory().getItem(9)))
                    player.getInventory().setItem(9, null);

                ItemStack wi = player.getInventory().getItem(0);
                if (wi != null && !isMenuItem(wi)) {
                    int fe = player.getInventory().firstEmpty();
                    if (fe == -1) player.getWorld().dropItem(player.getLocation(), wi);
                    else player.getInventory().setItem(fe, wi);
                }
                player.getInventory().setItem(0, this.item);
            } else {
                ItemStack wi = player.getInventory().getItem(9);
                if (wi != null && !isMenuItem(wi)) {
                    int fe = player.getInventory().firstEmpty();
                    if (fe == -1) player.getWorld().dropItem(player.getLocation(), wi);
                    else player.getInventory().setItem(fe, wi);
                }
                player.getInventory().setItem(9, this.item);
            }
        }
    }

    public void sendLink(Player p,String link) {
        int max_len = 30;
        String shorted_link = link;
        if (link.length() >= max_len) shorted_link = link.substring(0,max_len-4)+"...";
        SendLog.sendAlert(p, Component.text("Ссылка: "+focus(LegacyColor.UNDERLINE +shorted_link)).clickEvent(ClickEvent.openUrl(link)));
    }

    public ItemStack enchantedItem(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        meta.addEnchant(Enchantment.UNBREAKING,1,true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        item.setItemMeta(meta);
        return item;
    }

    public ItemStack getPlayerHead(Player player) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta sm = (SkullMeta) head.getItemMeta();
        sm.setDisplayName(player.getName());
        sm.setOwningPlayer(player);
        head.setItemMeta(sm);
        return head;
    }

    public void genDonateMenu(Player player,Runnable before) {
        if (MainPlugin.me.resourcepack.hasResourcePack(player)) {
            genDonateBlinsMenu(player, before);
        } else {
            ButtonMenu menu = new ButtonMenu("Меню "+ LegacyColor.GRAY +"доната",5,plugin);

            menu.add((p) -> {
                        p.chat("/help pay");
                        return true;
                    },getPlayerHead(player),1,1,
                    LegacyColor.YELLOW +"Перевести деньги игроку",
                    LegacyColor.GOLD +"/pay <никнейм> <число>");

            menu.add((p) -> false,
                    new ItemStack(Material.HONEYCOMB),
                    5,1, LegacyColor.GOLD +"Ваш баланс",
                    LegacyColor.GOLD + LegacyColor.BOLD +MainPlugin.me.money.getBalance(player.getName()).count+money(player),
                    LegacyColor.GOLD + LegacyColor.BOLD +MainPlugin.me.player.getPlayer(player).getBlins()+blins(player));

            menu.add((p) -> false,
                    new ItemStack(Material.HONEYCOMB_BLOCK),6,1,
                    LegacyColor.GOLD +"Баланс банка",
                    LegacyColor.GOLD + LegacyColor.BOLD +MainPlugin.me.money.getBank()+money(player));


            if (MainPlugin.me.resourcepack.hasResourcePack(player)) {
                menu.add((p) -> {
                            sendLink(p, MainSite.getQuickpayPage(p.getName(), '0', 5));
                            return true;
                        }, CustomTextures.me.setCustomModel(new ItemStack(Material.ORANGE_DYE), "blins_1"), 1, 3,
                        LegacyColor.GOLD + "10 блинов",
                        LegacyColor.YELLOW + "Купить " + LegacyColor.GOLD + LegacyColor.BOLD + "10"+blins(player) + LegacyColor.YELLOW + " за 5Р");

                menu.add((p) -> {
                            sendLink(p, MainSite.getQuickpayPage(p.getName(), '0', 10));
                            return true;
                        }, CustomTextures.me.setCustomModel(new ItemStack(Material.ORANGE_DYE), "blins_2"), 2, 3,
                        LegacyColor.GOLD + "20 блинов",
                        LegacyColor.YELLOW + "Купить " + LegacyColor.GOLD + LegacyColor.BOLD + "20"+blins(player) + LegacyColor.YELLOW + " за 10Р");

                menu.add((p) -> {
                            sendLink(p, MainSite.getQuickpayPage(p.getName(), '0', 25));
                            return true;
                        }, CustomTextures.me.setCustomModel(new ItemStack(Material.ORANGE_DYE), "blins_3"), 3, 3,
                        LegacyColor.GOLD + "50 блинов",
                        LegacyColor.YELLOW + "Купить " + LegacyColor.GOLD + LegacyColor.BOLD + "50"+blins(player) + LegacyColor.YELLOW + " за 25Р");
            } else {
                menu.add((p) -> {
                            sendLink(p, MainSite.getQuickpayPage(p.getName(), '0', 5));
                            return true;
                        }, new ItemStack(Material.GOLD_NUGGET), 1, 3,
                        LegacyColor.GOLD + "10 блинов",
                        LegacyColor.YELLOW + "Купить " + LegacyColor.GOLD + LegacyColor.BOLD + "10"+blins(player) + LegacyColor.YELLOW + " за 5Р");

                menu.add((p) -> {
                            sendLink(p, MainSite.getQuickpayPage(p.getName(), '0', 10));
                            return true;
                        }, new ItemStack(Material.GOLD_INGOT), 2, 3,
                        LegacyColor.GOLD + "20 блинов",
                        LegacyColor.YELLOW + "Купить " + LegacyColor.GOLD + LegacyColor.BOLD + "20"+blins(player) + LegacyColor.YELLOW + " за 10Р");

                menu.add((p) -> {
                            sendLink(p, MainSite.getQuickpayPage(p.getName(), '0', 25));
                            return true;
                        }, new ItemStack(Material.GOLD_BLOCK), 3, 3,
                        LegacyColor.GOLD + "50 блинов",
                        LegacyColor.YELLOW + "Купить " + LegacyColor.GOLD + LegacyColor.BOLD + "50"+blins(player) + LegacyColor.YELLOW + " за 25Р");
            }

            menu.add((p) -> {
                        sendLink(p, MainSite.my_url+"/donate");
                        return true;
                    },new ItemStack(Material.ENDER_PEARL),4,3,
                    LegacyColor.BLUE +"Сайт",
                    LegacyColor.AQUA +"Задонатить на сайте");

            menu.add((p) -> {
                        p.chat("/help replenish");
                        return true;
                    },new ItemStack(Material.DIAMOND),2,1,
                    LegacyColor.AQUA +"Положить монеты",
                    LegacyColor.BLUE +"Положить золото на баланс");

            menu.add((p) -> {
                        genWithdrawMenu(player,before,1,0,0);
                        return true;
                    },new ItemStack(Material.EMERALD),3,1,
                    LegacyColor.GREEN +"Снять монеты",
                    LegacyColor.DARK_GREEN +"Снять золото с баланса");

            if (MainPlugin.me.roles.hasRole(player, "sg")) {
                String[] lore = new String[1 + MainPlugin.me.sgFeatures.size()];
                lore[0] = LegacyColor.GRAY + MainPlugin.me.sgCost +" рублей " + LegacyColor.GRAY +"(куплено)";
                for (int i = 1; i <= MainPlugin.me.sgFeatures.size(); i++)
                    lore[i] = LegacyColor.GRAY + "▸ " + MainPlugin.me.sgFeatures.get(i-1);

                menu.add((p) -> {
                            sendLink(p, MainSite.my_url + "/donate?page=2");
                            return true;
                        },enchantedItem(new ItemStack(Material.STONE_SWORD)),6,3,
                        LegacyColor.WHITE + "Купить "+ LegacyColor.BOLD +"SG", lore);
            } else {
                String[] lore = new String[1 + MainPlugin.me.sgFeatures.size()];
                lore[0] = LegacyColor.GRAY + MainPlugin.me.sgCost +" рублей";
                for (int i = 1; i <= MainPlugin.me.sgFeatures.size(); i++)
                    lore[i] = LegacyColor.GRAY + "▸ " + MainPlugin.me.sgFeatures.get(i-1);

                menu.add((p) -> {
                            sendLink(p, MainSite.my_url + "/donate?page=2");
                            return true;
                        },new ItemStack(Material.STONE_SWORD),6,3,
                        LegacyColor.WHITE + "Купить "+ LegacyColor.BOLD +"SG",lore);
            }

            if (MainPlugin.me.roles.hasRole(player, "sgplus")) {
                String[] lore = new String[1 + MainPlugin.me.sgplusFeatures.size()];
                lore[0] = LegacyColor.YELLOW + MainPlugin.me.sgplusCost +" рублей "+ LegacyColor.GRAY +"(куплено)";
                for (int i = 1; i <= MainPlugin.me.sgplusFeatures.size(); i++)
                    lore[i] = LegacyColor.YELLOW + "▸ " + MainPlugin.me.sgplusFeatures.get(i-1);

                menu.add((p) -> {
                            sendLink(p, MainSite.my_url + "/donate?page=1");
                            return true;
                        }, new ItemStack(Material.GOLDEN_SWORD),7,3,
                        LegacyColor.GOLD + "Купить "+ LegacyColor.BOLD +"SG+",lore);
            } else {
                String[] lore = new String[1 + MainPlugin.me.sgplusFeatures.size()];
                lore[0] = LegacyColor.YELLOW + MainPlugin.me.sgplusCost +" рублей";
                for (int i = 1; i <= MainPlugin.me.sgplusFeatures.size(); i++)
                    lore[i] = LegacyColor.YELLOW + "▸ " + MainPlugin.me.sgplusFeatures.get(i-1);

                menu.add((p) -> {
                            sendLink(p, MainSite.my_url + "/donate?page=1");
                            return true;
                        }, new ItemStack(Material.GOLDEN_SWORD),7,3,
                        LegacyColor.GOLD + "Купить "+ LegacyColor.BOLD +"SG+",lore);
            }

            menu.add((p)->{
                        before.run();
                        return true;
                    }, CustomTextures.me.setCustomModel(new ItemStack(
                            Material.RED_DYE),"no"),
                    8,0, LegacyColor.RED +"Назад");

            menu.open(player);
        }
    }

    public void setDonateTabs(String tab, ButtonMenu menu, Runnable before) {
        menu.add((p) -> {
                    genDonateBlinsMenu(p, before);
                    return true;
                }, CustomTextures.me.setCustomModel(
                        new ItemStack(Material.RABBIT_FOOT),
                        (tab.equals("blin") ? "selected_" : "") + "blin_tab"),
                0, 0,
                LegacyColor.GOLD + "Блины",
                LegacyColor.YELLOW + "Покупка шляп",
                LegacyColor.YELLOW + "Покупка скинов для капибары",
                LegacyColor.YELLOW + "Покупка авто-продажи для капибары",
                LegacyColor.YELLOW + "Покупка тем для капибары");

        menu.add((p) -> {
                    genDonateSgMenu(p, before);
                    return true;
                }, CustomTextures.me.setCustomModel(
                        new ItemStack(Material.RABBIT_FOOT),
                        (tab.equals("sg") ? "selected_" : "") + "sg_tab"),
                1, 0,
                LegacyColor.WHITE + "Привилегия SG",
                LegacyColor.GRAY +"Перевод монет без комиссии",
                LegacyColor.GRAY +"Красивые партиклы под ногами",
                LegacyColor.GRAY +"Бесплатный запуск миниигр",
                LegacyColor.GRAY +"Проходки на все приватные миры",
                LegacyColor.GRAY +"Нереальный префикс в табе");

        menu.add((p) -> {
                    genDonateSgplusMenu(p, before);
                    return true;
                }, CustomTextures.me.setCustomModel(
                        new ItemStack(Material.RABBIT_FOOT),
                        (tab.equals("sgplus") ? "selected_" : "") + "sgplus_tab"),
                2, 0,
                LegacyColor.GOLD + "Привилегия SG+",
                LegacyColor.YELLOW + "Проходки на все приватные миры",
                LegacyColor.YELLOW + "Красивые партиклы под ногами",
                LegacyColor.YELLOW + "Все нереальные шапки в хабах",
                LegacyColor.YELLOW + "Команда /back",
                LegacyColor.YELLOW + "Бесплатный запуск миниигр",
                LegacyColor.YELLOW + "Бесплатное создание и телепорт /place",
                LegacyColor.YELLOW + "Перевод монет без комиссии",
                LegacyColor.YELLOW + "Бесплатный пропуск уровней на паркуре",
                LegacyColor.YELLOW + "Команда /color",
                LegacyColor.YELLOW + "Темы для плотов в капибаре",
                LegacyColor.YELLOW + "Бесплатные скины для капибары",
                LegacyColor.YELLOW + "Бесконечность домов в выживании",
                LegacyColor.YELLOW + "Можно уведомлять @everyone в чате",
                LegacyColor.YELLOW + "Команда /ёжик",
                LegacyColor.YELLOW + "Нереальный префикс в табе");
    }

    public void addDescBtn(ButtonMenu menu, ItemStack item, int x, int y, String name, String... desc) {
        menu.add((p) -> false, item, x, y, LegacyColor.WHITE + name, Arrays.stream(desc).map((s) -> LegacyColor.GRAY + s).toArray(String[]::new));
    }

    public void addDescBtn(ButtonMenu menu, Material material, String custom_model_name, int x, int y, String name, String... desc) {
        addDescBtn(menu, CustomTextures.me.setCustomModel(new ItemStack(material),custom_model_name), x, y, name, desc);
    }
    public void addDescBtn(ButtonMenu menu, String custom_icon_name, int x, int y, String name, String... desc) {
        addDescBtn(menu, CustomTextures.me.setCustomModel(new ItemStack(Material.RABBIT_FOOT),custom_icon_name), x, y, name, desc);
    }

    public void addDescBtn(ButtonMenu menu, Material material, int x, int y, String name, String... desc) {
        addDescBtn(menu, new ItemStack(material), x, y, name, desc);
    }

    public void genDonateBlinsMenu(Player player,Runnable before) {
        ButtonMenu menu = new ButtonMenu(
                MainPlugin.me.resourcepack.hasResourcePack(player) ?
                        CustomTextures.me.getCustomMenu("donate_menu") :
                        "Меню " + LegacyColor.GRAY + "доната", 3, plugin);

        setDonateTabs("blin", menu, before);

//        c.gold + "Блины"
//        c.yellow + "Покупка шляп"
//        c.yellow + "Покупка скинов для капибары"
//        c.yellow + "Покупка авто-продажи для капибары"
//        c.yellow + "Покупка тем для капибары"

        addDescBtn(menu, Material.RED_STAINED_GLASS, "my_hat", 0, 1, // шляпа
            "Покупка шляп",
            "Все шляпы продаются за блины",
            "Выделись в хабе своей шикарной шляпой!");

        addDescBtn(menu, Material.RED_STAINED_GLASS, "cool_1", 1, 1, // скин капибары
            "Покупка скинов для капибары",
            "Все скины для капибары продаются за блины",
            "Наряди свою капибару уникальным скином!");

        addDescBtn(menu, "auto_sell", 2, 1, // авто продажа
            "Покупка авто-продажи для капибары",
            "Авто-продажа для капибары продается за блины",
            "Продавайте еду по стаку!");

        addDescBtn(menu, "capybara_theme", 3, 1, // карта
            "Покупка тем для капибары",
            "Все темы для капибары продаются за блины",
            "Поставь красивую тему для своего плота!");

        menu.add((p) -> {
            sendLink(p, "https://sloganmc.ru/donate?page=0");
            return true;
        }, CustomTextures.me.setCustomModel(new ItemStack(Material.LIGHT_GRAY_STAINED_GLASS_PANE),"air_item"),
        0, 2, 3, 1, LegacyColor.GREEN + "Купить донат");

        menu.add((p) -> {
            before.run();
            return true;
        }, CustomTextures.me.setCustomModel(new ItemStack(Material.RABBIT_FOOT), "close_tab"),
        8, 0, LegacyColor.RED + "Назад");

        menu.open(player, false);
    }

    public void genDonateSgMenu(Player player,Runnable before) {
        ButtonMenu menu = new ButtonMenu(
                MainPlugin.me.resourcepack.hasResourcePack(player) ?
                        CustomTextures.me.getCustomMenu("donate_menu") :
                        "Меню " + LegacyColor.GRAY + "доната", 3, plugin);

        setDonateTabs("sg", menu, before);

//        c.white + "Привилегия SG"
//        c.gray+"Перевод монет без комиссии"
//        c.gray+"Красивые партиклы под ногами"
//        c.gray+"Бесплатный запуск миниигр"
//        c.gray+"Проходки на все приватные миры"
//        c.gray+"Нереальный префикс в табе"

        addDescBtn(menu, Material.GOLD_BLOCK, "money_3", 0, 1, // мешок монет
                "Перевод монет без комиссии",
                "По умолчанию комиссия равна 10%",
                "Получатель получит всю отправленную сумму");

        addDescBtn(menu, Material.FIRE_CHARGE, "particles", 1, 1, // партиклы
                "Красивые партиклы под ногами",
                "Доступ к шикарным партиклам в хабе");

        addDescBtn(menu, "free", 2, 1, // фри
                "Бесплатный запуск миниигр",
                "Запускайте игры бесплатно!");

        addDescBtn(menu, "enter", 3, 1, // вход
                "Проходки на все приватные миры",
                "Доступ к Приватке, Випке и т.д.");

        addDescBtn(menu, "role_sg", 4, 1, // префикс
                "Нереальный префикс в табе",
                "Выглядит примерно так: "+ LegacyColor.WHITE +CustomTextures.me.getCustomChar("roles/sg")+ LegacyColor.GRAY +" TheMixRay");

        menu.add((p) -> {
            sendLink(p, "https://sloganmc.ru/donate?page=2");
            return true;
        }, CustomTextures.me.setCustomModel(new ItemStack(Material.LIGHT_GRAY_STAINED_GLASS_PANE),"air_item"),
        0, 2, 3, 1, LegacyColor.GREEN + "Купить донат");

        menu.add((p) -> {
                    before.run();
                    return true;
                }, CustomTextures.me.setCustomModel(new ItemStack(Material.RABBIT_FOOT), "close_tab"),
                8, 0, LegacyColor.RED + "Назад");

        menu.open(player, false);
    }

    public void genDonateSgplusMenu(Player player,Runnable before) {
        ButtonMenu menu = new ButtonMenu(
                MainPlugin.me.resourcepack.hasResourcePack(player) ?
                        CustomTextures.me.getCustomMenu("donate_menu") :
                        "Меню " + LegacyColor.GRAY + "доната", 3, plugin);

        setDonateTabs("sgplus", menu, before);

//        c.gold + "Привилегия SG+"
//        c.yellow + "Можно уведомлять @everyone в чате"
//        c.yellow + "Уважение"

        addDescBtn(menu, Material.GOLD_BLOCK, "money_3", 0, 1, // мешок монет
                "Перевод монет без комиссии",
                "По умолчанию комиссия равна 10%",
                "Получатель получит всю отправленную сумму");

        addDescBtn(menu, Material.FIRE_CHARGE, "particles", 1, 1, // партиклы
                "Красивые партиклы под ногами",
                "Доступ к шикарным партиклам в хабе");

        addDescBtn(menu, "free", 2, 1, // фри
                "Бесплатные возможности",
                "Запуск миниигр",
                "Создание и телепорт /place",
                "Пропуск уровней на паркуре",
                "Скины для капибары",
                "Темы для плотов в капибаре",
                "Все нереальные шапки в хабах");

        addDescBtn(menu, "enter", 3, 1, // вход
                "Проходки на все приватные миры",
                "Доступ к Приватке, Випке и т.д.");

        addDescBtn(menu, "role_sgplus", 4, 1, // префикс
                "Нереальный префикс в табе",
                "Выглядит примерно так: "+ LegacyColor.WHITE +CustomTextures.me.getCustomChar("roles/sgplus")+ LegacyColor.GRAY +" TheMixRay");

        addDescBtn(menu, "command", 5, 1, // /к
                "Дополнительные команды",
                "Команда /back - Получить координаты последней смерти",
                "Команда /color - Отправить цветное сообщение",
                "Команда /ёжик - Отправить цветное сообщение");

        addDescBtn(menu, "house", 6, 1, // дом
                "Бесконечность домов в выживании",
                "Создавайте сколько угодно домов");

        addDescBtn(menu, "notification", 7, 1, // @
                "Можно уведомлять @everyone в чате",
                "Все игроки на сервере увидят ваше сообщение",
                "Но не злоупотребляйте!");

        addDescBtn(menu, "respect_heart", 8, 1, // сердечко
                "Уважение",
                "Донаты продлевают жизнь серверу!");

        menu.add((p) -> {
            sendLink(p, "https://sloganmc.ru/donate?page=1");
            return true;
        }, CustomTextures.me.setCustomModel(new ItemStack(Material.LIGHT_GRAY_STAINED_GLASS_PANE),"air_item"),
        0, 2, 3, 1, LegacyColor.GREEN + "Купить донат");

        menu.add((p) -> {
                    before.run();
                    return true;
                }, CustomTextures.me.setCustomModel(new ItemStack(Material.RABBIT_FOOT), "close_tab"),
                8, 0, LegacyColor.RED + "Назад");

        menu.open(player, false);
    }

    public void genWithdrawMenu(Player player,Runnable before,int n,int i,int b) {
        ButtonMenu menu = new ButtonMenu("Меню "+ LegacyColor.GRAY +"снятия",3,plugin);

        ItemStack item;

        if (n == 0) {
            item = new ItemStack(Material.IRON_NUGGET,1);
            menu.add(new ButtonMenu.onClick() {
                public boolean run(Player p) {
                    return false;
                }
                public boolean run(Player p, ButtonMenu.button button, ClickType ct) {
                    if (ct.isLeftClick()) {
                        genWithdrawMenu(player, before, n + 1, i, b);
                    } else if (ct.isRightClick()) {
                        if (i - 1 >= 0) genWithdrawMenu(player, before, 8, i-1, b);
                        else genWithdrawMenu(player, before, 0, i, b);
                    }
                    return true;
                }
            },item,2,1, LegacyColor.GRAY +"Кусочек золота");
        }
        else {
            item = SomeUtil.enchantedItem(new ItemStack(Material.GOLD_NUGGET,n));
            menu.add(new ButtonMenu.onClick() {
                public boolean run(Player p) {
                    return false;
                }
                public boolean run(Player p, ButtonMenu.button button, ClickType ct) {
                    if (ct.isLeftClick()) {
                        if (n + 1 < 9) genWithdrawMenu(player, before, n + 1, i, b);
                        else genWithdrawMenu(player, before, 0, i + 1, b);
                    } else if (ct.isRightClick()) {
                        if (n - 1 >= 0) genWithdrawMenu(player, before, n - 1, i, b);
                        else if (i - 1 >= 0) genWithdrawMenu(player, before, 8, i-1, b);
                        else genWithdrawMenu(player, before, 0, i, b);
                    }
                    return true;
                }
            },item,2,1, LegacyColor.AQUA +"Кусочек золота");
        }

        if (i == 0) {
            item = new ItemStack(Material.IRON_INGOT,1);
            menu.add(new ButtonMenu.onClick() {
                public boolean run(Player p) {
                    return false;
                }
                public boolean run(Player p, ButtonMenu.button button, ClickType ct) {
                    if (ct.isLeftClick()) {
                        genWithdrawMenu(player, before, n, i + 1, b);
                    } else if (ct.isRightClick()) {
                        if (b - 1 >= 0) genWithdrawMenu(player, before, n, 8, b-1);
                        else genWithdrawMenu(player, before, n, 0, b);
                    }
                    return true;
                }
            },item,3,1, LegacyColor.GRAY +"Золотой слиток");
        }
        else {
            item = SomeUtil.enchantedItem(new ItemStack(Material.GOLD_INGOT,i));
            menu.add(new ButtonMenu.onClick() {
                public boolean run(Player p) {
                    return false;
                }
                public boolean run(Player p, ButtonMenu.button button, ClickType ct) {
                    if (ct.isLeftClick()) {
                        if (i + 1 < 9) genWithdrawMenu(player, before, n, i + 1, b);
                        else genWithdrawMenu(player, before, n, 0, b + 1);
                    } else if (ct.isRightClick()) {
                        if (i - 1 >= 0) genWithdrawMenu(player, before, n, i - 1, b);
                        else if (b - 1 >= 0) genWithdrawMenu(player, before, n, 8, b-1);
                        else genWithdrawMenu(player, before, n, 0, b);
                    }
                    return true;
                }
            },item,3,1, LegacyColor.AQUA +"Золотой слиток");
        }

        if (b == 0) {
            item = new ItemStack(Material.IRON_BLOCK,1);
            menu.add(new ButtonMenu.onClick() {
                public boolean run(Player p) {
                    return false;
                }
                public boolean run(Player p, ButtonMenu.button button, ClickType ct) {
                    if (ct.isLeftClick()) {
                        genWithdrawMenu(player, before, n, i, b + 1);
                    } else if (ct.isRightClick()) {
                        genWithdrawMenu(player, before, n, i, 0);
                    }
                    return true;
                }
            },item,4,1, LegacyColor.GRAY +"Золотой блок");
        } else {
            item = SomeUtil.enchantedItem(new ItemStack(Material.GOLD_BLOCK,b));
            menu.add(new ButtonMenu.onClick() {
                public boolean run(Player p) {
                    return false;
                }
                public boolean run(Player p, ButtonMenu.button button, ClickType ct) {
                    if (ct.isLeftClick()) {
                        if (b + 1 < 64) genWithdrawMenu(player, before, n, i, b + 1);
                    } else if (ct.isRightClick()) {
                        if (b - 1 >= 0) genWithdrawMenu(player, before, n, i, b - 1);
                        else genWithdrawMenu(player, before, n, i, 0);
                    }
                    return true;
                }
            },item,4,1, LegacyColor.AQUA +"Золотой блок");
        }

        menu.add((p)->{
            MainPlugin.me.money.withdraw.withdraw(p,n+(i*9)+(b*81));
            return true;
        }, CustomTextures.me.setCustomModel(new ItemStack(
        Material.LIME_DYE),"yes"),
        6,1, LegacyColor.GREEN +"Готово");

        menu.add((p)->{
            genDonateMenu(player,before);
            return true;
        }, CustomTextures.me.setCustomModel(new ItemStack(
        Material.RED_DYE),"no"),
        8,0, LegacyColor.RED +"Назад");

        menu.open(player);
    }
/*
    public void genSGplusMainMenu(Player player,Runnable before) {
        ButtonMenu menu = new ButtonMenu("Меню "+ c.gray+"SG+",3,plugin);

        menu.add((p) -> {
            genSGplusParticlesMainMenu(player,before);
            return true;
        },new ItemStack(Material.GOLD_NUGGET),3,1,
        c.gold+"Частицы");

        menu.add((p) -> {
            SpecMenus.hatsShopMenu(player);
            return true;
        },new ItemStack(Material.GOLDEN_HELMET),5,1,
        c.gold+"Шляпы");

        menu.add((p)->{
            genDonateMenu(player,before);
            return true;
        },SomeUtil.CustomTextures.me.setCustomModel(new ItemStack(
        Material.RED_DYE),"no"),
        8,0,c.red+"Назад");

        menu.open(player);
    }*/

    /*public void genSGplusHatsMainMenu(Player player,Runnable before) {
        ButtonMenu menu = new ButtonMenu("Меню "+ c.gray+"шапок",3,plugin);


        ItemStack i;

        i = new ItemStack(Material.BARRIER);
        if (MainPlugin.me.sgplus.getHat(player) == null) i = enchantedItem(i);
        menu.add((p) -> {
            MainPlugin.me.sgplus.setHat(p,null);
            genSGplusHatsMainMenu(p,before);
            return true;
        },i,1,1,c.red+"Без шапки");

        i = SomeUtil.set_cit(new ItemStack(Material.STONE_BUTTON),"new_year");
        if (MainPlugin.me.sgplus.getHat(player) != null &&
                MainPlugin.me.sgplus.getHat(player).equals("new_year")) i = enchantedItem(i);
        menu.add((p) -> {
            MainPlugin.me.sgplus.setHat(p,"new_year");
            genSGplusHatsMainMenu(p,before);
            return true;
        },i,2,1,c.white+"Новогодняя шляпа");

        i = SomeUtil.set_cit(new ItemStack(Material.STONE_BUTTON),"my_hat");
        if (MainPlugin.me.sgplus.getHat(player) != null &&
                MainPlugin.me.sgplus.getHat(player).equals("my_hat")) i = enchantedItem(i);
        menu.add((p) -> {
            MainPlugin.me.sgplus.setHat(p,"my_hat");
            genSGplusHatsMainMenu(p,before);
            return true;
        },i,3,1,c.dark_gray+"Высокая шляпа");

        i = SomeUtil.set_cit(new ItemStack(Material.STONE_BUTTON),"crown");
        if (MainPlugin.me.sgplus.getHat(player) != null &&
                MainPlugin.me.sgplus.getHat(player).equals("crown")) i = enchantedItem(i);
        menu.add((p) -> {
            MainPlugin.me.sgplus.setHat(p,"crown");
            genSGplusHatsMainMenu(p,before);
            return true;
        },i,4,1,c.yellow+"Корона");

        i = SomeUtil.set_cit(new ItemStack(Material.STONE_BUTTON),"siga");
        if (MainPlugin.me.sgplus.getHat(player) != null &&
                MainPlugin.me.sgplus.getHat(player).equals("siga")) i = enchantedItem(i);
        menu.add((p) -> {
            MainPlugin.me.sgplus.setHat(p,"siga");
            genSGplusHatsMainMenu(p,before);
            return true;
        },i,5,1,c.white+"Сигарета");

        i = SomeUtil.set_cit(new ItemStack(Material.STONE_BUTTON),"winterphones");
        if (MainPlugin.me.sgplus.getHat(player) != null &&
                MainPlugin.me.sgplus.getHat(player).equals("winterphones")) i = enchantedItem(i);
        menu.add((p) -> {
            MainPlugin.me.sgplus.setHat(p,"winterphones");
            genSGplusHatsMainMenu(p,before);
            return true;
        },i,6,1,c.aqua+"Зимние наушники");

        i = SomeUtil.set_cit(new ItemStack(Material.STONE_BUTTON),"bav");
        if (MainPlugin.me.sgplus.getHat(player) != null &&
                MainPlugin.me.sgplus.getHat(player).equals("bav")) i = enchantedItem(i);
        menu.add((p) -> {
            MainPlugin.me.sgplus.setHat(p,"bav");
            genSGplusHatsMainMenu(p,before);
            return true;
        },i,7,1,c.gold+"Усы бава");


        menu.add((p) -> {
            genSGplusMainMenu(player,before);
            return true;
        },new ItemStack(Material.BARRIER),8,0,
        c.red+"Назад");

        menu.open(player);
    }*/

    public void genDefaultHubMainMenu(Player player) {
        ButtonMenu menu = new ButtonMenu("Меню "+ LegacyColor.GRAY +"подхаба",3,plugin);

        menu.add((p) -> {
                    MainPlugin.me.worlds.teleport(p,"hub");
                    return true;
                },new ItemStack(Material.NETHER_STAR),4,1,
                LegacyColor.YELLOW +"Хаб", LegacyColor.GOLD +"Телепортироваться в хаб");

        menu.open(player);
    }

    public void genDuelsHubMainMenu(Player player) {
        ButtonMenu menu = new ButtonMenu("Меню "+ LegacyColor.GRAY +"подхаба",3,plugin);

        menu.add((p)->{
            MainPlugin.me.duels.genDuelsCreateMainMenu(player);
            return true;
        },new ItemStack(Material.EMERALD),1,1, LegacyColor.GREEN +"Создать", LegacyColor.DARK_GREEN +"Начать дуэль с китом");

        menu.add((p)->{
            MainPlugin.me.duels.genDuelsQueueMainMenu(player);
            return true;
        },new ItemStack(Material.COMPASS),2,1, LegacyColor.WHITE +"Очередь", LegacyColor.GRAY +"Зайти в дуэль с кем-то");

        menu.add((p) -> {
            MainPlugin.me.worlds.teleport(p,"hub");
            return true;
        },new ItemStack(Material.NETHER_STAR),4,1,
        LegacyColor.YELLOW +"Хаб", LegacyColor.GOLD +"Телепортироваться в хаб");

        menu.add((p)->{
            MainPlugin.me.duels.genDuelsCallMainMenu(player);
            return true;
        },new ItemStack(Material.ENDER_PEARL),6,1, LegacyColor.AQUA +"Вызвать на дуэль", LegacyColor.BLUE +"Отправить запрос на дуэль с игроком из хаба");

        menu.open(player);
    }

    public void genTNTRunHubMainMenu(Player player) {
        ButtonMenu menu = new ButtonMenu("Меню "+ LegacyColor.GRAY +"подхаба",3,plugin);

        menu.add((p)->{
            MainPlugin.me.tntrun.join(p,15,30);
            return true;
        },new ItemStack(Material.RED_CONCRETE_POWDER),2,1, LegacyColor.RED +"Большой");

        menu.add((p)->{
            MainPlugin.me.tntrun.join(p,5,15);
            return true;
        },new ItemStack(Material.YELLOW_CONCRETE_POWDER),3,1, LegacyColor.GOLD +"Средний");

        menu.add((p)->{
            MainPlugin.me.tntrun.join(p,3,5);
            return true;
        },new ItemStack(Material.GREEN_CONCRETE_POWDER),4,1, LegacyColor.GREEN +"Маленький");

        menu.add((p) -> {
            MainPlugin.me.worlds.teleport(p,"hub");
            return true;
        },new ItemStack(Material.NETHER_STAR),6,1,
        LegacyColor.YELLOW +"Хаб", LegacyColor.GOLD +"Телепортироваться в хаб");

        menu.open(player);
    }

    public void genHideNSeekHubMainMenu(Player player) {
        ButtonMenu menu = new ButtonMenu("Меню "+ LegacyColor.GRAY +"подхаба",3,plugin);

        menu.add((p)->{
            MainPlugin.me.hidenseek.joinPlayer(p);
            return true;
        },new ItemStack(Material.PUFFERFISH_BUCKET),2,1, LegacyColor.WHITE +"Играть");

        menu.add((p) -> {
                    MainPlugin.me.worlds.teleport(p,"hub");
                    return true;
                },new ItemStack(Material.NETHER_STAR),4,1,
                LegacyColor.YELLOW +"Хаб", LegacyColor.GOLD +"Телепортироваться в хаб");

        menu.open(player);
    }

    public void genBedwarsHubMainMenu(Player player) {
        ButtonMenu menu = new ButtonMenu("Меню "+ LegacyColor.GRAY +"подхаба",3,plugin);

        menu.add((p) -> {
            MainPlugin.me.worlds.teleport(p,"hub");
            return true;
        },new ItemStack(Material.NETHER_STAR),4,1,
        LegacyColor.YELLOW +"Хаб", LegacyColor.GOLD +"Телепортироваться в хаб");

        menu.add((p)->{
            Minigames.joinMinigame("bedwars", player);
            return true;
        },new ItemStack(Material.RED_BED),2,1, LegacyColor.RED +"Играть");

        menu.open(player);
    }

    public void genColorbattleHubMainMenu(Player player) {
        ButtonMenu menu = new ButtonMenu("Меню "+ LegacyColor.GRAY +"подхаба",3,plugin);

        menu.add((p) -> {
            MainPlugin.me.worlds.teleport(p,"hub");
            return true;
        },new ItemStack(Material.NETHER_STAR),4,1,
        LegacyColor.YELLOW +"Хаб", LegacyColor.GOLD +"Телепортироваться в хаб");

        menu.add((p)->{
            MainPlugin.me.colorbattle.joinPlayer(p);
            return true;
        },new ItemStack(Material.ORANGE_DYE),2,1, LegacyColor.GOLD +"Играть");

        menu.open(player);
    }

    public void genSkywarsHubMainMenu(Player player) {
        ButtonMenu menu = new ButtonMenu("Меню "+ LegacyColor.GRAY +"подхаба",3,plugin);

        menu.add((p) -> {
            MainPlugin.me.worlds.teleport(p,"hub");
            return true;
        },new ItemStack(Material.NETHER_STAR),4,1,
        LegacyColor.YELLOW +"Хаб", LegacyColor.GOLD +"Телепортироваться в хаб");

        menu.add((p)->{
            MainPlugin.me.skywars.joinPlayer(p);
            return true;
        },new ItemStack(Material.IRON_SWORD),2,1, LegacyColor.WHITE +"Играть");

        menu.open(player);
    }

    public void genRandomrushHubMainMenu(Player player) {
        ButtonMenu menu = new ButtonMenu("Меню "+ LegacyColor.GRAY +"подхаба",3,plugin);

        menu.add((p) -> {
                    MainPlugin.me.worlds.teleport(p,"hub");
                    return true;
                },new ItemStack(Material.NETHER_STAR),4,1,
                LegacyColor.YELLOW +"Хаб", LegacyColor.GOLD +"Телепортироваться в хаб");

        menu.add((p)->{
            MainPlugin.me.randomrush.joinPlayer(p);
            return true;
        },new ItemStack(Material.BRICKS),2,1, LegacyColor.WHITE +"Играть");

        menu.open(player);
    }

    public void genSurvivalMainMenu(Player player) {
        ButtonMenu menu = new ButtonMenu("Меню "+ LegacyColor.GRAY +"выживания",3,plugin);

        menu.add((p) -> {
            p.chat("/rtp");
            return true;
        },new ItemStack(Material.ENDER_PEARL),
        1,1, LegacyColor.BLUE +"Рандомное место",
        LegacyColor.DARK_BLUE +"Телепортироваться на рандомные координаты");

        menu.add((p) -> {
            genDonateMenu(p,()->{genSurvivalMainMenu(p);});
            return true;
        },enchantedItem(new ItemStack(Material.GOLD_BLOCK)),2,1,
        LegacyColor.YELLOW +"Экономика и донат", LegacyColor.GOLD +"Монеты, блины и привилегии");

        menu.add((p) -> {
            p.chat("/place");
            return true;
        },enchantedItem(new ItemStack(Material.EMERALD)),6,1,
        LegacyColor.GREEN +"Места", LegacyColor.DARK_GREEN +"Получить все места",
                    LegacyColor.DARK_GREEN +"Места - это почти тоже самое",
                    LegacyColor.DARK_GREEN +"что и варпы, но лучше");

        menu.add((p) -> {
            p.chat("/spawn");
            return true;
        },enchantedItem(new ItemStack(Material.DIAMOND)),7,1,
        LegacyColor.AQUA +"Спавн", LegacyColor.BLUE +"Телепортироваться на спавн");

        menu.add((p) -> {
            MainPlugin.me.worlds.teleport(p,"hub");
            return true;
        },new ItemStack(Material.NETHER_STAR),4,1,
        LegacyColor.YELLOW +"Хаб", LegacyColor.GOLD +"Телепортироваться в хаб");
        menu.open(player);
    }

//    public void genDuelsMainMenu(Player player) {
//        ButtonMenu menu = new ButtonMenu("Меню "+ c.gray+"дуэли",3,plugin);
//
//        menu.add((p) -> {
//            DuelsProcess pin = MainPlugin.me.duels.getProcess(p);
//            if (pin.getFinished()||!pin.getStarted()) { pin.quit(p,true); } else { send_error(p,"нет"); }
//            return true;
//        },new ItemStack(Material.NETHER_STAR),4,1,
//        c.yellow+"Хаб", c.gold+"Телепортироваться в хаб");
//
//        menu.open(player);
//    }

//    public void genBedwarsMainMenu(Player player) {
//        ButtonMenu menu = new ButtonMenu("Меню "+ c.gray+"бедварса",3,plugin);
//
//        menu.add((p) -> {
//                    BedwarsProcess pin = MainPlugin.me.bedwars.getProcessIn(p);
//                    if (pin.finished||!pin.started) {
//                        pin.quit(p,true);
//                    } else {
//                        send_error(p,"нет");
//                    }
//                    return true;
//                },new ItemStack(Material.NETHER_STAR),4,1,
//                c.yellow+"Хаб", c.gold+"Телепортироваться в хаб");
//
//        if (player.hasPermission("mainplugin.start_minigame") || MainPlugin.me.money.getBalance(player.getName()).count >= 5) {
//            menu.add((p) -> {
//                BedwarsProcess pin = MainPlugin.me.bedwars.getProcessIn(p);
//                if (!pin.started && p.hasPermission("mainplugin.start_minigame")) {
//                    pin.start();
//                } else if (!pin.started && MainPlugin.me.money.getBalance(player.getName()).count >= 5
//                        && pin.wait_time != -1) {
//                    MainPlugin.me.money.getBalance(player.getName()).minus(5);
//                    pin.start();
//                }
//                return true;
//            }, new ItemStack(Material.DIAMOND), 1, 1, c.aqua + "Запустить игру"+ c.gray+" - "+ c.gold+c.bold+"5"+money(player));
//        }
//
//        menu.add((p)->{MainPlugin.me.bedwars.genKitsMenu(p);return true;},
//                new ItemStack(Material.GOLDEN_APPLE),7,1,c.gold+"Киты");
//
//        menu.open(player);
//    }

//    public void genHideNSeekMainMenu(Player player) {
//        ButtonMenu menu = new ButtonMenu("Меню "+ c.gray+"пряток",3,plugin);
//
//        menu.add((p) -> {
//            HidenseekProcess pin = MainPlugin.me.hidenseek.getProcessIn(p);
//            if (pin.finished||!pin.started) {
//                pin.quit(p,true);
//            } else {
//                send_error(p,"нет");
//            }
//            return true;
//        },new ItemStack(Material.NETHER_STAR),4,1,
//        c.yellow+"Хаб", c.gold+"Телепортироваться в хаб");
//
//        if (player.hasPermission("mainplugin.start_minigame") || MainPlugin.me.money.getBalance(player.getName()).count >= 5) {
//            menu.add((p) -> {
//                HidenseekProcess pin = MainPlugin.me.hidenseek.getProcessIn(p);
//                if (!pin.started && p.hasPermission("mainplugin.start_minigame")) {
//                    pin.start();
//                } else if (!pin.started && MainPlugin.me.money.getBalance(player.getName()).count >= 5
//                        && pin.getPlayersNonLeft().size() >= 2) {
//                    MainPlugin.me.money.getBalance(player.getName()).minus(5);
//                    pin.start();
//                }
//                return true;
//            }, new ItemStack(Material.DIAMOND), 1, 1, c.aqua + "Запустить игру"+ c.gray+" - "+ c.gold+c.bold+"5"+money(player));
//        }
//
//        menu.open(player);
//    }

//    public void genColorbattleMainMenu(Player player) {
//        ButtonMenu menu = new ButtonMenu("Меню "+ c.gray+"колорбаттла",3,plugin);
//
//        menu.add((p) -> {
//                    ColorbattleProcess pin = MainPlugin.me.colorbattle.getProcessIn(p);
//                    if (pin.finished||!pin.started) {
//                        pin.quit(p,true);
//                    } else {
//                        send_error(p,"нет");
//                    }
//                    return true;
//                },new ItemStack(Material.NETHER_STAR),4,1,
//                c.yellow+"Хаб", c.gold+"Телепортироваться в хаб");
//
//        if (player.hasPermission("mainplugin.start_minigame") || MainPlugin.me.money.getBalance(player.getName()).count >= 5) {
//            menu.add((p) -> {
//                ColorbattleProcess pin = MainPlugin.me.colorbattle.getProcessIn(p);
//                if (!pin.started && p.hasPermission("mainplugin.start_minigame")) {
//                    pin.start();
//                } else if (!pin.started && MainPlugin.me.money.getBalance(player.getName()).count >= 5
//                        && pin.getPlayersNonLeft().size() >= 2) {
//                    MainPlugin.me.money.getBalance(player.getName()).minus(5);
//                    pin.start();
//                }
//                return true;
//            }, new ItemStack(Material.DIAMOND), 1, 1, c.aqua + "Запустить игру"+ c.gray+" - "+ c.gold+c.bold+"5"+money(player));
//        }
//
//        menu.open(player);
//    }

//    public void genSkywarsMainMenu(Player player) {
//        ButtonMenu menu = new ButtonMenu("Меню "+ c.gray+"скайварса",3,plugin);
//
//        menu.add((p) -> {
//            SkywarsProcess pin = MainPlugin.me.skywars.getProcessIn(p);
//            if (pin.isFinished()||!pin.isStarted()) {
//                pin.quit(p,true);
//            } else {
//                send_error(p,"нет");
//            }
//            return true;
//        },new ItemStack(Material.NETHER_STAR),4,1,
//        c.yellow+"Хаб", c.gold+"Телепортироваться в хаб");
//
//        if (player.hasPermission("mainplugin.start_minigame") || MainPlugin.me.money.getBalance(player.getName()).count >= 5) {
//            menu.add((p) -> {
//                SkywarsProcess pin = MainPlugin.me.skywars.getProcessIn(p);
//                if (!pin.started && p.hasPermission("mainplugin.start_minigame")) {
//                    pin.start();
//                } else if (!pin.started && MainPlugin.me.money.getBalance(player.getName()).count >= 5
//                        && pin.getPlayersNonLeft().size() >= 2) {
//                    MainPlugin.me.money.getBalance(player.getName()).minus(5);
//                    pin.start();
//                }
//                return true;
//            }, new ItemStack(Material.DIAMOND), 1, 1, c.aqua + "Запустить игру"+ c.gray+" - "+ c.gold+c.bold+"5"+money(player));
//        }
//
//        menu.add((p)->{MainPlugin.me.skywars.genKitsMenu(p);return true;},
//                new ItemStack(Material.GOLDEN_APPLE),7,1,c.gold+"Киты");
//
//        menu.open(player);
//    }

//    public void genTNTRunMainMenu(Player player) {
//        ButtonMenu menu = new ButtonMenu("Меню "+ c.gray+"тнтрана",3,plugin);
//
//        menu.add((p) -> {
//                    TntrunProcess pin = MainPlugin.me.tntrun.getProcess(p);
//                    if (pin.getFinished()||!pin.getStarted()) {
//                        pin.leave(p);
//                    } else {
//                        send_error(p,"нет");
//                    }
//                    return true;
//                },new ItemStack(Material.NETHER_STAR),4,1,
//                c.yellow+"Хаб", c.gold+"Телепортироваться в хаб");
//
//        if (player.hasPermission("mainplugin.start_minigame") || MainPlugin.me.money.getBalance(player.getName()).count >= 5) {
//            menu.add((p) -> {
//                TntrunProcess pin = MainPlugin.me.tntrun.getProcess(p);
//                if (!pin.started && p.hasPermission("mainplugin.start_minigame")) {
//                    pin.start();
//                } else if (!pin.started && MainPlugin.me.money.getBalance(player.getName()).count >= 5
//                        && pin.getPlayersNonLeft().size() >= 2) {
//                    MainPlugin.me.money.getBalance(player.getName()).minus(5);
//                    pin.start();
//                }
//                return true;
//            }, new ItemStack(Material.DIAMOND), 1, 1, c.aqua + "Запустить игру"+ c.gray+" - "+ c.gold+c.bold+"5"+money(player));
//        }
//
//        /*menu.add((p)->{p.sendMessage(color.red+"Скоро будет!");return true;},
//                new ItemStack(Material.PAPER),7,1,color.red+"Скоро будет!");*/
//
//        menu.open(player);
//    }

    public void genVipMainMenu(Player player) {
        ButtonMenu menu = new ButtonMenu("Меню "+ LegacyColor.GRAY +"доп-выживания",3,plugin);

        menu.add((p) -> {
            MainPlugin.me.worlds.teleport(p, "hub");
            return true;
            },new ItemStack(Material.NETHER_STAR),3,1,
        LegacyColor.YELLOW +"Хаб", LegacyColor.GOLD +"Телепортироваться в хаб");

        menu.add((p) -> {
            genDonateMenu(p,()->{genVipMainMenu(p);});
            return true;
        },enchantedItem(new ItemStack(Material.GOLD_BLOCK)),5,1,
        LegacyColor.YELLOW +"Экономика и донат", LegacyColor.GOLD +"Монеты, блины и привилегии");

        menu.open(player);
    }

    public void setSettingsTabs(String tab, Player player, ButtonMenu menu, Runnable before) {
        menu.add((p) -> {
            genChatSettingsMainMenu(player, before);
            return true;
        }, CustomTextures.me.getCustomIcon((tab.equals("message") ? "selected_" : "") + "message_tab"),
        0, 0,
        LegacyColor.WHITE + "Сообщения в чатах",
        LegacyColor.GRAY + "Настройка системных сообщений");

        menu.add((p) -> {
            genTimeMainMenu(player, before);
            return true;
        }, CustomTextures.me.getCustomIcon((tab.equals("clock") ? "selected_" : "") + "clock_tab"),
        1, 0,
        LegacyColor.YELLOW + "Время в хабах",
        LegacyColor.GOLD + "Настройка времени в хабах");

        menu.add((p) -> {
            genInterfaceSettingsMainMenu(player, before);
            return true;
        }, CustomTextures.me.getCustomIcon((tab.equals("monitor") ? "selected_" : "") + "monitor_tab"),
        2, 0,
        LegacyColor.GREEN + "Скрытие интерфейса",
        LegacyColor.DARK_GREEN + "Настройка показа скорборда и меню");

        if (player.hasPermission("mainplugin.hub_particles")) {
            menu.add((p) -> {
                genSGplusParticlesMainMenu(p, before);
                return true;
            }, CustomTextures.me.getCustomIcon((tab.equals("particles") ? "selected_" : "") + "particles_tab"),
            3, 0,
            LegacyColor.YELLOW + "Партиклы",
            LegacyColor.GOLD + "Нереальные партиклы в хабах");
        } else {
            menu.add((p) -> {
                p.sendActionBar(Component.text(LegacyColor.WHITE + "Партиклы доступны для привилегий " + LegacyColor.GRAY + LegacyColor.BOLD + "[SG]" + LegacyColor.RESET + LegacyColor.WHITE + " и " + LegacyColor.GOLD + LegacyColor.BOLD + "[SG+]"));
                MainPlugin.sendSgAD(p, "Партиклы доступны для ");
                return true;
            }, CustomTextures.me.getCustomIcon((tab.equals("particles") ? "selected_" : "") + "particles_tab"),
            3, 0,
            LegacyColor.YELLOW + "Партиклы",
            LegacyColor.GOLD + "Нереальные партиклы в хабах",
            LegacyColor.GOLD + "Доступно для привилегий " + LegacyColor.GRAY + LegacyColor.BOLD + "[SG]" + LegacyColor.RESET + LegacyColor.GOLD + " и " + LegacyColor.GOLD + LegacyColor.BOLD + "[SG+]");
        }
    }

    public void genInterfaceSettingsMainMenu(Player player, Runnable before) {
        ButtonMenu menu = new ButtonMenu(CustomTextures.me.getCustomMenu("settings_menu"), 2, plugin);

        setSettingsTabs("monitor", player, menu, before);

        PlayerManager.PlayerField field = MainPlugin.me.player.getPlayer(player);

        if (field.getScoreboardView()) {
            menu.add((p) -> {
                field.setScoreboardView(false);
                MainPlugin.me.scoreboard.update(player);
                genInterfaceSettingsMainMenu(player, before);
                return true;
            }, CustomTextures.me.setCustomModel(new ItemStack(Material.LIME_DYE), "enable"),
            3, 1, LegacyColor.GREEN + "Скорборд включен",
            LegacyColor.DARK_GREEN + "Панель справа видна везде кроме выживания");
        } else {
            menu.add((p) -> {
                field.setScoreboardView(true);
                MainPlugin.me.scoreboard.update(player);
                genInterfaceSettingsMainMenu(player, before);
                return true;
            }, CustomTextures.me.setCustomModel(new ItemStack(Material.RED_DYE), "disable"),
            3, 1, LegacyColor.RED + "Скорборд выключен",
            LegacyColor.DARK_RED + "Панель справа выключена");
        }

        if (field.getMenuView()) {
            menu.add((p) -> {
                field.setMenuView(false);
                MainPlugin.me.menu.setMenu(player);
                genInterfaceSettingsMainMenu(player, before);
                return true;
            }, CustomTextures.me.setCustomModel(new ItemStack(Material.LIME_DYE), "enable"),
            5, 1, LegacyColor.GREEN + "Меню включено",
            LegacyColor.DARK_GREEN + "Меню показано везде");
        } else {
            menu.add((p) -> {
                field.setMenuView(true);
                MainPlugin.me.menu.setMenu(player);
                genInterfaceSettingsMainMenu(player, before);
                return true;
            }, CustomTextures.me.setCustomModel(new ItemStack(Material.RED_DYE), "disable"),
            5, 1, LegacyColor.RED + "Меню выключено",
            LegacyColor.DARK_RED + "Меню скрыто везде ",
            LegacyColor.DARK_RED + "Команда для открытия меню: " + LegacyColor.UNDERLINE + "/меню");
        }

        menu.add((p) -> {
            before.run();
            return true;
        }, CustomTextures.me.setCustomModel(new ItemStack(Material.RABBIT_FOOT), "close_tab"),
        8, 0, LegacyColor.RED + "Назад");

        menu.open(player, false);
    }

    public void genSGplusParticlesMainMenu(Player player, Runnable before) {
        if (MainPlugin.me.resourcepack.hasResourcePack(player)) {
            ButtonMenu menu = new ButtonMenu(CustomTextures.me.getCustomMenu("settings_menu"), 2, plugin);

            SGplusListener.element el = MainPlugin.me.sgplus.getElement(player.getName());
            String part = el.getParticle();

            setSettingsTabs("particles", player, menu, before);

            menu.add((p) -> {
                el.setParticle("");
                genSGplusParticlesMainMenu(p, before);
                return true;
            }, SomeUtil.enchantIf(new ItemStack(Material.BARRIER), () -> part == null),
            0, 1, LegacyColor.RED + "Без партиклов");

            menu.add((p) -> {
                el.setParticle("rainbow");
                genSGplusParticlesMainMenu(p, before);
                return true;
            }, SomeUtil.enchantIf(new ItemStack(Material.MUSIC_DISC_CAT), () -> part != null && part.equals("rainbow")),
            1, 1, LegacyColor.RED + "Радуга");

            menu.add((p) -> {
                el.setParticle("heart");
                genSGplusParticlesMainMenu(p, before);
                return true;
            }, SomeUtil.enchantIf(new ItemStack(Material.RED_DYE), () -> part != null && part.equals("heart")),
            2, 1, LegacyColor.RED + "Сердечки");

            menu.add((p) -> {
                el.setParticle("cloud");
                genSGplusParticlesMainMenu(p, before);
                return true;
            }, SomeUtil.enchantIf(new ItemStack(Material.WHITE_DYE), () -> part != null && part.equals("cloud")),
            3, 1, LegacyColor.WHITE + "Облака");

            menu.add((p) -> {
                el.setParticle("fire");
                genSGplusParticlesMainMenu(p, before);
                return true;
            }, SomeUtil.enchantIf(new ItemStack(Material.FLINT_AND_STEEL), () -> part != null && part.equals("fire")),
            4, 1, LegacyColor.GOLD + "Огонь");

            menu.add((p) -> {
                el.setParticle("portal");
                genSGplusParticlesMainMenu(p, before);
                return true;
            }, SomeUtil.enchantIf(new ItemStack(Material.ENDER_PEARL), () -> part != null && part.equals("portal")),
            5, 1, LegacyColor.DARK_AQUA + "Портал");

            menu.add((p) -> {
                el.setParticle("emerald");
                genSGplusParticlesMainMenu(p, before);
                return true;
            }, SomeUtil.enchantIf(new ItemStack(Material.EMERALD), () -> part != null && part.equals("emerald")),
            6, 1, LegacyColor.GREEN + "Изумрудные");

            menu.add((p) -> {
                el.setParticle("pink");
                genSGplusParticlesMainMenu(p, before);
                return true;
            }, SomeUtil.enchantIf(new ItemStack(Material.CHERRY_SAPLING), () -> part != null && part.equals("pink")),
            7, 1, LegacyColor.LIGHT_PURPLE + "Вишня");

            menu.add((p) -> {
                el.setParticle("rain");
                genSGplusParticlesMainMenu(p, before);
                return true;
            }, SomeUtil.enchantIf(new ItemStack(Material.WATER_BUCKET), () -> part != null && part.equals("rain")),
            8, 1, LegacyColor.AQUA + "Дождь");

            menu.add((p) -> {
                before.run();
                return true;
            }, CustomTextures.me.setCustomModel(new ItemStack(Material.RABBIT_FOOT), "close_tab"),
            8, 0, LegacyColor.RED + "Назад");

            menu.open(player, false);
        } else {
            ButtonMenu menu = new ButtonMenu("Меню " + LegacyColor.GRAY + "партиклов", 4, plugin);

            ItemStack i;
            SGplusListener.element el = MainPlugin.me.sgplus.getElement(player.getName());
            String part = el.getParticle();

            i = new ItemStack(Material.BARRIER);
            if (part == null) i = enchantedItem(i);
            menu.add((p) -> {
                el.setParticle("");
                genSGplusParticlesMainMenu(p, before);
                return true;
            }, i, 2, 1, LegacyColor.RED + "Без партиклов");

            i = SomeUtil.hideFlags(new ItemStack(Material.MUSIC_DISC_CAT));
            if (part != null && part.equals("rainbow")) i = enchantedItem(i);
            menu.add((p) -> {
                el.setParticle("rainbow");
                genSGplusParticlesMainMenu(p, before);
                return true;
            }, i, 3, 1, LegacyColor.RED + "Радуга");

            i = new ItemStack(Material.RED_DYE);
            if (part != null && part.equals("heart")) i = enchantedItem(i);
            menu.add((p) -> {
                el.setParticle("heart");
                genSGplusParticlesMainMenu(p, before);
                return true;
            }, i, 4, 1, LegacyColor.RED + "Сердечки");

            i = new ItemStack(Material.WHITE_DYE);
            if (part != null && part.equals("cloud")) i = enchantedItem(i);
            menu.add((p) -> {
                el.setParticle("cloud");
                genSGplusParticlesMainMenu(p, before);
                return true;
            }, i, 5, 1, LegacyColor.WHITE + "Облака");

            i = new ItemStack(Material.FLINT_AND_STEEL);
            if (part != null && part.equals("fire")) i = enchantedItem(i);
            menu.add((p) -> {
                el.setParticle("fire");
                genSGplusParticlesMainMenu(p, before);
                return true;
            }, i, 6, 1, LegacyColor.GOLD + "Огонь");

            i = new ItemStack(Material.ENDER_PEARL);
            if (part != null && part.equals("portal")) i = enchantedItem(i);
            menu.add((p) -> {
                el.setParticle("portal");
                genSGplusParticlesMainMenu(p, before);
                return true;
            }, i, 3, 2, LegacyColor.DARK_AQUA + "Портал");

            i = new ItemStack(Material.EMERALD);
            if (part != null && part.equals("emerald")) i = enchantedItem(i);
            menu.add((p) -> {
                el.setParticle("emerald");
                genSGplusParticlesMainMenu(p, before);
                return true;
            }, i, 4, 2, LegacyColor.GREEN + "Изумрудные");

            i = new ItemStack(Material.CHERRY_SAPLING);
            if (part != null && part.equals("pink")) i = enchantedItem(i);
            menu.add((p) -> {
                el.setParticle("pink");
                genSGplusParticlesMainMenu(p, before);
                return true;
            }, i, 5, 2, LegacyColor.LIGHT_PURPLE + "Вишня");

            i = new ItemStack(Material.WATER_BUCKET);
            if (part != null && part.equals("rain")) i = enchantedItem(i);
            menu.add((p) -> {
                el.setParticle("rain");
                genSGplusParticlesMainMenu(p, before);
                return true;
            }, i, 6, 2, LegacyColor.AQUA + "Дождь");

            menu.add((p) -> {
                        before.run();
                        return true;
                    }, CustomTextures.me.setCustomModel(new ItemStack(
                            Material.RED_DYE), "no"),
                    8, 0, LegacyColor.RED + "Назад");

            menu.open(player);
        }
    }

    public boolean checkTime(Player player, String time) {
        return MainPlugin.me.time.times.containsKey(player.getName()) &&
                MainPlugin.me.time.times.get(player.getName()).equals(time);
    }

    public void genTimeMainMenu(Player player, Runnable before) {
        if (MainPlugin.me.resourcepack.hasResourcePack(player)) {
            ButtonMenu menu = new ButtonMenu(CustomTextures.me.getCustomMenu("settings_menu"), 2, plugin);

            setSettingsTabs("clock", player, menu, before);

            menu.add((p) -> {
                MainPlugin.me.time.times.put(p.getName(), "night");
                genTimeMainMenu(p, before);
                return true;
            }, SomeUtil.enchantIf(
                CustomTextures.me.setCustomModel(
                    new ItemStack(Material.RABBIT_FOOT),
                    "moon"),
                () -> checkTime(player, "night")),
            3, 1, LegacyColor.DARK_GRAY + "Ночь");

            menu.add((p) -> {
                MainPlugin.me.time.times.put(p.getName(), "day");
                genTimeMainMenu(p, before);
                return true;
            }, SomeUtil.enchantIf(
                CustomTextures.me.setCustomModel(
                    new ItemStack(Material.RABBIT_FOOT),
                    "sun"),
                () -> checkTime(player, "day")),
            2, 1, LegacyColor.GOLD + "День");

            menu.add((p) -> {
                MainPlugin.me.time.times.put(p.getName(), "auto");
                genTimeMainMenu(p, before);
                return true;
            }, SomeUtil.enchantIf(
                CustomTextures.me.setCustomModel(
                    new ItemStack(Material.RABBIT_FOOT),
                    "auto_time"),
                () -> checkTime(player, "auto")),
            5, 1, LegacyColor.GRAY + "Авто",
            LegacyColor.DARK_GRAY + "Реальное время = время в хабах");

            menu.add((p) -> {
                before.run();
                return true;
            }, CustomTextures.me.setCustomModel(
                new ItemStack(Material.RABBIT_FOOT),
                "close_tab"),
            8, 0, LegacyColor.RED + "Назад");

            menu.open(player, false);
        } else {
            ButtonMenu menu = new ButtonMenu("Меню " + LegacyColor.GRAY + "времени", 3, plugin);

            menu.add((p) -> {
                MainPlugin.me.time.times.put(p.getName(), "night");
                genTimeMainMenu(p, before);
                return true;
            }, SomeUtil.enchantIf(
                new ItemStack(Material.COAL_BLOCK),
                () -> checkTime(player, "night")),
            2, 1, LegacyColor.DARK_GRAY + "Ночь");

            menu.add((p) -> {
                MainPlugin.me.time.times.put(p.getName(), "day");
                genTimeMainMenu(p, before);
                return true;
            }, SomeUtil.enchantIf(
                new ItemStack(Material.GLOWSTONE),
                () -> checkTime(player, "day")),
            3, 1, LegacyColor.GOLD + "День");

            menu.add((p) -> {
                MainPlugin.me.time.times.put(p.getName(), "auto");
                genTimeMainMenu(p, before);
                return true;
            }, SomeUtil.enchantIf(
                new ItemStack(Material.COAL_BLOCK),
                () -> checkTime(player, "auto")),
            5, 1, LegacyColor.GRAY + "Авто",
            LegacyColor.DARK_GRAY + "Реальное время = время в хабах");

            menu.add((p) -> {
                before.run();
                return true;
            }, CustomTextures.me.setCustomModel(new ItemStack(
                    Material.RED_DYE), "no"),
            8, 0, LegacyColor.RED + "Выйти из меню");


            menu.open(player);
        }
    }

    public void genChatSettingsMainMenu(Player player, Runnable before) {
        if (MainPlugin.me.resourcepack.hasResourcePack(player)) {
            ButtonMenu menu = new ButtonMenu(CustomTextures.me.getCustomMenu("settings_menu"), 2, plugin);

            PlayerManager.PlayerField f = MainPlugin.me.player.getPlayer(player);

            setSettingsTabs("message", player, menu, before);

            if (!f.getMatsView()) {
                menu.add((p) -> {
                            f.setMatsView(true);
                            genChatSettingsMainMenu(player, before);
                            return true;
                        }, CustomTextures.me.setCustomModel(new ItemStack(Material.LIME_DYE), "enable"),
                        2, 1, LegacyColor.GREEN + "Фильтр мата включен",
                        LegacyColor.DARK_GREEN + "Сообщения с матом будут запикиваться");
            } else {
                menu.add((p) -> {
                            f.setMatsView(false);
                            genChatSettingsMainMenu(player, before);
                            return true;
                        }, CustomTextures.me.setCustomModel(new ItemStack(Material.RED_DYE), "disable"),
                        2, 1, LegacyColor.RED + "Фильтр мата выключен",
                        LegacyColor.DARK_RED + "Сообщения с матом не будут запикиваться");
            }

            if (f.getGlobalChat()) {
                menu.add((p) -> {
                            f.setGlobalChat(false);
                            genChatSettingsMainMenu(player, before);
                            return true;
                        }, CustomTextures.me.setCustomModel(new ItemStack(Material.LIME_DYE), "enable"),
                        4, 1, LegacyColor.GREEN + "Глобал чат включен",
                        LegacyColor.DARK_GREEN + "Сообщения с ! в начале видны");
            } else {
                menu.add((p) -> {
                            f.setGlobalChat(true);
                            genChatSettingsMainMenu(player, before);
                            return true;
                        }, CustomTextures.me.setCustomModel(new ItemStack(Material.RED_DYE), "disable"),
                        4, 1, LegacyColor.RED + "Глобал чат выключен",
                        LegacyColor.DARK_RED + "Сообщения с ! в начале не видны");
            }

            if (f.getDeathView()) {
                menu.add((p) -> {
                            f.setDeathView(false);
                            genChatSettingsMainMenu(player, before);
                            return true;
                        }, CustomTextures.me.setCustomModel(new ItemStack(Material.LIME_DYE), "enable"),
                        5, 1, LegacyColor.GREEN + "Сообщения о смерти включены",
                        LegacyColor.DARK_GREEN + "Сообщения о смерти игроков видны");
            } else {
                menu.add((p) -> {
                            f.setDeathView(true);
                            genChatSettingsMainMenu(player, before);
                            return true;
                        }, CustomTextures.me.setCustomModel(new ItemStack(Material.RED_DYE), "disable"),
                        5, 1, LegacyColor.RED + "Сообщения о смерти выключены",
                        LegacyColor.DARK_RED + "Сообщения о смерти игроков не видны");
            }

            if (f.getJoinView()) {
                menu.add((p) -> {
                            f.setJoinView(false);
                            genChatSettingsMainMenu(player, before);
                            return true;
                        }, CustomTextures.me.setCustomModel(new ItemStack(Material.LIME_DYE), "enable"),
                        6, 1, LegacyColor.GREEN + "Входы игроков включены",
                        LegacyColor.DARK_GREEN + "Сообщение о входе/выходе игроков видны");
            } else {
                menu.add((p) -> {
                            f.setJoinView(true);
                            genChatSettingsMainMenu(player, before);
                            return true;
                        }, CustomTextures.me.setCustomModel(new ItemStack(Material.RED_DYE), "disable"),
                        6, 1, LegacyColor.RED + "Входы игроков выключены",
                        LegacyColor.DARK_RED + "Сообщение о входе/выходе игроков не видны");
            }

            menu.add((p) -> {
                        before.run();
                        return true;
                    }, CustomTextures.me.setCustomModel(
                            new ItemStack(Material.RABBIT_FOOT),
                            "close_tab"),
                    8, 0, LegacyColor.RED + "Выйти из меню");


            menu.open(player, false);
        } else {
            ButtonMenu menu = new ButtonMenu("Меню " + LegacyColor.GRAY + "настроек чата", 3, plugin);

            PlayerManager.PlayerField f = MainPlugin.me.player.getPlayer(player);

            if (!f.getMatsView()) {
                menu.add((p) -> {
                            f.setMatsView(true);
                            genChatSettingsMainMenu(player, before);
                            return true;
                        }, CustomTextures.me.setCustomModel(new ItemStack(Material.LIME_DYE), "enable"),
                        2, 1, LegacyColor.GREEN + "Фильтр мата включен",
                        LegacyColor.DARK_GREEN + "Сообщения с матом будут запикиваться");
            } else {
                menu.add((p) -> {
                            f.setMatsView(false);
                            genChatSettingsMainMenu(player, before);
                            return true;
                        }, CustomTextures.me.setCustomModel(new ItemStack(Material.RED_DYE), "disable"),
                        2, 1, LegacyColor.RED + "Фильтр мата выключен",
                        LegacyColor.DARK_RED + "Сообщения с матом не будут запикиваться");
            }

            if (f.getGlobalChat()) {
                menu.add((p) -> {
                            f.setGlobalChat(false);
                            genChatSettingsMainMenu(player, before);
                            return true;
                        }, CustomTextures.me.setCustomModel(new ItemStack(Material.LIME_DYE), "enable"),
                        4, 1, LegacyColor.GREEN + "Глобал чат включен",
                        LegacyColor.DARK_GREEN + "Сообщения с ! в начале видны");
            } else {
                menu.add((p) -> {
                            f.setGlobalChat(true);
                            genChatSettingsMainMenu(player, before);
                            return true;
                        }, CustomTextures.me.setCustomModel(new ItemStack(Material.RED_DYE), "disable"),
                        4, 1, LegacyColor.RED + "Глобал чат выключен",
                        LegacyColor.DARK_RED + "Сообщения с ! в начале не видны");
            }

            if (f.getDeathView()) {
                menu.add((p) -> {
                            f.setDeathView(false);
                            genChatSettingsMainMenu(player, before);
                            return true;
                        }, CustomTextures.me.setCustomModel(new ItemStack(Material.LIME_DYE), "enable"),
                        5, 1, LegacyColor.GREEN + "Сообщения о смерти включены",
                        LegacyColor.DARK_GREEN + "Сообщения о смерти игроков видны");
            } else {
                menu.add((p) -> {
                            f.setDeathView(true);
                            genChatSettingsMainMenu(player, before);
                            return true;
                        }, CustomTextures.me.setCustomModel(new ItemStack(Material.RED_DYE), "disable"),
                        5, 1, LegacyColor.RED + "Сообщения о смерти выключены",
                        LegacyColor.DARK_RED + "Сообщения о смерти игроков не видны");
            }

            if (f.getJoinView()) {
                menu.add((p) -> {
                            f.setJoinView(false);
                            genChatSettingsMainMenu(player, before);
                            return true;
                        }, CustomTextures.me.setCustomModel(new ItemStack(Material.LIME_DYE), "enable"),
                        6, 1, LegacyColor.GREEN + "Входы игроков включены",
                        LegacyColor.DARK_GREEN + "Сообщение о входе/выходе игроков видны");
            } else {
                menu.add((p) -> {
                            f.setJoinView(true);
                            genChatSettingsMainMenu(player, before);
                            return true;
                        }, CustomTextures.me.setCustomModel(new ItemStack(Material.RED_DYE), "disable"),
                        6, 1, LegacyColor.RED + "Входы игроков выключены",
                        LegacyColor.DARK_RED + "Сообщение о входе/выходе игроков не видны");
            }

            menu.add((p) -> {
                        before.run();
                        return true;
                    }, CustomTextures.me.setCustomModel(new ItemStack(
                            Material.RED_DYE), "no"),
                    8, 0, LegacyColor.RED + "Выйти из меню");


            menu.open(player);
        }
    }

    public void genSettingsMainMenu(Player player, Runnable before) {
        if (!MainPlugin.me.resourcepack.hasResourcePack(player)) {
            ButtonMenu menu = new ButtonMenu("Меню " + LegacyColor.GRAY + "настроек", 3, plugin);

            if (player.hasPermission("mainplugin.hub_particles")) {
                menu.add((p) -> {
                            genSGplusParticlesMainMenu(player, () -> genSettingsMainMenu(p, before));
                            return true;
                        }, CustomTextures.me.setCustomModel(new ItemStack(Material.FIRE_CHARGE), "particles"), 2, 1,
                        LegacyColor.YELLOW + "Партиклы",
                        LegacyColor.GOLD + "Нереальные партиклы в хабах");
            } else {
                menu.add((p) -> {
                            p.sendActionBar(Component.text(LegacyColor.WHITE + "Партиклы доступны для привилегий " + LegacyColor.GRAY + LegacyColor.BOLD + "[SG]" + LegacyColor.RESET + LegacyColor.WHITE + " и " + LegacyColor.GOLD + LegacyColor.BOLD + "[SG+]"));
                            return true;
                        }, CustomTextures.me.setCustomModel(new ItemStack(Material.FIRE_CHARGE), "particles"), 2, 1,
                        LegacyColor.YELLOW + "Партиклы",
                        LegacyColor.GOLD + "Нереальные партиклы в хабах",
                        LegacyColor.GOLD + "Доступно для привилегий " + LegacyColor.GRAY + LegacyColor.BOLD + "[SG]" + LegacyColor.RESET + LegacyColor.GOLD + " и " + LegacyColor.GOLD + LegacyColor.BOLD + "[SG+]");
            }

            menu.add((p) -> {
                        genChatSettingsMainMenu(player, before);
                        return true;
                    }, CustomTextures.me.setCustomModel(new ItemStack(Material.PAPER), "message"), 4, 1, LegacyColor.WHITE + "Сообщения в чатах",
                    LegacyColor.GRAY + "Настройка системных сообщений");

            menu.add((p) -> {
                        genTimeMainMenu(player, before);
                        return true;
                    }, new ItemStack(Material.CLOCK), 6, 1, LegacyColor.YELLOW + "Время в хабах",
                    LegacyColor.GOLD + "Настройка времени в хабах");

            menu.add((p) -> {
                        before.run();
                        return true;
                    }, CustomTextures.me.setCustomModel(new ItemStack(
                            Material.RED_DYE), "no"),
                    8, 0, LegacyColor.RED + "Выйти из меню");

            menu.open(player);
        } else {
            genChatSettingsMainMenu(player, before);
        }
    }

    public void genReferralMainMenu(Player player,boolean fromMenu) {
        ButtonMenu bm = new ButtonMenu("Меню "+ LegacyColor.GRAY +"реферала",3,plugin);
        bm.add((p) -> false,new ItemStack(Material.NETHER_STAR),3,1,
        LegacyColor.WHITE +"Как работает?", LegacyColor.GRAY +"Ты создаешь реферальный айпи,",
        LegacyColor.GRAY +"скидываешь его другу и когда он", LegacyColor.GRAY +"играет 2 часа на сервере,",
        LegacyColor.GRAY +"то и ты и он получаете по "+ LegacyColor.GOLD + LegacyColor.BOLD +"250"+money(player)+ LegacyColor.GRAY +"!");
        bm.add((p) -> {
            p.chat("/help referral");
            return true;
        },new ItemStack(Material.DIAMOND),5,1,
        LegacyColor.AQUA +"Как создать?", LegacyColor.AQUA +"/referral create <код>");
        if (fromMenu)
            bm.add((p)->{
                genHubMainMenu(p);
                return true;
            }, CustomTextures.me.setCustomModel(new ItemStack(
            Material.RED_DYE),"no"),
            8,0, LegacyColor.RED +"Выйти из меню");

        bm.open(player);
    }

//    public void genEventMainMenu(Player player,boolean fromMenu) {
//        if (player.hasPermission("mainplugin.break_events")) {
//            ButtonMenu bm = new ButtonMenu("Меню " + c.gray + "ивентов", 3, plugin);
//
//            if (MainPlugin.me.event.closed) {
//                bm.add((p) -> {
//                            MainPlugin.me.event.closed = false;
//                            MainPlugin.me.event.generate("flat");
//                            return true;
//                        }, new ItemStack(Material.BEDROCK), 3, 1,
//                        c.dark_gray + "Плоский мир", c.gray + "Генерация плоского мира");
//
//                bm.add((p) -> {
//                            MainPlugin.me.event.closed = false;
//                            MainPlugin.me.event.generate("normal");
//                            return true;
//                        }, new ItemStack(Material.GRASS_BLOCK), 5, 1,
//                        c.green + "Обычный мир", c.dark_green + "Генерация обычного мира");
//            } else {
//                bm.add((p) -> {
//                            MainPlugin.me.event.closed = true;
//                            for (Worlds.world w:MainPlugin.me.w.getSection("event").getWorlds())
//                                for (Player pl:w.getWorld().getPlayers()) MainPlugin.me.w.teleport(pl,"hub");
//                            return true;
//                        }, new ItemStack(Material.BARRIER), 3, 1,
//                        c.red + "Выкл", c.dark_red + "Выключить мир");
//
//                bm.add((p) -> {
//                            MainPlugin.me.w.teleport(player, "event");
//                            return true;
//                        }, new ItemStack(Material.GRASS_BLOCK), 5, 1,
//                        c.green + "Телепорт", c.dark_green + "Телепортироваться в мир");
//            }
//
//            if (fromMenu)
//                bm.add((p)->{
//                    genHubMainMenu(p);
//                    return true;
//                },SomeUtil.CustomTextures.me.setCustomModel(new ItemStack(
//                Material.RED_DYE),"no"),
//                8,0,c.red+"Выйти из меню");
//
//            bm.open(player);
//        } else {
//            if (!MainPlugin.me.event.closed && !MainPlugin.me.event.generated) {
//                MainPlugin.me.w.teleport(player, "event");
//            } else {
//                player.spigot().sendMessage(ChatMessageType.ACTION_BAR,new TextComponent(c.red+"Ивент выключен!"));
//            }
//        }
//    }

    public void genArcadeHubMainMenu(Player player) {
        ButtonMenu menu = new ButtonMenu("Меню "+ LegacyColor.GRAY +"хаба",3,plugin);

        int online = 0;
        online += Bukkit.getWorld("landio").getPlayers().size();

        menu.add((p) -> {
            MainPlugin.me.worlds.teleport(p,"landio");
            return true;
        },new ItemStack(Material.POPPED_CHORUS_FRUIT),1,1,
        LegacyColor.LIGHT_PURPLE +"Ланд.ио",
        LegacyColor.DARK_PURPLE +"Захватываешь территорию и выигрываешь","",
        LegacyColor.DARK_GREEN + LegacyColor.BOLD +"Онлайн: "+ LegacyColor.GREEN + LegacyColor.BOLD +online);

        online = 0;
        online += Bukkit.getWorld("capybara").getPlayers().size();
        online += Bukkit.getWorld("capybara_hub").getPlayers().size();

        menu.add((p) -> {
            MainPlugin.me.worlds.teleport(p,"capybara_hub");
            return true;
        },new ItemStack(Material.MELON_SLICE),7,1,
        LegacyColor.YELLOW +"Капибара", LegacyColor.GOLD +"Туккон про капибару","",
        LegacyColor.DARK_GREEN + LegacyColor.BOLD +"Онлайн: "+ LegacyColor.GREEN + LegacyColor.BOLD +online);

        menu.add((p) -> {
            MainPlugin.me.worlds.teleport(p,"hub");
            return true;
        },new ItemStack(Material.NETHER_STAR),4,1,
        LegacyColor.YELLOW +"Хаб", LegacyColor.GOLD +"Телепортироваться в хаб");

        menu.add((p)->true, CustomTextures.me.setCustomModel(new ItemStack(
                        Material.RED_DYE),"no"),
                8,0, LegacyColor.RED +"Выйти из меню");

        menu.open(player);
    }

    public void genHubPvpMainMenu(Player player) {
        if (!MainPlugin.me.resourcepack.hasResourcePack(player)) {
            ButtonMenu menu = new ButtonMenu("Меню " + LegacyColor.GRAY + "хаба", 3, plugin);

            int online = 0;
            online += Bukkit.getWorld("skypvp").getPlayers().size();

            menu.add((p) -> {
                MainPlugin.me.worlds.teleport(p, "skypvp");
                return true;
            }, new ItemStack(Material.IRON_AXE), 3, 1,
            LegacyColor.WHITE + "Скайпвп",
            LegacyColor.GRAY + "Прикольная мини-игра",
            LegacyColor.GRAY + "Для пвпшеров", "",
            LegacyColor.DARK_GREEN + LegacyColor.BOLD + "Онлайн: " + LegacyColor.GREEN + LegacyColor.BOLD + online);

            setOnline(menu,3,1,online);

            online = 0;
            for (DuelsProcess p : MainPlugin.me.duels.processes)
                online += p.players.size();
            online += Bukkit.getWorld("duels_hub").getPlayers().size();

            menu.add((p) -> {
                MainPlugin.me.worlds.teleport(p, "duels_hub");
                return true;
            }, new ItemStack(Material.TOTEM_OF_UNDYING), 5, 1,
            LegacyColor.YELLOW + "Дуэли",
            LegacyColor.GOLD + "ПВП дуэли на китах", "",
            LegacyColor.DARK_GREEN + LegacyColor.BOLD + "Онлайн: " + LegacyColor.GREEN + LegacyColor.BOLD + online);

            setOnline(menu,5,1,online);

            menu.add((p) -> {
                genHubMainMenu(p);
                return true;
            }, new ItemStack(Material.RED_DYE),
            8, 0, LegacyColor.RED + "В главное меню");

            menu.open(player, false);
        } else {
            ButtonMenu menu = new ButtonMenu(CustomTextures.me.getCustomMenu("pvp_menu"), 1, plugin);

            ItemStack air_item = CustomTextures.me.setCustomModel(new ItemStack(Material.LIGHT_GRAY_STAINED_GLASS_PANE),"air_item");

            int online = 0;
            online += Bukkit.getWorld("skypvp").getPlayers().size();

            menu.add((p) -> {
                MainPlugin.me.worlds.teleport(p, "skypvp");
                return true;
            }, air_item, 0, 0, 3, 1,
            LegacyColor.WHITE + "Скайпвп",
            LegacyColor.GRAY + "Прикольная мини-игра",
            LegacyColor.GRAY + "Для пвпшеров", "",
            LegacyColor.DARK_GREEN + LegacyColor.BOLD + "Онлайн: " + LegacyColor.GREEN + LegacyColor.BOLD + online);

            setOnlineWide(menu,0,0,online);

            online = 0;
            for (DuelsProcess p : MainPlugin.me.duels.processes)
                online += p.players.size();
            online += Bukkit.getWorld("duels_hub").getPlayers().size();

            menu.add((p) -> {
                MainPlugin.me.worlds.teleport(p, "duels_hub");
                return true;
            }, air_item, 3, 0, 3, 1,
            LegacyColor.YELLOW + "Дуэли",
            LegacyColor.GOLD + "ПВП дуэли на китах", "",
            LegacyColor.DARK_GREEN + LegacyColor.BOLD + "Онлайн: " + LegacyColor.GREEN + LegacyColor.BOLD + online);

            setOnlineWide(menu,3,0,online);

            menu.add((p) -> {
                        genHubMainMenu(p);
                        return true;
                    }, air_item, 8, 0,
                    LegacyColor.RED + "В главное меню");

            menu.open(player, false);
        }
    }

    public void genHubSingleMainMenu(Player player) {
        if (!MainPlugin.me.resourcepack.hasResourcePack(player)) {
            ButtonMenu menu = new ButtonMenu("Меню " + LegacyColor.GRAY + "хаба", 3, plugin);

            int online = 0;
            online += Bukkit.getWorld("soda_parkour").getPlayers().size();

            menu.add((p) -> {
                        MainPlugin.me.worlds.teleport(p, "soda_parkour");
                        return true;
                    }, new ItemStack(Material.EMERALD_BLOCK), 3, 1,
                    LegacyColor.GREEN + "Паркур",
                    LegacyColor.DARK_GREEN + "Для паркур мастеров", "",
                    LegacyColor.DARK_GREEN + LegacyColor.BOLD + "Онлайн: " + LegacyColor.GREEN + LegacyColor.BOLD + online);

            setOnline(menu,3,1,online);

            online = 0;
            online += Bukkit.getWorld("capybara_hub").getPlayers().size();
            online += Bukkit.getWorld("capybara").getPlayers().size();

            menu.add((p) -> {
                MainPlugin.me.worlds.teleport(p, "capybara_hub");
                return true;
            }, new ItemStack(Material.MELON_SLICE), 5, 1,
            LegacyColor.GOLD + "Капибара",
            LegacyColor.YELLOW + "Тайкун про капибару",
            LegacyColor.YELLOW + "ПОКУПКА НА SHIFT", "",
            LegacyColor.DARK_GREEN + LegacyColor.BOLD + "Онлайн: " + LegacyColor.GREEN + LegacyColor.BOLD + online);

            setOnline(menu,5,1,online);

            menu.add((p) -> {
                        genHubMainMenu(p);
                        return true;
                    }, new ItemStack(Material.RED_DYE),
                    8, 0, LegacyColor.RED + "В главное меню");

            menu.open(player, false);
        } else {
            ButtonMenu menu = new ButtonMenu(CustomTextures.me.getCustomMenu("single_menu"), 1, plugin);

            ItemStack air_item = CustomTextures.me.setCustomModel(new ItemStack(Material.LIGHT_GRAY_STAINED_GLASS_PANE),"air_item");

            int online = 0;
            online += Bukkit.getWorld("soda_parkour").getPlayers().size();

            menu.add((p) -> {
                MainPlugin.me.worlds.teleport(p, "soda_parkour");
                return true;
            }, air_item, 0, 0, 3, 1,
            LegacyColor.GREEN + "Паркур",
            LegacyColor.DARK_GREEN + "Для паркур мастеров", "",
            LegacyColor.DARK_GREEN + LegacyColor.BOLD + "Онлайн: " + LegacyColor.GREEN + LegacyColor.BOLD + online);

            setOnlineWide(menu,0,0,online);

            online = 0;
            online += Bukkit.getWorld("capybara_hub").getPlayers().size();
            online += Bukkit.getWorld("capybara").getPlayers().size();

            menu.add((p) -> {
                MainPlugin.me.worlds.teleport(p, "capybara_hub");
                return true;
            }, air_item, 3, 0, 3, 1,
            LegacyColor.GOLD + "Капибара",
            LegacyColor.YELLOW + "Тайкун про капибару",
            LegacyColor.YELLOW + "ПОКУПКА НА SHIFT", "",
            LegacyColor.DARK_GREEN + LegacyColor.BOLD + "Онлайн: " + LegacyColor.GREEN + LegacyColor.BOLD + online);

            setOnlineWide(menu,3,0,online);

            menu.add((p) -> {
                genHubMainMenu(p);
                return true;
            }, air_item, 8, 0,
            LegacyColor.RED + "В главное меню");

            menu.open(player, false);
        }
    }



    public void genHubArcadesMainMenu(Player player) {
        if (!MainPlugin.me.resourcepack.hasResourcePack(player)) {
            ButtonMenu menu = new ButtonMenu("Меню " + LegacyColor.GRAY + "хаба", 3, plugin);

            int online = 0;
            online += Bukkit.getWorld("colorbattle_hub").getPlayers().size();
            for (ColorbattleProcess p : MainPlugin.me.colorbattle.processes)
                online += p.getPlayersNonLeft().size();

            menu.add((p) -> {
                        MainPlugin.me.worlds.teleport(p, "colorbattle_hub");
                        return true;
                    }, new ItemStack(Material.RED_GLAZED_TERRACOTTA), 3, 1,
                    LegacyColor.RED + "Колорбаттл",
                    LegacyColor.DARK_RED + "Не упади!", "",
                    LegacyColor.DARK_GREEN + LegacyColor.BOLD + "Онлайн: " + LegacyColor.GREEN + LegacyColor.BOLD + online);

            setOnline(menu,3,1,online);

            online = 0;
            online += Bukkit.getWorld("landio").getPlayers().size();
//            online += Bukkit.getWorld("capybara").getPlayers().size();
//            online += Bukkit.getWorld("arcade_hub").getPlayers().size();
//            online += Bukkit.getWorld("capybara_hub").getPlayers().size();

            menu.add((p) -> {
                        MainPlugin.me.worlds.teleport(p, "landio");
                        return true;
                    }, new ItemStack(Material.CHORUS_FRUIT), 5, 1,
                    LegacyColor.LIGHT_PURPLE + "Ланд.ио",
                    LegacyColor.DARK_PURPLE + "Чилловая игра",
                    LegacyColor.DARK_PURPLE + "Похожа на paper.io", "",
                    LegacyColor.DARK_GREEN + LegacyColor.BOLD + "Онлайн: " + LegacyColor.GREEN + LegacyColor.BOLD + online);

            setOnline(menu,5,1,online);



            menu.add((p) -> {
                        genHubMainMenu(p);
                        return true;
                    }, new ItemStack(Material.RED_DYE),
                    8, 0, LegacyColor.RED + "В главное меню");

            menu.open(player, false);
        } else {
            ButtonMenu menu = new ButtonMenu(CustomTextures.me.getCustomMenu("arcades_menu"), 1, plugin);

            ItemStack air_item = CustomTextures.me.setCustomModel(new ItemStack(Material.LIGHT_GRAY_STAINED_GLASS_PANE),"air_item");

            int online = Minigames.getMinigame("colorbattle").getTotalOnline() + Bukkit.getWorld("colorbattle_hub").getPlayerCount();

            menu.add((p) -> {
                        MainPlugin.me.worlds.teleport(p, "colorbattle_hub");
                        return true;
                    }, air_item, 0, 0, 3, 1,
                    LegacyColor.RED + "Колорбаттл", LegacyColor.DARK_RED + "АКА блокпати",
                    LegacyColor.DARK_RED + "Не упади!","",
                    LegacyColor.DARK_GREEN + LegacyColor.BOLD + "Онлайн: " + LegacyColor.GREEN + LegacyColor.BOLD + online);

            setOnlineWide(menu,0,0,online);

            online = Minigames.getMinigame("landio").getTotalOnline();

            menu.add((p) -> {
                        MainPlugin.me.worlds.teleport(p, "landio");
                        return true;
                    }, air_item, 3, 0, 3, 1,
                    LegacyColor.LIGHT_PURPLE + "Ланд.ио",
                    LegacyColor.DARK_PURPLE + "Чилловая игра",
                    LegacyColor.DARK_PURPLE + "Похожа на paper.io", "",
                    LegacyColor.DARK_GREEN + LegacyColor.BOLD + "Онлайн: " + LegacyColor.GREEN + LegacyColor.BOLD + online);

            setOnlineWide(menu,3,0,online);

            menu.add((p) -> {
                        genHubMainMenu(p);
                        return true;
                    }, air_item, 8, 0,
                    LegacyColor.RED + "В главное меню");

            menu.open(player, false);
        }
    }

    public void genHubSurvivalMainMenu(Player player) {
        if (!MainPlugin.me.resourcepack.hasResourcePack(player)) {
            ButtonMenu menu = new ButtonMenu("Меню " + LegacyColor.GRAY + "хаба", 3, plugin);

            int online = 0;
            for (WorldInfo w : MainPlugin.me.worlds.getSection("world").getWorlds())
                online += w.getWorld().getPlayerCount();

            menu.add((p) -> {
                        MainPlugin.me.worlds.teleport(p, "world");
                        return true;
                    }, new ItemStack(Material.GRASS_BLOCK), 2, 1,
                    LegacyColor.GREEN + "Выживание", LegacyColor.DARK_GREEN + "Обычное выживание", "",
                    LegacyColor.DARK_GREEN + LegacyColor.BOLD + "Онлайн: " + LegacyColor.GREEN + LegacyColor.BOLD + online);

            setOnline(menu,2,1,online);

            online = 0;
            for (WorldInfo w : MainPlugin.me.worlds.getSection("vip").getWorlds())
                online += w.getWorld().getPlayerCount();

            menu.add((p) -> {
                        MainPlugin.me.worlds.teleport(p, "vip");
                        return true;
                    }, new ItemStack(Material.END_CRYSTAL), 4, 1,
                    LegacyColor.AQUA + "Приватка", LegacyColor.BLUE + "Приватное выживание",
                    LegacyColor.BLUE + "Открыта. 5 СЕЗОН!!!", "",
                    LegacyColor.DARK_GREEN + LegacyColor.BOLD + "Онлайн: " + LegacyColor.GREEN + LegacyColor.BOLD + online);

            setOnline(menu,4,1,online);

            online = 0;
            for (WorldInfo w : MainPlugin.me.worlds.getSection("trash").getWorlds())
                online += w.getWorld().getPlayerCount();

            menu.add((p) -> {
                MainPlugin.me.worlds.teleport(p, "trash");
                return true;
            }, new ItemStack(Material.LAVA_BUCKET), 6, 1,
            LegacyColor.GOLD + "Анархия", LegacyColor.YELLOW + "Разрешен иксрей", "",
            LegacyColor.DARK_GREEN + LegacyColor.BOLD + "Онлайн: " + LegacyColor.GREEN + LegacyColor.BOLD + online);

            setOnline(menu,6,1,online);

            menu.add((p) -> {
                genHubMainMenu(p);
                return true;
            }, new ItemStack(Material.RED_DYE),
            8, 0, LegacyColor.RED + "В главное меню");

            menu.open(player, false);
        } else {
            ButtonMenu menu = new ButtonMenu(CustomTextures.me.getCustomMenu("survival_menu"), 2, plugin);

            ItemStack air_item = CustomTextures.me.setCustomModel(new ItemStack(Material.LIGHT_GRAY_STAINED_GLASS_PANE),"air_item");

            int online = 0;
            for (WorldInfo w : MainPlugin.me.worlds.getSection("world").getWorlds())
                online += w.getWorld().getPlayerCount();

            menu.add((p) -> {
                MainPlugin.me.worlds.teleport(p, "world");
                return true;
            }, air_item, 0, 0, 3, 1,
            LegacyColor.GREEN + "Выживание", LegacyColor.DARK_GREEN + "Обычное выживание", "",
            LegacyColor.DARK_GREEN + LegacyColor.BOLD + "Онлайн: " + LegacyColor.GREEN + LegacyColor.BOLD + online);

            setOnlineWide(menu,0,0,online);

            online = 0;
            for (WorldInfo w : MainPlugin.me.worlds.getSection("trash").getWorlds())
                online += w.getWorld().getPlayerCount();

            menu.add((p) -> {
                MainPlugin.me.worlds.teleport(p, "trash");
                return true;
            }, air_item, 3, 0, 3, 1,
            LegacyColor.GOLD + "Анархия", LegacyColor.YELLOW + "Разрешен иксрей", "",
            LegacyColor.DARK_GREEN + LegacyColor.BOLD + "Онлайн: " + LegacyColor.GREEN + LegacyColor.BOLD + online);

            setOnlineWide(menu,3,0,online);

            online = 0;
            for (WorldInfo w : MainPlugin.me.worlds.getSection("vip").getWorlds())
                online += w.getWorld().getPlayerCount();

            menu.add((p) -> {
                        MainPlugin.me.worlds.teleport(p, "vip");
                        return true;
                    }, air_item, 0, 1, 3, 1,
                LegacyColor.AQUA + "Приватка", LegacyColor.BLUE + "Приватное выживание",
                LegacyColor.BLUE + "Открыта. 5 СЕЗОН!!!", "",
                LegacyColor.DARK_GREEN + LegacyColor.BOLD + "Онлайн: " + LegacyColor.GREEN + LegacyColor.BOLD + online);

            setOnlineWide(menu,0,1,online);

            menu.add((p) -> {
                genHubMainMenu(p);
                return true;
            }, air_item, 8, 1,
            LegacyColor.RED + "В главное меню");

            menu.open(player, false);
        }
    }

    public void setOnlineWide(ButtonMenu menu, int x, int y, int online) {
        if (online < 64 && online > 0) {
            ButtonMenu.button b = menu.getButton(x, y);
            b.width = 2;
            ButtonMenu.button b2 = b.clone();
            b2.x = x + 2;
            b2.width = 1;
            b2.item.setAmount(online);
            menu.add(b2);
        }
    }

    public void setOnline(ButtonMenu menu, int x, int y, int online) {
        if (online < 64 && online > 0) {
            menu.getButton(x, y).item.setAmount(online);
        }
    }

    public void genHubMainMenu(Player player) {
        if (!MainPlugin.me.resourcepack.hasResourcePack(player)) {
            ButtonMenu menu = new ButtonMenu("Меню " + LegacyColor.GRAY + "хаба", 5, plugin);

            menu.add((p) -> {
                        QuickGameManager.teleportToGame(p);
                        return true;
                    }, new ItemStack(Material.CLOCK), 1, 2,
                    LegacyColor.YELLOW + "Поиск игры",
                    LegacyColor.GOLD + "Ищет игру с наибольшим кол-вом игроков");


            menu.add((p) -> {
                        genDonateMenu(p, () -> {
                            genHubMainMenu(p);
                        });
                        return true;
                    }, enchantedItem(new ItemStack(Material.GOLD_BLOCK)), 0, 0,
                    LegacyColor.YELLOW + "Экономика и донат", LegacyColor.GOLD + "Монеты, блины и привилегии");


            menu.add((p) -> {
                        genSettingsMainMenu(p, () -> genHubMainMenu(p));
                        return true;
                    }, new ItemStack(Material.FIREWORK_STAR), 0, 4,
                    LegacyColor.WHITE + "Настройки", LegacyColor.GRAY + "Настройки чата и времени");

            menu.add((p) -> {
                        player.performCommand("discord");
                        return true;
                    }, new ItemStack(Material.FIRE_CHARGE), 2, 4,
                    LegacyColor.GOLD + "Наш Дискорд", LegacyColor.YELLOW + "Получить ссылку на наш дискорд");

            menu.add((p) -> {
                        player.performCommand("site");
                        return true;
                    }, new ItemStack(Material.ENDER_EYE), 1, 4,
                    LegacyColor.GREEN + "Наш сайт", LegacyColor.DARK_GREEN + "Получить ссылку на наш сайт");

            int online = 0;
            for (WorldInfo w : MainPlugin.me.worlds.getSection("world").getWorlds())
                online += w.getWorld().getPlayerCount();

            menu.add((p) -> {
                        MainPlugin.me.worlds.teleport(p, "world");
                        return true;
                    }, new ItemStack(Material.GRASS_BLOCK), 3, 1,
                    LegacyColor.GREEN + "Выживание", LegacyColor.DARK_GREEN + "Обычное выживание", "",
                    LegacyColor.DARK_GREEN + LegacyColor.BOLD + "Онлайн: " + LegacyColor.GREEN + LegacyColor.BOLD + online);

            setOnline(menu,3,1,online);

            online = 0;
            for (WorldInfo w : MainPlugin.me.worlds.getSection("vip").getWorlds())
                online += w.getWorld().getPlayerCount();

            menu.add((p) -> false, new ItemStack(Material.END_CRYSTAL), 4, 1,
                    LegacyColor.AQUA + "Приватка", LegacyColor.BLUE + "Приватное выживание",
                    LegacyColor.BLUE + "Закрыта! Ждем 5 сезон.", "",
                    LegacyColor.DARK_GREEN + LegacyColor.BOLD + "Онлайн: " + LegacyColor.GREEN + LegacyColor.BOLD + online);

            setOnline(menu,4,1,online);

            online = 0;
            for (WorldInfo w : MainPlugin.me.worlds.getSection("trash").getWorlds())
                online += w.getWorld().getPlayerCount();

            menu.add((p) -> {
                        MainPlugin.me.worlds.teleport(p, "trash");
                        return true;
                    }, new ItemStack(Material.LAVA_BUCKET), 5, 1,
                    LegacyColor.GOLD + "Анархия", LegacyColor.YELLOW + "Разрешен иксрей", "",
                    LegacyColor.DARK_GREEN + LegacyColor.BOLD + "Онлайн: " + LegacyColor.GREEN + LegacyColor.BOLD + online);

            setOnline(menu,5,1,online);

            online = 0;
            for (BedwarsProcess p : MainPlugin.me.bedwars.processes)
                online += p.getPlayersNonLeft().size();
            online += Bukkit.getWorld("bedwars_hub").getPlayers().size();

            menu.add((p) -> {
                        MainPlugin.me.worlds.teleport(p, "bedwars_hub");
                        return true;
                    }, new ItemStack(Material.RED_BED), 6, 1,
                    LegacyColor.RED + "Бедварс",
                    LegacyColor.DARK_RED + "Игра для настоящих",
                    LegacyColor.DARK_RED + "1337 пацанчиков", "",
                    LegacyColor.DARK_GREEN + LegacyColor.BOLD + "Онлайн: " + LegacyColor.GREEN + LegacyColor.BOLD + online);

            setOnline(menu,6,1,online);

            online = 0;
            for (SkywarsProcess p : MainPlugin.me.skywars.processes)
                online += p.getPlayersNonLeft().size();
            online += Bukkit.getWorld("skywars_hub").getPlayers().size();

            menu.add((p) -> {
                        MainPlugin.me.worlds.teleport(p, "skywars_hub");
                        return true;
                    }, new ItemStack(Material.BOW), 7, 1,
                    LegacyColor.AQUA + "Скайварс", LegacyColor.BLUE + "Летающие острова с ресами", "",
                    LegacyColor.DARK_GREEN + LegacyColor.BOLD + "Онлайн: " + LegacyColor.GREEN + LegacyColor.BOLD + online);

            setOnline(menu,7,1,online);

            online = 0;
            online += Bukkit.getWorld("skypvp").getPlayers().size();

            menu.add((p) -> {
                        MainPlugin.me.worlds.teleport(p, "skypvp");
                        return true;
                    }, new ItemStack(Material.IRON_AXE), 3, 2,
                    LegacyColor.WHITE + "Скайпвп",
                    LegacyColor.GRAY + "Прикольная мини-игра",
                    LegacyColor.GRAY + "Для пвпшеров", "",
                    LegacyColor.DARK_GREEN + LegacyColor.BOLD + "Онлайн: " + LegacyColor.GREEN + LegacyColor.BOLD + online);

            setOnline(menu,3,2,online);

            online = 0;
            online += Bukkit.getWorld("landio").getPlayers().size();
//            online += Bukkit.getWorld("capybara").getPlayers().size();
//            online += Bukkit.getWorld("arcade_hub").getPlayers().size();
//            online += Bukkit.getWorld("capybara_hub").getPlayers().size();

            menu.add((p) -> {
                MainPlugin.me.worlds.teleport(p, "landio");
                return true;
            }, new ItemStack(Material.CHORUS_FRUIT), 4, 2,
            LegacyColor.LIGHT_PURPLE + "Ланд.ио",
            LegacyColor.DARK_PURPLE + "Чилловая игра",
            LegacyColor.DARK_PURPLE + "Похожа на paper.io", "",
            LegacyColor.DARK_GREEN + LegacyColor.BOLD + "Онлайн: " + LegacyColor.GREEN + LegacyColor.BOLD + online);

            setOnline(menu,4,2,online);

            online = 0;
            online += Bukkit.getWorld("soda_parkour").getPlayers().size();

            menu.add((p) -> {
                        MainPlugin.me.worlds.teleport(p, "soda_parkour");
                        return true;
                    }, new ItemStack(Material.EMERALD_BLOCK), 5, 2,
                    LegacyColor.GREEN + "Паркур",
                    LegacyColor.DARK_GREEN + "Для паркур мастеров", "",
                    LegacyColor.DARK_GREEN + LegacyColor.BOLD + "Онлайн: " + LegacyColor.GREEN + LegacyColor.BOLD + online);

            setOnline(menu,5,2,online);

            online = 0;
            for (HidenseekProcess p : MainPlugin.me.hidenseek.processes)
                online += p.getPlayersNonLeft().size();
            online += Bukkit.getWorld("hidenseek_hub").getPlayers().size();

            menu.add((p) -> {
                        MainPlugin.me.worlds.teleport(p, "hidenseek_hub");
                        return true;
                    }, new ItemStack(Material.PUFFERFISH_BUCKET), 6, 2,
                    LegacyColor.WHITE + "Прятки",
                    LegacyColor.GRAY + "Прятки в блоках", "",
                    LegacyColor.DARK_GREEN + LegacyColor.BOLD + "Онлайн: " + LegacyColor.GREEN + LegacyColor.BOLD + online);

            setOnline(menu,6,2,online);

            online = 0;
            for (DuelsProcess p : MainPlugin.me.duels.processes)
                online += p.players.size();
            online += Bukkit.getWorld("duels_hub").getPlayers().size();

            menu.add((p) -> {
                        MainPlugin.me.worlds.teleport(p, "duels_hub");
                        return true;
                    }, new ItemStack(Material.TOTEM_OF_UNDYING), 7, 2,
                    LegacyColor.YELLOW + "Дуэли",
                    LegacyColor.GOLD + "ПВП дуэли на китах", "",
                    LegacyColor.DARK_GREEN + LegacyColor.BOLD + "Онлайн: " + LegacyColor.GREEN + LegacyColor.BOLD + online);

            setOnline(menu,7,2,online);

            online = 0;
            for (TntrunProcess p : MainPlugin.me.tntrun.processes)
                online += p.getPlayersNonLeft().size();
            online += Bukkit.getWorld("tntrun_hub").getPlayers().size();

            menu.add((p) -> {
                        MainPlugin.me.worlds.teleport(p, "tntrun_hub");
                        return true;
                    }, new ItemStack(Material.TNT), 5, 3,
                    LegacyColor.RED + "Тнтран",
                    LegacyColor.DARK_RED + "Уютненько", "",
                    LegacyColor.DARK_GREEN + LegacyColor.BOLD + "Онлайн: " + LegacyColor.GREEN + LegacyColor.BOLD + online);

            setOnline(menu,5,3,online);

            online = 0;
            online += Bukkit.getWorld("colorbattle_hub").getPlayers().size();
            for (ColorbattleProcess p : MainPlugin.me.colorbattle.processes)
                online += p.getPlayersNonLeft().size();

            menu.add((p) -> {
                    MainPlugin.me.worlds.teleport(p, "colorbattle_hub");
                    return true;
                }, new ItemStack(Material.RED_GLAZED_TERRACOTTA), 6, 3,
                LegacyColor.RED + "Колорбаттл",
                LegacyColor.DARK_RED + "Не упади!", "",
                LegacyColor.DARK_GREEN + LegacyColor.BOLD + "Онлайн: " + LegacyColor.GREEN + LegacyColor.BOLD + online);

            setOnline(menu,6,3,online);

            online = 0;
            online += Bukkit.getWorld("capybara_hub").getPlayers().size();
            online += Bukkit.getWorld("capybara").getPlayers().size();

            menu.add((p) -> {
                MainPlugin.me.worlds.teleport(p, "capybara_hub");
                return true;
            }, new ItemStack(Material.MELON_SLICE), 7, 3,
            LegacyColor.GOLD + "Капибара",
            LegacyColor.YELLOW + "Тайкун про капибару",
            LegacyColor.YELLOW + "ПОКУПКА НА SHIFT", "",
            LegacyColor.DARK_GREEN + LegacyColor.BOLD + "Онлайн: " + LegacyColor.GREEN + LegacyColor.BOLD + online);

            setOnline(menu,7,3,online);

            online = 0;
            online += Bukkit.getWorld("randomrush_hub").getPlayers().size();
            online += MainPlugin.me.randomrush.getTotalOnline();

            menu.add((p) -> {
                        MainPlugin.me.worlds.teleport(p, "randomrush_hub");
                        return true;
                    }, new ItemStack(Material.BRICKS), 4, 3,
                    LegacyColor.RED + "Рандомраш",
                    LegacyColor.DARK_RED + "Каждые 15 сек вы получаете рандомный предмет",
                    LegacyColor.DARK_RED + "Цель игры: скинуть всех в бездну",
                    "",
                    LegacyColor.DARK_GREEN + LegacyColor.BOLD + "Онлайн: " + LegacyColor.GREEN + LegacyColor.BOLD + online);

            setOnline(menu,4,3,online);


            menu.add((p) -> true, CustomTextures.me.setCustomModel(new ItemStack(
                            Material.RED_DYE), "no"),
                    8, 0, LegacyColor.RED + "Выйти из меню");

            menu.open(player, false);
        } else {
            ButtonMenu menu = new ButtonMenu(CustomTextures.me.getCustomMenu("main_menu"), 5, plugin);

            ItemStack air_item = CustomTextures.me.setCustomModel(new ItemStack(Material.LIGHT_GRAY_STAINED_GLASS_PANE),"air_item");

            menu.add((p) -> {
                QuickGameManager.teleportToGame(p);
                return true;
            }, air_item, 8, 4,
            LegacyColor.YELLOW + "Поиск игры",
            LegacyColor.GOLD + "Ищет игру с наибольшим",
            LegacyColor.GOLD + "Количеством игроков");

            menu.add((p) -> {
                genDonateMenu(p, () -> {
                    genHubMainMenu(p);
                });
                return true;
            }, air_item, 0, 4,
            LegacyColor.YELLOW + "Экономика и донат",
            LegacyColor.GOLD + "Монеты, блины и привилегии");


            menu.add((p) -> {
                genSettingsMainMenu(p, () -> genHubMainMenu(p));
                return true;
            }, air_item, 1, 4,
            LegacyColor.WHITE + "Настройки",
            LegacyColor.GRAY + "Настройки чата и времени");

            menu.add((p) -> {
                player.performCommand("site");
                return true;
            }, air_item, 2, 4,
            LegacyColor.GREEN + "Наш сайт",
            LegacyColor.DARK_GREEN + "Получить ссылку на наш сайт");

            menu.add((p) -> {
                player.performCommand("discord");
                return true;
            }, air_item, 3, 4,
            LegacyColor.GOLD + "Наш Дискорд",
            LegacyColor.YELLOW + "Получить ссылку на наш дискорд");

            int online = 0;
            for (WorldInfo w : MainPlugin.me.worlds.getSection("world").getWorlds())
                online += w.getWorld().getPlayerCount();

            menu.add((p) -> {
                genHubSurvivalMainMenu(p);
                return true;
            }, air_item, 0, 0, 3, 1,
            LegacyColor.GREEN + "Выживание",
            LegacyColor.DARK_GREEN + "Обычное выживание,",
            LegacyColor.DARK_GREEN + "Анархия и",
            LegacyColor.DARK_GREEN + "Приватка", "",
            LegacyColor.DARK_GREEN + LegacyColor.BOLD + "Онлайн: " + LegacyColor.GREEN + LegacyColor.BOLD + online);

            setOnlineWide(menu,0,0,online);

            online = Minigames.getMinigame("parkour").getTotalOnline();

            menu.add((p) -> {
                MainPlugin.me.worlds.teleport(p, "soda_parkour");
                return true;
            }, air_item, 3, 0, 3, 1,
            LegacyColor.GREEN + "Паркур",
            LegacyColor.DARK_GREEN + "Для паркур мастеров", "",
            LegacyColor.DARK_GREEN + LegacyColor.BOLD + "Онлайн: " + LegacyColor.GREEN + LegacyColor.BOLD + online);

            setOnlineWide(menu,3,0,online);

            online = Minigames.getMinigame("skypvp").getTotalOnline();

            menu.add((p) -> {
                MainPlugin.me.worlds.teleport(p, "skypvp");
                return true;
            }, air_item, 6, 0, 3, 1,
            LegacyColor.WHITE + "Скайпвп",
            LegacyColor.GRAY + "Прикольная мини-игра",
            LegacyColor.GRAY + "Для пвпшеров","",
            LegacyColor.DARK_GREEN + LegacyColor.BOLD + "Онлайн: " + LegacyColor.GREEN + LegacyColor.BOLD + online);

            setOnlineWide(menu,6,0,online);

            online = Minigames.getMinigame("skywars").getTotalOnline() + Bukkit.getWorld("skywars_hub").getPlayerCount();

            menu.add((p) -> {
                MainPlugin.me.worlds.teleport(p, "skywars_hub");
                return true;
            }, air_item, 0, 1, 3, 1,
            LegacyColor.AQUA + "Скайварс",
            LegacyColor.BLUE + "Летающие острова",
            LegacyColor.BLUE + "С ресами", "",
            LegacyColor.DARK_GREEN + LegacyColor.BOLD + "Онлайн: " + LegacyColor.GREEN + LegacyColor.BOLD + online);

            setOnlineWide(menu,0,1,online);

            online = Minigames.getMinigame("capybara").getTotalOnline();

            menu.add((p) -> {
                MainPlugin.me.worlds.teleport(p, "capybara_hub");
                return true;
            }, air_item, 3, 1, 3, 1,
            LegacyColor.GOLD + "Капибара",
            LegacyColor.YELLOW + "Тайкун про капибару",
            LegacyColor.YELLOW + "ПОКУПКА НА SHIFT", "",
            LegacyColor.DARK_GREEN + LegacyColor.BOLD + "Онлайн: " + LegacyColor.GREEN + LegacyColor.BOLD + online);

            setOnlineWide(menu,3,1,online);

            online = Minigames.getMinigame("duels").getTotalOnline() + Bukkit.getWorld("duels_hub").getPlayerCount();

            menu.add((p) -> {
                MainPlugin.me.worlds.teleport(p, "duels_hub");
                return true;
            }, air_item, 6, 1, 3, 1,
            LegacyColor.YELLOW + "Дуэли",
            LegacyColor.GOLD + "ПВП дуэли на китах", "",
            LegacyColor.DARK_GREEN + LegacyColor.BOLD + "Онлайн: " + LegacyColor.GREEN + LegacyColor.BOLD + online);

            setOnlineWide(menu,6,1,online);

            online = Minigames.getMinigame("hidenseek").getTotalOnline() + Bukkit.getWorld("hidenseek_hub").getPlayerCount();

            menu.add((p) -> {
                MainPlugin.me.worlds.teleport(p, "hidenseek_hub");
                return true;
            }, air_item, 0, 2, 3, 1,
            LegacyColor.WHITE + "Прятки",
            LegacyColor.GRAY + "Прятки в блоках", "",
            LegacyColor.DARK_GREEN + LegacyColor.BOLD + "Онлайн: " + LegacyColor.GREEN + LegacyColor.BOLD + online);

            setOnlineWide(menu,0,2,online);

            online = Minigames.getMinigame("bedwars").getTotalOnline() + Bukkit.getWorld("bedwars_hub").getPlayerCount();

            menu.add((p) -> {
                MainPlugin.me.worlds.teleport(p, "bedwars_hub");
                return true;
            }, air_item, 3, 2, 3, 1,
            LegacyColor.RED + "Бедварс",
            LegacyColor.DARK_RED + "Бедварс хаб", "",
            LegacyColor.DARK_GREEN + LegacyColor.BOLD + "Онлайн: " + LegacyColor.GREEN + LegacyColor.BOLD + online);

            setOnlineWide(menu,3,2,online);

            online = Minigames.getMinigame("tntrun").getTotalOnline() + Bukkit.getWorld("tntrun_hub").getPlayerCount();

            menu.add((p) -> {
                MainPlugin.me.worlds.teleport(p, "tntrun_hub");
                return true;
            }, air_item, 6, 2, 3, 1,
            LegacyColor.RED + "Тнтран", LegacyColor.DARK_RED + "Уютненько", "",
            LegacyColor.DARK_GREEN + LegacyColor.BOLD + "Онлайн: " + LegacyColor.GREEN + LegacyColor.BOLD + online);

            setOnlineWide(menu,6,2,online);

            online = Minigames.getMinigame("colorbattle").getTotalOnline() + Bukkit.getWorld("colorbattle_hub").getPlayerCount();

            menu.add((p) -> {
                        MainPlugin.me.worlds.teleport(p, "colorbattle_hub");
                        return true;
                    }, air_item, 0, 3, 3, 1,
                    LegacyColor.RED + "Колорбаттл", LegacyColor.DARK_RED + "АКА блокпати",
                    LegacyColor.DARK_RED + "Не упади!","",
                    LegacyColor.DARK_GREEN + LegacyColor.BOLD + "Онлайн: " + LegacyColor.GREEN + LegacyColor.BOLD + online);

            setOnlineWide(menu,0,3,online);

            online = Minigames.getMinigame("landio").getTotalOnline();

            menu.add((p) -> {
                MainPlugin.me.worlds.teleport(p, "landio");
                return true;
            }, air_item, 3, 3, 3, 1,
            LegacyColor.LIGHT_PURPLE + "Ланд.ио",
            LegacyColor.DARK_PURPLE + "Чилловая игра",
            LegacyColor.DARK_PURPLE + "Похожа на paper.io", "",
            LegacyColor.DARK_GREEN + LegacyColor.BOLD + "Онлайн: " + LegacyColor.GREEN + LegacyColor.BOLD + online);

            setOnlineWide(menu,3,3,online);

            online = Minigames.getMinigame("randomrush").getTotalOnline() + Bukkit.getWorld("randomrush_hub").getPlayerCount();

            menu.add((p) -> {
                MainPlugin.me.worlds.teleport(p, "randomrush_hub");
                return true;
            }, air_item, 6, 3, 3, 1,
            LegacyColor.RED + "Рандомраш",
                    LegacyColor.DARK_RED + "Каждые 15 сек вы получаете рандомный предмет",
                    LegacyColor.DARK_RED + "Цель игры: скинуть всех в бездну","",
            LegacyColor.DARK_GREEN + LegacyColor.BOLD + "Онлайн: " + LegacyColor.GREEN + LegacyColor.BOLD + online);

            setOnlineWide(menu,6,3,online);

//            online = 0;
//            for (Worlds.world w : MainPlugin.me.w.getSection("vip").getWorlds())
//                online += w.getWorld().getPlayerCount();
//
//            menu.add((p) -> false, new ItemStack(Material.END_CRYSTAL), 4, 1,
//                    c.aqua + "Приватка", c.blue + "Приватное выживание",
//                    c.blue + "Закрыта! Ждем 5 сезон.", "",
//                    c.dark_green + c.bold + "Онлайн: " + c.green + c.bold + online);
//
//            online = 0;
//            for (Worlds.world w : MainPlugin.me.w.getSection("trash").getWorlds())
//                online += w.getWorld().getPlayerCount();
//
//            menu.add((p) -> {
//                        MainPlugin.me.w.teleport(p, "trash");
//                        return true;
//                    }, new ItemStack(Material.LAVA_BUCKET), 5, 1,
//                    c.gold + "Анархия", c.yellow + "Разрешен иксрей", "",
//                    c.dark_green + c.bold + "Онлайн: " + c.green + c.bold + online);

            menu.open(player, false);
        }
    }

    public void genMainMenu(Player player) {
        Minigame m = Minigames.getMinigame(player);
        if (m != null) {
            m.sendMenu(player);
        } else {
            WorldSection s = MainPlugin.me.worlds.getSection(player.getWorld().getName());
            if (s.getName().equals("survival")) {
                genSurvivalMainMenu(player);
            } else if (s.getName().equals("default")) {
                genHubMainMenu(player);
            } else if (s.getName().equals("subhub")) {
                String w = player.getWorld().getName();
                if (w.equals("skywars_hub")) {
                    genSkywarsHubMainMenu(player);
                } else if (w.equals("tntrun_hub")) {
                    genTNTRunHubMainMenu(player);
                } else if (w.equals("bedwars_hub")) {
                    genBedwarsHubMainMenu(player);
                } else if (w.equals("tournament")) {
                    genDefaultHubMainMenu(player);
                } else if (w.equals("capybara_hub")) {
                    genDefaultHubMainMenu(player);
                } else if (w.equals("duels_hub")) {
                    genDuelsHubMainMenu(player);
                } else if (w.equals("hidenseek_hub")) {
                    genHideNSeekHubMainMenu(player);
                } else if (w.equals("colorbattle_hub")) {
                    genColorbattleHubMainMenu(player);
                } else if (w.equals("arcade_hub")) {
                    genArcadeHubMainMenu(player);
                } else if (w.equals("randomrush_hub")) {
                    genRandomrushHubMainMenu(player);
                }
            } else if (s.getName().equals("vip_survival") ||
                    s.getName().equals("denlix_survival") ||
                    s.getName().equals("trash_survival")) {
                genVipMainMenu(player);
            } else {
                genDefaultHubMainMenu(player);
            }
        }
    }

    @EventHandler
    public void onWorldTP(WorldTeleportEvent e) {
        setMenu(e.getPlayer());
    }

    @EventHandler
    public void onItemDrop(PlayerDropItemEvent e) {
        if (isMenuItem(e.getItemDrop().getItemStack())) e.setCancelled(true);
    }

    @EventHandler
    public void onItemMove(InventoryDragEvent e) {
        if (isMenuItem(e.getOldCursor())) e.setCancelled(true);
    }

    @EventHandler
    public void onItemClick(InventoryClickEvent e) {
        if (isMenuItem(e.getCurrentItem())) {
            e.getClickedInventory().addItem(e.getWhoClicked().getItemOnCursor());
            e.setCurrentItem(null);
            e.getWhoClicked().setItemOnCursor(null);
            e.getView().close();
            genMainMenu((Player)e.getWhoClicked());
            e.setCancelled(true);
            ((Player) e.getWhoClicked()).updateInventory();
            setMenu((Player) e.getWhoClicked());
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        if (isMenuItem(e.getItem())) {
            if (e.getAction().isRightClick()) {
                genMainMenu((Player)e.getPlayer());
                e.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent e) {
        for (int i = 0; i < e.getDrops().size(); i++) {
            if (isMenuItem(e.getDrops().get(i))) {
                e.getDrops().remove(i);
                break;
            }
        }
    }

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent e) {
        setMenu(e.getPlayer());
    }
}
