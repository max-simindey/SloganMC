package ru.themixray.mainplugin.listeners;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.inventory.*;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.util.ConfigReader;
import ru.themixray.mainplugin.util.SQLReader;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

public class HeadListener implements Listener {
    private JavaPlugin plugin;
    private ConfigReader conf;
    private FileConfiguration file;
    public SQLReader db;

    public HeadListener(JavaPlugin plugin) {
        this.plugin = plugin;
        Bukkit.getPluginManager().registerEvents(this,plugin);

        this.db = MainPlugin.me.database;
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent e) {
        if (e.getPlayer().getWorld().getName().endsWith("hub")) {
            Block b = e.getBlockPlaced();
            if (b.getType() == Material.PLAYER_HEAD ||
                b.getType() == Material.PLAYER_WALL_HEAD) {
                if (!e.getPlayer().isOp()) {
                    e.setBuild(false);
                    e.setCancelled(true);
                } else {
                    try {
                        PreparedStatement st = db.conn.prepareStatement("SELECT id FROM head WHERE x=? AND y=? AND z=? AND world=?");
                        st.setDouble(1,b.getX());
                        st.setDouble(2,b.getY());
                        st.setDouble(3,b.getZ());
                        st.setString(4,b.getWorld().getName());
                        ResultSet rsp = st.executeQuery();
                        if (rsp.next()) {
                            st.closeOnCompletion();
                            return;
                        }
                        st.closeOnCompletion();

                        String sql = "INSERT INTO head (x,y,z,world) VALUES (?,?,?,?)";
                        PreparedStatement ps = db.conn.prepareStatement(sql);
                        ps.setInt(1, b.getX());
                        ps.setInt(2, b.getY());
                        ps.setInt(3, b.getZ());
                        ps.setString(4, b.getWorld().getName());
                        ps.executeUpdate();
                        ps.closeOnCompletion();
                    } catch (SQLException exc) {
                        exc.printStackTrace();
                    }
                }
            }
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        Player p = e.getPlayer();
        if (p.getWorld().getName().endsWith("hub")) {
            if (!p.getGameMode().equals(GameMode.CREATIVE)) {
                Block b = e.getClickedBlock();
                if (b != null) {
                    if (b.getType() == Material.PLAYER_HEAD ||
                        b.getType() == Material.PLAYER_WALL_HEAD) {
                        Location l = b.getLocation();
                        try {
                            PreparedStatement st = db.conn.prepareStatement("SELECT id FROM head WHERE x=? AND y=? AND z=? AND world=?");
                            st.setDouble(1,b.getX());
                            st.setDouble(2,b.getY());
                            st.setDouble(3,b.getZ());
                            st.setString(4,b.getWorld().getName());
                            ResultSet rsp = st.executeQuery();
                            if (rsp.next()) {
                                int hid = rsp.getInt("id");
                                st.closeOnCompletion();

                                PlayerManager.PlayerField pf = MainPlugin.me.player.getPlayer(p);
                                String hs = pf.getHeads();
                                if (hs.equals("")) {
                                    pf.setHeads(String.valueOf(hid));
                                    MainPlugin.me.money.getBalance(p.getName()).plus(1);
                                    MainPlugin.me.scoreboard.update(p);
                                } else if (hs.contains(",")) {
                                    if (!List.of(hs.split(",")).contains(String.valueOf(hid))) {
                                        pf.setHeads(hs+","+hid);
                                        MainPlugin.me.money.getBalance(p.getName()).plus(1);
                                        MainPlugin.me.scoreboard.update(p);
                                    }
                                } else {
                                    if (!hs.equals(String.valueOf(hid))) {
                                        pf.setHeads(hs+","+hid);
                                        MainPlugin.me.money.getBalance(p.getName()).plus(1);
                                        MainPlugin.me.scoreboard.update(p);
                                    }
                                }
                            } else {
                                st.closeOnCompletion();
                            }
                        } catch (SQLException ex) {
                            ex.printStackTrace();
                        }
                    }
                }
            }
        }
    }

    public int getHeads(Player p) {
        String hs = MainPlugin.me.player.getPlayer(p).getHeads();
        if (hs.equals("")) {
            return 0;
        } else if (hs.contains(",")) {
            return hs.split(",").length;
        } else {
            return 1;
        }
    }

    @EventHandler
    public void onItemDrop(PlayerDropItemEvent e) {
        if (!e.isCancelled()) {
            if (MainPlugin.me.sgplus.isHat(e.getItemDrop().getItemStack())) {
                e.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent e) {
        if (!e.isCancelled()) {
            if (e.getSlotType() == InventoryType.SlotType.ARMOR) {
                if (e.getSlot() == 39) {
                    ItemStack wi = e.getCursor();
                    if (!MainPlugin.me.bottles.isBottle(wi)) {
                        if (!MainPlugin.me.sgplus.canUsePlushki(e.getWhoClicked().getWorld()) ||
                                MainPlugin.me.sgplus.getElement(e.getWhoClicked().getName()).getHatNow().equals("")) {
                            e.getWhoClicked().setItemOnCursor(e.getCurrentItem());
                            e.getWhoClicked().getInventory().setHelmet(wi);
                            e.setCancelled(true);
                        } else {
                            e.setCancelled(true);
                        }
                    }
                }
            }
        }
    }

    @EventHandler
    public void onItemMove(InventoryDragEvent e) {
        if (Objects.equals(e.getInventory(), e.getWhoClicked().getInventory())) {
            if (e.getInventorySlots().contains(39)) e.setCancelled(true);
        }
    }
}

