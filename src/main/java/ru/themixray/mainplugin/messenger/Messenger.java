package ru.themixray.mainplugin.messenger;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.event.PlayerRecvChatEvent;
import ru.themixray.mainplugin.listeners.PlayerManager;
import ru.themixray.mainplugin.util.LegacyColor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Messenger implements Listener {
    public Map<String,String> last;
    public JavaPlugin plugin;

    public Messenger(JavaPlugin plugin) {
        this.plugin = plugin;
        this.last = new HashMap<>();

        new MsgCommand(plugin,this);
        new ReplyCommand(plugin,this);
        new IgnoreCommand(plugin,this);

        Bukkit.getPluginManager()
            .registerEvents(this,plugin);
    }

    @EventHandler
    public void onRecv(PlayerRecvChatEvent e) {
        if (getIgnore(e.getPlayer().getName()).contains(
                (int) MainPlugin.me.player.getPlayer(e.getSender())
            .getID())) e.setCancelled(true);
    }

    public List<Integer> getIgnore(String player) {
        PlayerManager.PlayerField pf = MainPlugin.me.player.getPlayer(player);
        String hs = pf.getBlacklist();

        if (hs.equals("")) {
            return new ArrayList<>();
        } else if (hs.contains(",")) {
            List<Integer> l = new ArrayList<>();
            for (String s:hs.split(","))
                l.add(Integer.parseInt(s));
            return l;
        } else {
            List<Integer> l = new ArrayList<>();
            l.add(Integer.valueOf(hs));
            return l;
        }
    }

    public boolean addIgnore(Player player,
                          Player ignored) {
        PlayerManager.PlayerField pf = MainPlugin.me.player.getPlayer(player);
        PlayerManager.PlayerField fi = MainPlugin.me.player.getPlayer(ignored);
        int fid = (int) fi.getID();

        String hs = pf.getBlacklist();
        if (hs.equals("")) {
            pf.setBlacklist(String.valueOf(fid));
            return true;
        } else if (hs.contains(",")) {
            if (!List.of(hs.split(",")).contains(String.valueOf(fid))) {
                pf.setBlacklist(hs+","+fid);
                return true;
            } else {
                return false;
            }
        } else {
            if (!hs.equals(String.valueOf(fid))) {
                pf.setBlacklist(hs+","+fid);
                return true;
            } else {
                return false;
            }
        }
    }

    public boolean removeIgnore(Player player,
                                Player ignored) {
        PlayerManager.PlayerField pf = MainPlugin.me.player.getPlayer(player);
        PlayerManager.PlayerField fi = MainPlugin.me.player.getPlayer(ignored);
        Integer fid = (int) fi.getID();

        List<Integer> ig = getIgnore(player.getName());
        if (!ig.contains(fid)) return false;
        ig.remove((Object)fid);

        String hs = "";
        if (!ig.isEmpty()) {
            for (int i = 0; i < ig.size(); i++) {
                hs += ig.get(i);
                if (i != ig.size()-1)
                    hs += ",";
            }
        }
        pf.setBlacklist(hs);
        return true;
    }

    public void sendMessage(Player sender,
                            Player receiver,
                            String message) {
        if (getIgnore(receiver.getName()).contains((int) MainPlugin.me.player.getPlayer(sender).getID())) {
            sender.sendMessage(LegacyColor.BLUE +"[ЛС] "+ LegacyColor.GOLD +"[Вы → "+receiver.getName()+"]"+ LegacyColor.WHITE +" > "+ LegacyColor.RED +"Вы заблокированы этим игроком");
            return;
        } else if (getIgnore(sender.getName()).contains((int) MainPlugin.me.player.getPlayer(receiver).getID())) {
            sender.sendMessage(LegacyColor.BLUE +"[ЛС] "+ LegacyColor.GOLD +"[Вы → "+receiver.getName()+"]"+ LegacyColor.WHITE +" > "+ LegacyColor.RED +"Вы заблокировали этого игрока");
            return;
        }

        receiver.sendMessage(MainPlugin.me.look_for_emojis(
            Component.text(LegacyColor.BLUE +"[ЛС] "+ LegacyColor.GOLD +"["+sender.getName()+" → Вы]")
                .clickEvent(ClickEvent.suggestCommand("/msg "+sender.getName()+" "))
                .append(Component.text(LegacyColor.WHITE +" > "+message))));

        sender.sendMessage(MainPlugin.me.look_for_emojis(
            Component.text(LegacyColor.BLUE +"[ЛС] "+ LegacyColor.GOLD +"[Вы → "+receiver.getName()+"]")
                .clickEvent(ClickEvent.suggestCommand("/msg "+receiver.getName()+" "))
                .append(Component.text(LegacyColor.WHITE +" > "+message))));

        last.put(receiver.getName(),sender.getName());
    }

    public void replyMessage(Player sender,
                             String message) {
        Player receiver = Bukkit.getPlayer(last.get(sender.getName()));
        if (receiver != null) sendMessage(sender,receiver,message);
    }
}
