package ru.themixray.mainplugin.everyday;

import org.bukkit.*;
import org.bukkit.block.BlockFace;
import org.bukkit.craftbukkit.v1_21_R5.entity.CraftCreature;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.money.MoneyBalance;
import ru.themixray.mainplugin.util.CustomTextures;
import ru.themixray.mainplugin.util.SomeUtil;
import ru.themixray.mainplugin.util.LegacyColor;
import ru.themixray.mainplugin.util.menu.ButtonMenu;
import ru.themixray.mainplugin.event.WorldPreTeleportEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import static ru.themixray.mainplugin.util.Icons.money;

public class PetsManager implements Listener {
    private JavaPlugin plugin;
    private List<PetInfo> info;
    private List<LivingPet> pets;

    public PetsManager(JavaPlugin plugin) {
        this.plugin = plugin;

        info = new ArrayList<>();
        info.add(new PetInfo("pig_pet",
                LegacyColor.LIGHT_PURPLE +"Свинья",
//                (l,p) -> l.getWorld().spawn(
//                l,Pig.class,v -> {
//                    v.setBaby();
//                    v.setAgeLock(true);
//                    v.setTarget(p);
//                    v.setCollidable(false);
//                }),
                (l,p,f) -> {
                    Entity entity = l.getWorld().spawn(l, Pig.class,(g) -> {
                        Vector v = f.getDirection();
                        if (v.getY() == 1) v.setY(0);

                        BoundingBox bb = g.getBoundingBox();
                        Vector size = new Vector(bb.getWidthX(),bb.getHeight(),bb.getWidthZ());

                        Location loc = l.add(v.multiply(size));
                        if (loc.getBlock().getType().isAir()) {
                            g.teleport(loc);
                            g.setBaby();
                            g.setAgeLock(true);
                            g.setTarget(p);
                            g.setCollidable(false);
                        } else g.remove();
                    });
                    if (entity.isDead()) return null;
                    return entity;
                },
                (e,p)->{
                    if (e.getLocation().distance(p.getLocation()) > 2)
                        walkToLocation(p.getLocation(),1,e);
                }, LegacyColor.GRAY +"Редкость:",
                LegacyColor.UNDERLINE + LegacyColor.GRAY +" Обычная"));
        info.add(new PetInfo("creeper_pet",
                LegacyColor.GREEN +"Крипер",
                (l,p,f) -> {
                    Entity entity = l.getWorld().spawn(l, Creeper.class,(g) -> {
                        Vector v = f.getDirection();
                        if (v.getY() == 1) v.setY(0);

                        BoundingBox bb = g.getBoundingBox();
                        Vector size = new Vector(bb.getWidthX(),bb.getHeight(),bb.getWidthZ());

                        Location loc = l.add(v.multiply(size));
                        if (loc.getBlock().getType().isAir()) {
                            g.teleport(loc);
                            g.setTarget(p);
                            g.setExplosionRadius(0);
                            g.setCollidable(false);
                            g.setSilent(true);
                        } else g.remove();
                    });
                    if (entity.isDead()) return null;
                    return entity;
                },
                (e,p)->{
                    ((Creeper)e).setTarget(p);
                }, LegacyColor.GRAY +"Редкость:",
                LegacyColor.UNDERLINE + LegacyColor.DARK_PURPLE +" Эпическая"));
        info.add(new PetInfo("zombie_pet",
                LegacyColor.BLUE +"Зомби",
                (l,p,f) -> {
                    Entity entity = l.getWorld().spawn(l, Zombie.class,(g) -> {
                        Vector v = f.getDirection();
                        if (v.getY() == 1) v.setY(0);

                        BoundingBox bb = g.getBoundingBox();
                        Vector size = new Vector(bb.getWidthX(),bb.getHeight(),bb.getWidthZ());

                        Location loc = l.add(v.multiply(size));
                        if (loc.getBlock().getType().isAir()) {
                            g.teleport(loc);
                            g.setBaby();
                            g.setShouldBurnInDay(false);
                            g.setArmsRaised(true);
                            g.setTarget(p);
                            g.setCollidable(false);
                        } else g.remove();
                    });
                    if (entity.isDead()) return null;
                    return entity;
                },
                (e,p)->{
                    ((Zombie)e).setTarget(p);
                }, LegacyColor.GRAY +"Редкость:",
                LegacyColor.UNDERLINE + LegacyColor.BLUE +" Редкая"));
        info.add(new PetInfo("dog_pet",
                LegacyColor.WHITE +"Собака",
                (l,p,f) -> {
                    Entity entity = l.getWorld().spawn(l, Wolf.class,(g) -> {
                        Vector v = f.getDirection();
                        if (v.getY() == 1) v.setY(0);

                        BoundingBox bb = g.getBoundingBox();
                        Vector size = new Vector(bb.getWidthX(),bb.getHeight(),bb.getWidthZ());

                        Location loc = l.add(v.multiply(size));
                        if (loc.getBlock().getType().isAir()) {
                            g.teleport(loc);
                            g.setTamed(true);
                            g.setOwner(p);
                            g.setCollidable(false);
                        } else g.remove();
                    });
                    if (entity.isDead()) return null;
                    return entity;
                },(e,p)-> {}, LegacyColor.GRAY +"Редкость:",
                LegacyColor.UNDERLINE + LegacyColor.BLUE +" Редкая"));
        info.add(new PetInfo("cat_pet",
                LegacyColor.GRAY +"Кошка",
//                (l,p) -> l.getWorld().spawn(
//                l,Cat.class,v -> {
//                    v.setTamed(true);
//                    v.setOwner(p);
//                    v.setCollidable(false);
//                }),
                (l,p,f) -> {
                    Entity entity = l.getWorld().spawn(l, Cat.class,(g) -> {
                        Vector v = f.getDirection();
                        if (v.getY() == 1) v.setY(0);

                        BoundingBox bb = g.getBoundingBox();
                        Vector size = new Vector(bb.getWidthX(),bb.getHeight(),bb.getWidthZ());

                        Location loc = l.add(v.multiply(size));
                        if (loc.getBlock().getType().isAir()) {
                            g.teleport(loc);
                            g.setTamed(true);
                            g.setOwner(p);
                            g.setCollidable(false);
                        } else g.remove();
                    });
                    if (entity.isDead()) return null;
                    return entity;
                },
                (e,p)-> {}, LegacyColor.GRAY +"Редкость:",
                LegacyColor.UNDERLINE + LegacyColor.GRAY +" Обычная"));
        info.add(new PetInfo("parrot_pet",
                LegacyColor.RED +"Попугай",
                (l,p,f) -> {
                    Entity entity = l.getWorld().spawn(l, Parrot.class,(g) -> {
                        Vector v = f.getDirection();
                        if (v.getY() == 1) v.setY(0);

                        BoundingBox bb = g.getBoundingBox();
                        Vector size = new Vector(bb.getWidthX(),bb.getHeight(),bb.getWidthZ());

                        Location loc = l.add(v.multiply(size));
                        if (loc.getBlock().getType().isAir()) {
                            g.teleport(loc);
                            g.setTamed(true);
                            g.setOwner(p);
                            g.setCollidable(false);
                        } else g.remove();
                    });
                    if (entity.isDead()) return null;
                    return entity;
                },(e,p)-> {}, LegacyColor.GRAY +"Редкость:",
                LegacyColor.UNDERLINE + LegacyColor.DARK_PURPLE +" Эпическая"));

        pets = new ArrayList<>();

        MainPlugin.me.onDisable.add(()->{
            for (LivingPet i : new ArrayList<>(pets))
                removePet(i,i.player,false);
        });

        Bukkit.getServer().getPluginManager()
                .registerEvents(this,plugin);
    }

