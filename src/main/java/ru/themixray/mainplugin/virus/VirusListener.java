package ru.themixray.mainplugin.virus;

import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

public class VirusListener implements Listener {
    private JavaPlugin plugin;

    public VirusListener(JavaPlugin plugin) {
        this.plugin = plugin;
        new VirusCommand(plugin,this);
        plugin.getServer().getPluginManager().registerEvents(this,plugin);
    }

//    // virus database
//
//    private boolean hasVirus(long player) {
//        try {
//            PreparedStatement st = MainPlugin.me.db.conn.prepareStatement(
//                    "SELECT id FROM virus WHERE id=?");
//            st.setLong(1,player);
//            ResultSet rs = st.executeQuery();
//            if (rs.next()) {
//                st.closeOnCompletion();
//                return true;
//            }
//            st.closeOnCompletion();
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//        return false;
//    }
//
//    private void insertVirus(long player,int virus_type) {
//        if (hasVirus(player)) return;
//        try {
//            String sql = "INSERT INTO virus (id,virus_type) VALUES (?,?)";
//            PreparedStatement st = MainPlugin.me.db.conn.prepareStatement(sql);
//            st.setLong(1, player);
//            st.setInt(2, virus_type);
//            st.executeUpdate();
//            st.closeOnCompletion();
//        } catch (SQLException exc) {
//            exc.printStackTrace();
//        }
//    }
//
//    private void removeVirus(long player) {
//        if (!hasVirus(player)) return;
//        try {
//            PreparedStatement st = MainPlugin.me.db.conn.prepareStatement(
//                    "DELETE FROM virus WHERE id=?");
//            st.setLong(1,player);
//            st.executeUpdate();
//            st.closeOnCompletion();
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//    }
//
//    private void changeVirus(long player,int virus_type) {
//        if (!hasVirus(player)) return;
//        try {
//            PreparedStatement st = MainPlugin.me.db.conn.prepareStatement(
//                    "UPDATE virus SET virus_type=? WHERE player=?");
//            st.setInt(1,virus_type);
//            st.setLong(2,player);
//            st.executeUpdate();
//            st.closeOnCompletion();
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//    }
//
//    private int getVirus(long player) {
//        if (!hasVirus(player)) return 0;
//        try {
//            PreparedStatement st = MainPlugin.me.db.conn.prepareStatement(
//                    "SELECT virus_type FROM virus WHERE id=?");
//            st.setLong(1,player);
//            ResultSet rs = st.executeQuery();
//            if (rs.next()) {
//                st.closeOnCompletion();
//                return rs.getInt("virus_type");
//            }
//            st.closeOnCompletion();
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//        return 0;
//    }
//
//    // virus database
//
//
//
//    public int getVirusType(String name) {
//        return getVirus(MainPlugin.me.players.getPlayer(name).getId());
//    }
//
//    public boolean hasVirus(Player p) {
//        return hasVirus(MainPlugin.me.players.getPlayer(p).getId());
//    }
//
//    public void giveVirus(Player p, int type) {
//        PlayerManager.PlayerField f = MainPlugin.me.players.getPlayer(p);
//        if (!hasVirus(p)) {
//            int new_type = type;
//            if (SomeUtil.randint(0,10) == 2) new_type++;
//            if (new_type > 3) new_type = 3;
//            insertVirus(f.getId(),new_type);
//            p.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 20 * 5 * (new_type + 1), 255));
//            p.addPotionEffect(new PotionEffect(PotionEffectType.CONFUSION, 20 * 5 * (new_type + 1), 255));
//            int finalNew_type = new_type;
//            new BukkitRunnable() {
//                public int ticks = 0;
//                public boolean get_infected = false;
//
//                public void run() {
//                    if (ticks >= 20 * (finalNew_type+1)) {
//                        cancel();
//                        return;
//                    }
//                    if (ticks >= 18 * (finalNew_type+1) && !get_infected) {
//                        get_infected = true;
//                        SomeUtil.sendActionBar(p, c.blue + "Вы заразились вирусом Бебрус " + List.of("A", "B", "C", "D").get(finalNew_type));
//                        p.getWorld().playSound(p.getLocation(), Sound.ENTITY_ZOMBIE_INFECT, 1, 1);
//                        try {
//                            MainPlugin.skinsRestorerAPI.setSkinName(p.getName(), List.of("Darkhonouille", "SeasickClown", "ch3cky", "Mr_Crunch").get(finalNew_type));
//                            MainPlugin.skinsRestorerAPI.applySkin(new PlayerWrapper(p));
//                        } catch (SkinRequestException e) {}
//                    }
//                    p.getWorld().playSound(p.getLocation(),Sound.AMBIENT_WARPED_FOREST_MOOD, 0.5F, 2);
//                    p.getWorld().spawnParticle(
//                            Particle.CAMPFIRE_COSY_SMOKE,
//                            p.getLocation().add(0, 1.2, 0),
//                            10, 0.5, 0.5, 0.5, 0);
//                    ticks++;
//                }
//            }.runTaskTimer(plugin, 0, 5);
//        }
//    }
//
//    public void removeVirus(Player p) {
//        PlayerManager.PlayerField f = MainPlugin.me.players.getPlayer(p);
//        if (hasVirus(p)) {
//            removeVirus(f.getId());
//            p.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS,20,255));
//            try {
//                MainPlugin.skinsRestorerAPI.getMojangUniqueId(p.getName());
//                MainPlugin.skinsRestorerAPI.setSkinName(p.getName(),p.getName());
//                MainPlugin.skinsRestorerAPI.applySkin(new PlayerWrapper(p));
//            } catch (SkinRequestException e) {
//                try {
//                    MainPlugin.skinsRestorerAPI.setSkinName(p.getName(),"Steve");
//                    MainPlugin.skinsRestorerAPI.applySkin(new PlayerWrapper(p));
//                } catch (SkinRequestException e1) {}
//            }
//            SomeUtil.sendActionBar(p,c.blue+"Вы вылечились от вируса");
//        }
//    }
//
//    @EventHandler
//    public void onDamage(EntityDamageByEntityEvent e) {
//        if (e.getEntity() instanceof Player) {
//            Player player = (Player)e.getEntity();
//            if (e.getDamager() instanceof Player) {
//                Player damager = (Player)e.getDamager();
//                if (hasVirus(damager) && !hasVirus(player)) {
//                    if (!player.getWorld().getName().equals("login"))
//                        giveVirus(player,getVirusType(damager.getName()));
//                } else if (hasVirus(player) && !hasVirus(damager)) {
//                    if (!damager.getWorld().getName().equals("login"))
//                        giveVirus(damager,getVirusType(player.getName()));
//                }
//            }
//        }
//    }
//
//    @EventHandler(priority=EventPriority.LOWEST)
//    public void onChat(PlayerChatEvent e) {
//        if (hasVirus(e.getPlayer())) {
//            int vtype = getVirusType(e.getPlayer().getName());
//            if (vtype == 0) {
//                String[] msg = e.getMessage().content().split(" ");
//                StringBuilder builder = new StringBuilder();
//                for (String m : msg) {
//                    builder.append(m.toLowerCase());
//                    if (m.length() > 3) {
//                        if (!m.endsWith("us") && !m.endsWith("ус") && !m.endsWith("юс")) {
//                            String last_letter = String.valueOf(m.toLowerCase().charAt(m.length() - 1));
//                            if ("уеыаоэяиюьй".contains(last_letter)) builder.deleteCharAt(builder.length() - 1);
//                            if ("qwertyuiopasdfghjklzxcvbnm".contains(last_letter)) {
//                                builder.append("us");
//                            } else if ("ьй".contains(last_letter)) {
//                                builder.append("юс");
//                            } else {
//                                builder.append("ус");
//                            }
//                        }
//                    }
//                    builder.append(" ");
//                }
//                e.setMessage(Component.text(builder.toString()));
//            } else if (vtype == 1) {
//                String[] msg = e.getMessage().content().split(" ");
//                StringBuilder builder = new StringBuilder();
//                for (String m : msg) {
//                    builder.append(m.toLowerCase());
//                    if (m.length() > 3) {
//                        if (!m.endsWith("us") && !m.endsWith("ус") && !m.endsWith("юс")) {
//                            String last_letter = String.valueOf(m.toLowerCase().charAt(m.length() - 1));
//                            if ("уеыаоэяиюьй".contains(last_letter)) builder.deleteCharAt(builder.length() - 1);
//                            if ("qwertyuiopasdfghjklzxcvbnm".contains(last_letter)) {
//                                builder.append("us");
//                            } else if ("ьй".contains(last_letter)) {
//                                builder.append("юс");
//                            } else {
//                                builder.append("ус");
//                            }
//                        }
//                    }
//                    builder.append(" ");
//                }
//                String m = builder.toString();
//                int[] indexes = SomeUtil.randints(
//                        SomeUtil.randint(0,m.length()/3),
//                        0,m.length()-1);
//                for (int i:indexes) {
//                    m = m.substring(0, i) + "-" + m.substring(i);
//                }
//                e.setMessage(Component.text(m));
//            } else if (vtype == 2) {
//                String[] msg = e.getMessage().content().split(" ");
//                int brb = SomeUtil.randint(0,msg.length*2);
//                StringBuilder builder = new StringBuilder();
//                int k = 0;
//                for (String m : msg) {
//                    if (k != brb) {
//                        builder.append(m.toLowerCase());
//                        if (m.length() > 3) {
//                            if (!m.endsWith("us") && !m.endsWith("ус") && !m.endsWith("юс")) {
//                                String last_letter = String.valueOf(m.toLowerCase().charAt(m.length() - 1));
//                                if ("уеыаоэяиюьй".contains(last_letter)) builder.deleteCharAt(builder.length() - 1);
//                                if ("qwertyuiopasdfghjklzxcvbnm".contains(last_letter)) {
//                                    builder.append("us");
//                                } else if ("ьй".contains(last_letter)) {
//                                    builder.append("юс");
//                                } else {
//                                    builder.append("ус");
//                                }
//                            }
//                        }
//                    } else {
//                        builder.append("БЕБРИУС");
//                    }
//                    builder.append(" ");
//                    k++;
//                }
//                String m = builder.toString();
//                int[] indexes = SomeUtil.randints(
//                        SomeUtil.randint(0,m.length()-1),
//                        0,m.length()-1,false);
//                for (int i:indexes) {
//                    m = m.substring(0, i) + "#" + m.substring(i+1);
//                }
//                e.setMessage(Component.text(m));
//            } else if (vtype == 3) {
//                String[] msg = e.getMessage().content().split(" ");
//                StringBuilder builder = new StringBuilder();
//                for (String m : msg) {
//                    builder.append("БЕБРИУС");
//                    builder.append(" ");
//                }
//                String m = builder.toString();
//                e.setMessage(Component.text(m));
//            }
//        }
//    }
//
//    @EventHandler
//    public void onAnvil(PrepareAnvilEvent e) {
//        String text = e.getInventory().getRenameText();
//        ItemStack item = e.getInventory().getFirstItem();
//        if (item != null && item.getType().equals(Material.POTION) &&
//                text != null && text.equals("БЕБРИУС")) {
//            PotionMeta meta = (PotionMeta) item.getItemMeta();
//            if (meta.getBasePotionData().getType().equals(PotionType.WATER)) {
//                ItemStack bottle = new ItemStack(Material.SPLASH_POTION, 1);
//                meta = (PotionMeta) bottle.getItemMeta();
//                meta.setBasePotionData(new PotionData(PotionType.WATER));
//                meta.setDisplayName("БЕБРИУС");
//                bottle.setItemMeta(meta);
//                e.setResult(bottle);
//            }
//        }
//    }
//
//    @EventHandler
//    public void onPotion(ProjectileHitEvent e) {
//        if (e.getEntity() instanceof ThrownPotion pot) {
//            if (pot.getItem().getItemMeta().getDisplayName().equals("БЕБРИУС")) {
//                Entity en = e.getHitEntity();
//                if (en instanceof Player) {
//                    if (en.getWorld().getName().equals("hub")) {
//                        removeVirus((Player) en);
//                    }
//                }
//            }
//        }
//    }
}
