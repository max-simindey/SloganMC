package ru.themixray.mainplugin.listeners;

import com.destroystokyo.paper.event.player.PlayerArmorChangeEvent;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.event.ClearCacheEvent;
import ru.themixray.mainplugin.minigames.landio.LandioMinigame;
import ru.themixray.mainplugin.util.*;
import ru.themixray.mainplugin.util.*;
import ru.themixray.mainplugin.event.WorldTeleportEvent;

import java.awt.Color;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import static ru.themixray.mainplugin.util.Icons.blins;

public class SGplusListener implements Listener {
    public JavaPlugin plugin;
    public SQLReader db;

    public List<element> elements;
    public List<String> particle_names;
    public Map<String, List<Object>> hat_options;
    public Map<String,Integer> particle_rainbow = new HashMap<>();

    public SGplusListener(JavaPlugin plugin) {
        this.plugin = plugin;
        plugin.getServer().getPluginManager().registerEvents(this,plugin);

        db = MainPlugin.me.database;

        elements = new ArrayList<>();

        particle_names = new ArrayList<>();
        particle_names.add("rainbow");
        particle_names.add("heart");
        particle_names.add("cloud");
        particle_names.add("fire");
        particle_names.add("portal");
        particle_names.add("emerald");
        particle_names.add("rain");
        particle_names.add("pink");

        hat_options = new HashMap<>();

        hat_options.put("new_year",List.of(LegacyColor.WHITE +"Новогодняя шляпа",5));
        hat_options.put("my_hat",List.of(LegacyColor.DARK_GRAY +"Высокая шляпа",15));
        hat_options.put("crown",List.of(LegacyColor.YELLOW +"Корона",12));
        hat_options.put("siga",List.of(LegacyColor.WHITE +"Сигарета",5));
        hat_options.put("winterphones",List.of(LegacyColor.AQUA +"Наушники",12));
        hat_options.put("sunglasses",List.of(LegacyColor.DARK_GRAY +"Темные очки",8));
        hat_options.put("small_hat",List.of(LegacyColor.WHITE +"Элегантная шляпа",10));
        hat_options.put("kitty",List.of(LegacyColor.fromHex("#faaaad")+"Кошачьи ушки",15));
        hat_options.put("kaska",List.of(LegacyColor.GOLD +"Каска",5));
        hat_options.put("hat_pan",List.of(LegacyColor.GRAY +"Кастрюля",8));
        hat_options.put("clown",List.of(LegacyColor.RED +"Парик клоуна",12));
        hat_options.put("blat",List.of(LegacyColor.fromHex("#aa2f00")+"Блатной",6));
        hat_options.put("anonimus",List.of(LegacyColor.WHITE +"Анонимус",15));
        hat_options.put("amogus_mask",List.of(LegacyColor.BLUE +"Амогус",10));
        hat_options.put("birthday",List.of(LegacyColor.RED +"С Днем Рождения!",1));
    }

    public org.bukkit.Color getColorFromHue(float hue) {
        Color c = Color.getHSBColor(hue/360,1,1);
        return org.bukkit.Color.fromRGB(c.getRed(),c.getGreen(),c.getBlue());
    }

    public void spawnParticles(Location loc, String player_name, String particle) {
        Location l = loc.clone();
        World w = l.getWorld();
        switch (particle) {
            case "rainbow" -> {
                int hue = particle_rainbow.getOrDefault(player_name,0);
                org.bukkit.Color color = getColorFromHue(hue);
                w.spawnParticle(Particle.DUST_COLOR_TRANSITION,l,10,0.1,0.1,0.1,
                        new Particle.DustTransition(color,getColorFromHue(hue+40),1));
                int[] ints = ThreadLocalRandom.current().ints(3,0,20).toArray();
                w.spawnParticle(Particle.NOTE,l.add(ints[0]/100f-0.1,ints[1]/100f-0.1,ints[2]/100f-0.1),
                        0,1-((hue+20)/360f-0.25),0,0);
//                for (int i = 0; i < 5; i++)
//                    w.spawnParticle(Particle.,l,
//                            0,color.getRed()/255f,color.getGreen()/255f,color.getBlue()/255f,1);
                particle_rainbow.put(player_name,hue+1);
            } case "cloud" -> {
                w.spawnParticle(Particle.CLOUD,l,10,0.2,0.1,0.2,0);
                w.spawnParticle(Particle.SNOWFLAKE,l,10,0.2,0.1,0.2,0);
                w.spawnParticle(Particle.FIREWORK,l,10,0.2,0.1,0.2,0);
            } case "pink" -> w.spawnParticle(Particle.CHERRY_LEAVES,l,10,0.2,0.1,0.2,0);
            case "fire" -> {
                w.spawnParticle(Particle.FLAME,l,10,0.2,0.1,0.2,0);
                w.spawnParticle(Particle.SMALL_FLAME,l,5,0.2,0.1,0.2,0);
                w.spawnParticle(Particle.LANDING_LAVA,l,20,0.2,0.1,0.2,1);
                w.spawnParticle(Particle.LAVA,l,1,0.2,0.1,0.2,1);
            } case "portal" -> {
                w.spawnParticle(Particle.REVERSE_PORTAL,l,20,0.2,0.1,0.2,0);
                w.spawnParticle(Particle.PORTAL,l.add(0,-0.2,0),20,0.2,0.1,0.2,0);
                w.spawnParticle(Particle.DRAGON_BREATH,l,20,0.2,0.1,0.2,0);
            } case "rain" -> {
                w.spawnParticle(Particle.FALLING_WATER,l.clone().add(0,2.5,0),20,0.25,0.2,0.25,0);
                w.spawnParticle(Particle.CLOUD,l.clone().add(0,2.5,0),10,0.2,0.1,0.2,0);
            } case "emerald" -> w.spawnParticle(Particle.COMPOSTER,l,15,0.25,0.1,0.25,0);
            case "heart" -> w.spawnParticle(Particle.HEART,l,5,0.1,0.1,0.1,0);
        }
    }

