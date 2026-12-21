package ru.themixray.mainplugin.commands;

//import net.minecraft.network.protocol.game.PacketPlayOutEntityDestroy;
import org.bukkit.command.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDismountEvent;
import org.bukkit.event.entity.EntityMountEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scoreboard.Team;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.*;

import static ru.themixray.mainplugin.util.SendLog.sendSuccess;

public class MorphCommand implements CommandExecutor, TabCompleter, Listener {
    private JavaPlugin plugin;
    private Map<UUID, Entity> morphs;

    public MorphCommand(JavaPlugin plugin) {
        this.morphs = new HashMap<>();
        this.plugin = plugin;
        PluginCommand cmd = plugin.getCommand("morph");
        cmd.setTabCompleter(this); cmd.setExecutor(this);
        plugin.getServer().getPluginManager().registerEvents(this,plugin);
    }

    public List<String> onTabComplete(CommandSender sender,
                                      Command command,
                                      String alias,
                                      String[] args) {
        try {
            List<String> completers = new ArrayList<>();
            for (EntityType e:EntityType.values())
                if (e.isAlive() && e.isSpawnable())
                    completers.add(e.name().toLowerCase());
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
                if (args.length == 1) {
                    if (morphs.containsKey(player.getUniqueId()))
                        unmorph(player);
                    morph(player, EntityType.valueOf(args[0].toUpperCase()));
                    sendSuccess(sender, "Ты теперь моб");
                    return true;

                } else {
                    if (morphs.containsKey(player.getUniqueId())) {
                        unmorph(player);
                        sendSuccess(sender, "Ты теперь не моб");
                        return true;
                    }
                }
            }
        } catch (Exception e) {e.printStackTrace();}
        errorUsage.send(command,sender);
        return true;
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        if (morphs.containsKey(e.getPlayer().getUniqueId()))
            morphs.get(e.getPlayer().getUniqueId()).teleport(e.getTo());
    }

    @EventHandler
    public void onTeleport(PlayerTeleportEvent e) {
        if (morphs.containsKey(e.getPlayer().getUniqueId()))
            morphs.get(e.getPlayer().getUniqueId()).teleport(e.getTo());
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        if (morphs.containsKey(e.getEntity().getUniqueId())) unmorph(e.getEntity());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        if (morphs.containsKey(e.getPlayer().getUniqueId())) unmorph(e.getPlayer());
    }

    @EventHandler
    public void onMount(EntityMountEvent e) {
        if (e.getEntity() instanceof Player) {
            Player p = (Player) e.getEntity();
            if (morphs.containsKey(p.getUniqueId())) {
                e.getMount().addPassenger(morphs.get(p.getUniqueId()));
            }
        }
    }

    @EventHandler
    public void onDismount(EntityDismountEvent e) {
        if (e.getEntity() instanceof Player) {
            Player p = (Player) e.getEntity();
            if (morphs.containsKey(p.getUniqueId())) {
                e.getDismounted().removePassenger(morphs.get(p.getUniqueId()));
            }
        }
    }

    @EventHandler
    public void onInteractEntity(PlayerInteractAtEntityEvent e) {
        Entity c = e.getRightClicked();
        Player p = e.getPlayer();

        if (morphs.containsKey(p.getUniqueId())) {
            if (morphs.get(p.getUniqueId()).equals(c)) {
                e.setCancelled(true);
            }
        }
    }

    public void morph(Player p,EntityType e) {
        LivingEntity en = (LivingEntity) p.getWorld().spawnEntity(p.getLocation(),e);
        en.setAI(false);
        en.setGravity(false);
        en.setCollidable(false);
        en.setInvulnerable(true);
        en.setPersistent(true);
        morphs.put(p.getUniqueId(),en);
        p.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY,
                1000000,0,false,false,false));
        MainPlugin.me.teams.createTeam(p,"collide",(Team t) -> {
            t.setOption(Team.Option.COLLISION_RULE, Team.OptionStatus.NEVER);
        });
//        ((CraftPlayer)p).getHandle().b.sendPacket(
//                new PacketPlayOutEntityDestroy(en.getEntityId()));
    }

    public void unmorph(Player p) {
        morphs.get(p.getUniqueId()).remove();
        morphs.remove(p.getUniqueId());
        MainPlugin.me.teams.removeTeam(p);
        p.removePotionEffect(PotionEffectType.INVISIBILITY);
    }
}
