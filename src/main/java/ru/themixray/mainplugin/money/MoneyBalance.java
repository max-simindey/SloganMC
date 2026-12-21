package ru.themixray.mainplugin.money;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.event.BalanceChangedEvent;
import ru.themixray.mainplugin.listeners.PlayerManager;
import ru.themixray.mainplugin.util.SomeUtil;
import ru.themixray.mainplugin.util.LegacyColor;

import static org.bukkit.Bukkit.getPlayer;
import static ru.themixray.mainplugin.util.Icons.money;
import static ru.themixray.mainplugin.util.SendLog.sendAlert;

public class MoneyBalance {
    private final MoneyManager moneyManager;
    public PlayerManager.PlayerField player;
    public int count;

    public MoneyBalance(MoneyManager moneyManager, PlayerManager.PlayerField player) {
        this.moneyManager = moneyManager;
        this.player = player;
        this.count = player.getBalance();
    }

    public boolean plus(int count) {
        if (moneyManager.getBank() - count < 0) {
            return false;
        }
        if (moneyManager.bank - count < 0) {
            return false;
        }
        moneyManager.bankMinus(count);
        this.set(this.count + count);
        Player p = getPlayer(player.getName());
        if (p != null && count != 0) {
            SomeUtil.sendActionBar(p, LegacyColor.GREEN + "+" + count + money(p));
            sendAlert(p, "Вы получили " + LegacyColor.GOLD + LegacyColor.BOLD + count + money(p));
        }
        return true;
    }

    public boolean minus(int count) {
        if (this.count - count < 0) {
            return false;
        }
        moneyManager.bankPlus(count);
        this.set(this.count - count);
        Player p = getPlayer(player.getName());
        if (p != null && count != 0) {
            SomeUtil.sendActionBar(p, LegacyColor.RED + "-" + count + money(p));
            sendAlert(p, "Вы потеряли " + LegacyColor.GOLD + LegacyColor.BOLD + count + money(p));
        }
        return true;
    }

    public void set(int count) {
        int from = this.count;
        this.count = count;
        Player p = getPlayer(player.getName());
        if (p != null)
            new BukkitRunnable() {
                @Override
                public void run() {
                    MainPlugin.me.scoreboard.update(p);
                }
            }.runTask(MainPlugin.me);

        Bukkit.getPluginManager().callEvent(new BalanceChangedEvent(p, from, count));
        player.setBalance(this.count);
    }
}