    public boolean canUsePlushki(World world) {
        return world.getName().endsWith("hub") ||
                world.getName().equals(MainPlugin.me.capybara.world.getName()) ||
                world.getName().equals(LandioMinigame.world.getName()) ||
                MainPlugin.me.colorbattle.getProcess(world) != null ||
                MainPlugin.me.tntrun.getProcess(world) != null;
    }

    @EventHandler
    public void onClear(ClearCacheEvent e) {
        elements.removeIf((n) -> !e.getPlayersName().contains(n.getPlayer()));
        MainPlugin.me.getLogger().info("Cleared sqplus cache!");
    }

    @EventHandler
    public void onArmor(PlayerArmorChangeEvent e) {
        Player p = e.getPlayer();
        if (e.getSlotType() == PlayerArmorChangeEvent.SlotType.HEAD) {
            String hat = MainPlugin.me.sgplus.getElement(p.getName()).getHatNow();
            if (canUsePlushki(p.getWorld()) &&
                    !hat.equals("") && Objects.equals(CustomTextures.me.getCustomModel(e.getOldItem()),hat)) {
                p.getInventory().setHelmet(e.getOldItem());
                clearHats(p);
                p.updateInventory();
            }
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        Player p = e.getPlayer();
        if (e.getAction().isRightClick()) {
            if (p.getInventory().getItemInMainHand().getType().name().toLowerCase().endsWith("helmet")) {
                if ((canUsePlushki(p.getWorld())) &&
                        isHat(p.getInventory().getHelmet())) {
                    e.setCancelled(true);
                    clearHats(p);
                    p.updateInventory();
                }
            }
        }
    }

    public void clearHats(Player p) {
        PlayerInventory inv = p.getInventory();
        for (int i = 0; i < inv.getSize(); i++) {
            if (isHat(inv.getItem(i)) && i != 39) {
                inv.setItem(i,null);
            }
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        if (canUsePlushki(e.getFrom().getWorld())) {
            if (e.getFrom().getWorld().getName().equals(e.getTo().getWorld().getName())) {
                if (e.getFrom().getX() != e.getTo().getX() ||
                        e.getFrom().getY() != e.getTo().getY() ||
                        e.getFrom().getZ() != e.getTo().getZ()) {
                    Location loc = e.getTo();
                    Player player = e.getPlayer();
                    
                    if (!player.getGameMode().equals(GameMode.SPECTATOR) &&
                            !MainPlugin.me.vanish.vanished.containsKey(player.getUniqueId())) {
                        String player_name = player.getName();
                        String particles = getElement(player_name).getParticle();

                        spawnParticles(loc, player_name, particles);
                    }
                }
            }
        }
    }

    @EventHandler
    public void onWorldTP(WorldTeleportEvent e) {
        if (e.getTo() != null &&
            canUsePlushki(e.getTo().getWorld())) {
            String h = getElement(e.getPlayer().getName()).getHatNow();
            if (!h.equals("")) {
                ItemStack item = CustomTextures.me.setCustomModel(new ItemStack(Material.RED_STAINED_GLASS), h);
                ItemMeta meta = item.getItemMeta();
                meta.setDisplayName((String) hat_options.get(h).get(0));
                item.setItemMeta(meta);
                e.getPlayer().getInventory().setHelmet(item);
            } else {
                if (isHat(e.getPlayer().getInventory().getHelmet())) {
                    e.getPlayer().getInventory().setHelmet(null);
                }
            }
        }
    }

    public void changeHat(Player p,String t) {
        changeHat(p,t,false);
    }

    public void changeHat(Player p,String t,boolean force) {
        if (!canUsePlushki(p.getWorld())) {
            SendLog.sendError(p,"Вы не можете надеть шляпу вне хаба!");
            return;
        }
        element e = getElement(p.getName());
        if (!e.getHatNow().equals(t)) {
            if (p.hasPermission("mainplugin.benefits") || e.getHats().contains(t) || force) {
                e.setHatNow(t);
                ItemStack item = CustomTextures.me.setCustomModel(new ItemStack(Material.RED_STAINED_GLASS), t);
                ItemMeta meta = item.getItemMeta();
                meta.setDisplayName((String) hat_options.get(t).get(0));
                item.setItemMeta(meta);
                ItemStack old_helmet = p.getInventory().getHelmet();
                if (old_helmet != null && !isHat(old_helmet)) SomeUtil.giveItem(p, old_helmet);
                p.getInventory().setHelmet(item);
                SomeUtil.sendActionBar(p, LegacyColor.GREEN + "Вы установили шляпу " + LegacyColor.BOLD + hat_options.get(t).get(0));
            } else {
                Integer cost = ((Integer) hat_options.get(t).get(1));
                PlayerManager.PlayerField f = MainPlugin.me.player.getPlayer(p);
                if (f.getBlins() >= cost) {
                    f.minusBlins(cost);
                    e.setHatNow(t);
                    List<String> hats = new ArrayList<>(e.getHats());
                    MainPlugin.me.getLogger().info( String.valueOf(hats));
                    hats.add(t);
                    e.setHats(hats);
                    ItemStack item = CustomTextures.me.setCustomModel(new ItemStack(Material.RED_STAINED_GLASS), t);
                    ItemMeta meta = item.getItemMeta();
                    meta.setDisplayName((String) hat_options.get(t).get(0));
                    item.setItemMeta(meta);
                    ItemStack old_helmet = p.getInventory().getHelmet();
                    if (old_helmet != null && !isHat(old_helmet)) SomeUtil.giveItem(p, old_helmet);
                    p.getInventory().setHelmet(item);
                    SomeUtil.sendActionBar(p, LegacyColor.GREEN + "Вы купили шляпу " + LegacyColor.BOLD + hat_options.get(t).get(0));
                } else {
                    SomeUtil.sendActionBar(p, LegacyColor.RED + "Эта шляпа стоит " + LegacyColor.GOLD + LegacyColor.BOLD + cost +blins(p));

                    MainPlugin.sendBlinsAD(p);
                    MainPlugin.sendSgplusAD(p, "Шляпы бесплатны для ");
                }
            }
        }
    }

    public void addHatForce(Player p,String t) {
        element e = getElement(p.getName());
        List<String> hats = new ArrayList<>(e.getHats());
        hats.add(t);
        e.setHats(hats);
    }

//    @EventHandler
//    public void onEntityClick(PlayerInteractAtEntityEvent e) {
//        if (e.getPlayer().getWorld().getName().equals("hub")) {
//            if (e.getRightClicked().getType().equals(EntityType.ARMOR_STAND)) {
//                ArmorStand armorStand = (ArmorStand) e.getRightClicked();
//                String c = getCit(armorStand.getEquipment().getHelmet());
//                if (hat_options.containsKey(c))
//                    changeHat(e.getPlayer(),c);
//                e.setCancelled(true);
//            }
//            if (e.getRightClicked().getType().equals(EntityType.ITEM_FRAME)) {
//                ItemFrame itemFrame = (ItemFrame) e.getRightClicked();
//                String c = getCit(itemFrame.getItem());
//                if (hat_options.containsKey(c))
//                    changeHat(e.getPlayer(),c);
//                e.setCancelled(true);
//            }
//        }
//    }

    public element getElement(String player) {
        for (element e:elements) {
            if (e.getPlayer().equals(player)) {
                return e;
            }
        }

        try {
            PreparedStatement st1 = db.conn.prepareStatement("SELECT id FROM sgplus WHERE player=?");
            st1.setString(1,player);
            ResultSet rsp = st1.executeQuery();
            if (rsp.next()) {
                element e = new element(rsp.getInt("id"));
                elements.add(e);
                return e;
            }
            st1.closeOnCompletion();

            String sql = "INSERT INTO sgplus (player,particle,hats,hat_now) VALUES (?,?,?,?)";
            PreparedStatement ps = db.conn.prepareStatement(sql, new String[] { "id" });
            ps.setString(1,player);
            ps.setString(2,"");
            ps.setString(3,"");
            ps.setString(4,"");

            if (ps.executeUpdate() > 0) {
                ResultSet generatedKeys = ps.getGeneratedKeys();
                if (generatedKeys.next()) {
                    int l = generatedKeys.getInt(1);
                    ps.closeOnCompletion();
                    element e = new element(l);
                    elements.add(e);
                    return e;
                }
            }
            ps.closeOnCompletion();
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public boolean isHat(ItemStack i) {
        if (i != null && i.getType().equals(Material.RED_STAINED_GLASS)) {
            String cit = CustomTextures.me.getCustomModel(i);
            return cit != null && hat_options.containsKey(cit);
        }
        return false;
    }

    public class element {
        public int id;

        public String player;
        public String particle;
        public String hat_now;
        public List<String> hats;

        public boolean player_loaded = false;
        public boolean particle_loaded = false;
        public boolean hat_now_loaded = false;
        public boolean hats_loaded = false;

        public element(int id) {
            this.id = id;
        }

        public void setParticle(String particle) {
            try {
                PreparedStatement st = db.conn.prepareStatement(
                    "UPDATE sgplus SET particle=? WHERE id=?");
                st.setString(1,particle);
                st.setLong(2,id);
                st.executeUpdate();
                st.closeOnCompletion();
            } catch (SQLException exc) {
                exc.printStackTrace();
            }
            this.particle = particle;
            this.particle_loaded = true;
        }

        public void setHatNow(String hat_now) {
            try {
                PreparedStatement st = db.conn.prepareStatement(
                        "UPDATE sgplus SET hat_now=? WHERE id=?");
                st.setString(1,hat_now);
                st.setLong(2,id);
                st.executeUpdate();
                st.closeOnCompletion();
            } catch (SQLException exc) {
                exc.printStackTrace();
            }
            this.hat_now = hat_now;
            this.hat_now_loaded = true;
        }

        public void setHats(List<String> hats) {
            try {
                PreparedStatement st = db.conn.prepareStatement(
                        "UPDATE sgplus SET hats=? WHERE id=?");
                st.setString(1,String.join(",",hats));
                st.setLong(2,id);
                st.executeUpdate();
                st.closeOnCompletion();
            } catch (SQLException exc) {
                exc.printStackTrace();
            }
            this.hats = hats;
            this.hats_loaded = true;
        }

        public List<String> getHats() {
            if (!hats_loaded)
                try {
                    PreparedStatement st = db.conn.prepareStatement("SELECT hats FROM sgplus WHERE id=?");
                    st.setLong(1,id);
                    ResultSet rs = st.executeQuery();
                    if (rs.next()) {
                        String s = rs.getString("hats");
                        if (s.equals("")) hats = new ArrayList<>();
                        else if (!s.contains(",")) hats = List.of(s);
                        else hats = List.of(s.split(","));
                        hats_loaded = true;
                    }
                    st.closeOnCompletion();
                } catch (SQLException exc) {
                    exc.printStackTrace();
                }
            return hats;
        }

        public String getHatNow() {
            if (!hat_now_loaded)
                try {
                    PreparedStatement st = db.conn.prepareStatement("SELECT hat_now FROM sgplus WHERE id=?");
                    st.setLong(1,id);
                    ResultSet rs = st.executeQuery();
                    if (rs.next()) {
                        hat_now = rs.getString("hat_now");
                        hat_now_loaded = true;
                    }
                    st.closeOnCompletion();
                } catch (SQLException exc) {
                    exc.printStackTrace();
                }
            return hat_now;
        }

        public String getParticle() {
            if (!particle_loaded)
                try {
                    PreparedStatement st = db.conn.prepareStatement("SELECT particle FROM sgplus WHERE id=?");
                    st.setLong(1,id);
                    ResultSet rs = st.executeQuery();
                    if (rs.next()) {
                        particle = rs.getString("particle");
                        particle_loaded = true;
                    }
                    st.closeOnCompletion();
                } catch (SQLException exc) {
                    exc.printStackTrace();
                }
            return particle;
        }

        public String getPlayer() {
            if (!player_loaded)
                try {
                    PreparedStatement st = db.conn.prepareStatement("SELECT player FROM sgplus WHERE id=?");
                    st.setLong(1,id);
                    ResultSet rs = st.executeQuery();
                    if (rs.next()) {
                        player = rs.getString("player");
                        player_loaded = true;
                    }
                    st.closeOnCompletion();
                } catch (SQLException exc) {
                    exc.printStackTrace();
                }
            return player;
        }
    }
}