    public static void walkToLocation(Location location, float speed, Entity entity) {
        ((CraftCreature) entity).getHandle().getNavigation().moveTo(location.getX(), location.getY(), location.getZ(), speed);
    }

    public void genSellerMenu(Player player) {
        ButtonMenu menu = new ButtonMenu("Продавец "+ LegacyColor.GRAY +"петов",3,plugin);

        menu.add((p) -> {
            MoneyBalance b = MainPlugin.me.money.getBalance(p.getName());
            if (b.count >= 150) {
                b.minus(150);
                SomeUtil.giveItem(player, getItem("pig_pet"));
                return true;
            }
            return false;
        },getItem("pig_pet"),1,1,
        LegacyColor.LIGHT_PURPLE +"Свинья", LegacyColor.GOLD + LegacyColor.BOLD +"150"+money(player));

        menu.add((p) -> {
            MoneyBalance b = MainPlugin.me.money.getBalance(p.getName());
            if (b.count >= 150) {
                b.minus(150);
                SomeUtil.giveItem(player, getItem("creeper_pet"));
                return true;
            }
            return false;
        },getItem("creeper_pet"),2,1,
        LegacyColor.GREEN +"Крипер", LegacyColor.GOLD + LegacyColor.BOLD +"150"+money(player));

        menu.add((p) -> {
            MoneyBalance b = MainPlugin.me.money.getBalance(p.getName());
            if (b.count >= 150) {
                b.minus(150);
                SomeUtil.giveItem(player, getItem("zombie_pet"));
                return true;
            }
            return false;
        },getItem("zombie_pet"),3,1,
        LegacyColor.BLUE +"Зомби", LegacyColor.GOLD + LegacyColor.BOLD +"150"+money(player));

        menu.add((p) -> {
            MoneyBalance b = MainPlugin.me.money.getBalance(p.getName());
            if (b.count >= 150) {
                b.minus(150);
                SomeUtil.giveItem(player, getItem("dog_pet"));
                return true;
            }
            return false;
        },getItem("dog_pet"),4,1,
        LegacyColor.WHITE +"Собака", LegacyColor.GOLD + LegacyColor.BOLD +"150"+money(player));

        menu.add((p) -> {
            MoneyBalance b = MainPlugin.me.money.getBalance(p.getName());
            if (b.count >= 150) {
                b.minus(150);
                SomeUtil.giveItem(player, getItem("cat_pet"));
                return true;
            }
            return false;
        },getItem("cat_pet"),5,1,
        LegacyColor.GRAY +"Кошка", LegacyColor.GOLD + LegacyColor.BOLD +"150"+money(player));

        menu.add((p) -> {
            MoneyBalance b = MainPlugin.me.money.getBalance(p.getName());
            if (b.count >= 250) {
                b.minus(250);
                SomeUtil.giveItem(player, getItem("parrot_pet"));
                return true;
            }
            return false;
        },getItem("parrot_pet"),7,1,
        LegacyColor.RED +"Попугай", LegacyColor.GOLD + LegacyColor.BOLD +"250"+money(player));

        menu.open(player);
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent e) {
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        if (e.getAction() == Action.RIGHT_CLICK_BLOCK && e.getInteractionPoint() != null) {
            Player p = e.getPlayer();
            if (p.getWorld().getName().equals("hub")) {
                ItemStack item = p.getInventory().getItemInMainHand();
                if (item.getType().equals(Material.RED_STAINED_GLASS)) {
                    PetInfo i = getInfo(CustomTextures.me.getCustomModel(item));
                    if (i != null) {
                        e.setCancelled(true);
                        if (spawnPet(i, e.getInteractionPoint(), p, e.getBlockFace()) != null)
                            p.playSound(p.getLocation(), Sound.BLOCK_BEEHIVE_EXIT, 1, 1);
                    }
                }
            }
        }
    }

