package ru.themixray.mainplugin.regions;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.util.SomeUtil;
import ru.themixray.mainplugin.util.TableRow;
import ru.themixray.mainplugin.worlds.WorldSection;
import ru.themixray.mainplugin.util.LegacyColor;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.*;

import static org.bukkit.Bukkit.getServer;
import static ru.themixray.mainplugin.util.SendLog.sendSuccess;

public class RegionManager implements Listener {
    public List<Region> regions;
    public Map<Player,List<Location>> selection;
    public ItemStack select_item;

    public RegionManager() {
        regions = new ArrayList<>();

        try {
            Statement st = MainPlugin.me.database.conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT id FROM regions");
            while (rs.next()) regions.add(new Region(rs.getInt("id"),this));
            st.closeOnCompletion();
        } catch (SQLException e) {
            e.printStackTrace();
        }

        selection = new HashMap<>();

        select_item = SomeUtil.renameItem(new ItemStack(Material.STICK), LegacyColor.WHITE +"Выделитель области региона");

        new RulesListener(this);
        new RegionCommand(MainPlugin.me,this);

        getServer().getPluginManager().registerEvents(this, MainPlugin.me);
    }

    public static boolean isSurvival(World w) {
        WorldSection section = MainPlugin.me.worlds.getSection(w.getName());
        return section != null && section.getName().equals("survival");
    }

    public void giveSelectItem(Player p) {
        p.getInventory().removeItemAnySlot(select_item);
        SomeUtil.giveItem(p, select_item);
    }

    public boolean collidesRegions(List<Location> selection) {
        List<Integer> me = Region.getAxis(selection.get(0),selection.get(1));

        for (Region r : regions) {
            List<Integer> other = r.getAxis();
            if (Region.collides(me,other)) {
                return true;
            }
        }
        return false;
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent e) {
        if (e.getItemDrop().getItemStack().isSimilar(select_item)) {
            e.getItemDrop().remove();
        }
    }

    public void select(Player player, int pos_index, Location pos) {
        List<Location> select_now = selection.get(player);
        if (select_now == null) {
            select_now = new ArrayList<>();
            select_now.add(null);
            select_now.add(null);
        }

        if (!pos.equals(select_now.get(pos_index))) {
            select_now.set(pos_index, pos);

            selection.put(player, select_now);

            sendSuccess(player, "Вы установили " + (pos_index == 0 ? "первую" : "вторую") + " точку");
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        if (e.getClickedBlock() != null) {
            Location pos = e.getClickedBlock().getLocation();
            if (!isSurvival(pos.getWorld())) return;

            Player player = e.getPlayer();
            if (player.getInventory().getItemInMainHand().equals(select_item))
                select(player, e.getAction().isLeftClick() ? 0 : 1, pos);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        selection.remove(e.getPlayer());
    }

    public List<Location> getSelection(Player player) {
        if (!selection.containsKey(player)) return null;
        List<Location> select_now = selection.get(player);
        if (select_now.get(0) == null || select_now.get(1) == null ||
                !select_now.get(0).getWorld().equals(select_now.get(1).getWorld())) {
            return null;
        }
        return select_now;
    }

    public Region getRegion(Location pos) {
        for (Region r : regions)
            if (r.contains(pos))
                return r;
        return null;
    }

    public Region getRegion(String name) {
        for (Region r:regions)
            if (r.getName().equals(name))
                return r;
        return null;
    }

    public static final Rules DEFAULT_RULES = new Rules(
            true,
            false,
            false,
            false,
            false,
            false
    );

    public static List<String> deserializePlayers(String data) {
        return new ArrayList<>(Arrays.asList(data.split(",")));
    }

    public static String serializePlayers(List<String> players) {
        StringBuilder builder = new StringBuilder();
        int i = 0;
        for (String p : players) {
            builder.append(p);
            if (i != players.size()-1)
                builder.append(",");
            i++;
        }
        return builder.toString();
    }

    public Region createRegion(String name,
                               String creator,
                               List<Location> selection,
                               Rules rules) {
        Region reg = new Region(TableRow.insertRow("regions",
                List.of("name","world","pos_one","pos_two","rules","owners"), (s) -> {
            s.setString(1, name);
            s.setString(2, selection.get(0).getWorld().getName());
            s.setString(3, SomeUtil.serializeVector(selection.get(0).toVector()));
            s.setString(4, SomeUtil.serializeVector(selection.get(1).toVector()));
            s.setString(5, Rules.serialize(rules));
            s.setString(6, serializePlayers(List.of(creator)));
        }),this);
        regions.add(reg);
        return reg;
    }
}