    @EventHandler
    public void onCreatureSpawn(CreatureSpawnEvent e) {
        if (e.getEntity() instanceof Parrot) {
            if (e.getSpawnReason().equals(CreatureSpawnEvent.SpawnReason.SHOULDER_ENTITY)) {
                Parrot p = (Parrot) e.getEntity();
                if (p.getWorld().getName().equals("hub")) {
                    for (LivingPet l:pets) {
                        if (l.player.getUniqueId().equals(p.getOwnerUniqueId())) {
                            l.entity = p;
                            return;
                        }
                    }
                }
            }
        }
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent e) {
        if (e.getDamager() instanceof Player) {
            Player p = (Player) e.getDamager();
            if (p.getWorld().getName().equals("hub")) {
                LivingPet i = getPet(e.getEntity());
                if (i != null && i.player.getName().equals(p.getName())) {
                    e.setCancelled(true);
                    new BukkitRunnable() {
                        public void run() {
                            removePet(i,p,false);
                        }
                    }.runTaskLater(plugin,1);
                    p.playSound(p.getLocation(),Sound.BLOCK_BEEHIVE_ENTER,1,1);
                }
            }
        }
    }

    @EventHandler
    public void onDeath(EntityDeathEvent e) {
        Entity entity = e.getEntity();
        if (entity.getWorld().getName().equals("hub")) {
            LivingPet i = getPet(entity);
            if (i != null) {
                removePet(i,i.player,true);
                e.setDeathSoundVolume(0);
                e.setDroppedExp(0);
                e.getDrops().clear();
                i.player.playSound(i.player.getLocation(),Sound.BLOCK_BEEHIVE_ENTER,1,1);
            }
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        Player p = e.getPlayer();
        if (p.getWorld().getName().equals("hub")) {
            for (LivingPet i : new ArrayList<>(pets)) {
                if (i.player.getName().equals(p.getName())) {
                    removePet(i,p,false);
                }
            }
        }
    }

    @EventHandler
    public void onWorldTP(WorldPreTeleportEvent e) {
        Player p = e.getPlayer();
        if (e.getFrom() != null && e.getFrom().getWorldName().equals("hub")) {
            for (LivingPet i : new ArrayList<>(pets)) {
                if (i.player.getName().equals(p.getName())) {
                    removePet(i, p,false);
                }
            }
        }
    }

    public LivingPet spawnPet(PetInfo i,Location l,Player p,BlockFace f) {
        Entity entity = i.spawner.spawn(l,p,f);
        if (entity == null) return null;
        ItemStack pet = getItem(i);
        PlayerInventory inv = p.getInventory();
        for (int j = 0; j < inv.getSize(); j++) {
            ItemStack item = inv.getItem(j);
            if (item != null && !item.getType().isAir()) {
                if (item.getType().equals(pet.getType()) &&
                        Objects.equals(item.getItemMeta().getItemModel(),
                                pet.getItemMeta().getItemModel())) {
                    item.setAmount(item.getAmount()-1);
                    inv.setItem(j,item);
                    break;
                }
            }
        }
        LivingPet lp = new LivingPet(i,entity,p,i.runnable);
        MainPlugin.me.ridingControl.vehicles.put(p,lp.entity);
        pets.add(lp);
        return lp;
    }

    public LivingPet spawnPet(String cit,Location l,Player p,BlockFace f) {
        return spawnPet(getInfo(cit),l,p,f);
    }

    public void removePet(LivingPet lp,Player p,boolean on_dead) {
        if (!lp.entity.isDead() || on_dead) {
            lp.task.cancel();
            lp.entity.remove();
            SomeUtil.giveItem(p, getItem(lp.pet));
            pets.remove(lp);
        }
    }

    public LivingPet getPet(UUID e) {
        for (LivingPet p:pets) {
            if (p.entity.getUniqueId().equals(e)) {
                return p;
            }
        }
        return null;
    }

    public LivingPet getPet(Entity e) {
        return getPet(e.getUniqueId());
    }

    public PetInfo getInfo(String cit) {
        for (PetInfo p:info) {
            if (p.cit.equals(cit)) {
                return p;
            }
        }
        return null;
    }

    public ItemStack getItem(PetInfo p) {
        ItemStack i = CustomTextures.me.setCustomModel(new ItemStack(Material.RED_STAINED_GLASS),p.cit);
        ItemMeta meta = i.getItemMeta();
        meta.setDisplayName(p.name);
        meta.setLore(List.of(p.lore));
        i.setItemMeta(meta);
        return i;
    }

    public ItemStack getItem(String cit) {
        return getItem(getInfo(cit));
    }

    public class LivingPet {
        public PetInfo pet;
        public Entity entity;
        public Player player;
        public BukkitTask task;

        public LivingPet(PetInfo pet,
                         Entity entity,
                         Player player,
                         PetRunnable task) {
            this.pet = pet;
            this.entity = entity;
            this.player = player;
            this.task = new BukkitRunnable() {
                public void run() {
                    task.run(entity,player);
                }
            }.runTaskTimer(plugin,60,60);
        }
    }

    public interface PetSpawner {
        Entity spawn(Location l, Player p, BlockFace f);
    }

    public interface PetRunnable {
        void run(Entity e, Player p);
    }

    public class PetInfo {
        public String cit;
        public String name;
        public String[] lore;
        public PetSpawner spawner;
        public PetRunnable runnable;

        public PetInfo(String cit,
                       String name,
                       PetSpawner spawner,
                       PetRunnable runnable,
                       String... lore) {
            this.cit = cit;
            this.lore = lore;
            this.name = name;
            this.spawner = spawner;
            this.runnable = runnable;
        }
    }
}
