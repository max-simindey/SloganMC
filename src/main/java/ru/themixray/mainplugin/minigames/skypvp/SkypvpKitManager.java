package ru.themixray.mainplugin.minigames.skypvp;

import org.bukkit.configuration.MemorySection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import ru.themixray.mainplugin.util.KitManager;
import ru.themixray.mainplugin.util.LegacyColor;

import java.util.Map;

import static ru.themixray.mainplugin.util.SomeUtil.sendActionBar;

public class SkypvpKitManager extends KitManager {
    private final SkypvpMinigame skyPVPMinigame;

    public SkypvpKitManager(SkypvpMinigame skyPVPMinigame, MemorySection m, Map<String, ItemStack> custom_items) {
        super(m, custom_items);
        this.skyPVPMinigame = skyPVPMinigame;
    }

    public void setKit(Player p, Kit kit) {
        SkypvpPlayer sp = skyPVPMinigame.getPlayer(p.getName());
        if (!sp.isCooldown(kit.name) && sp.getTokens() >= kit.cost) {
            sendActionBar(p, LegacyColor.DARK_GREEN + "Вы купили кит " + LegacyColor.GREEN + kit.display_name);
            sp.minusTokens(kit.cost);
            kit.items.setToPlayer(p);
            sp.setCooldown(kit);
        } else {
            sendActionBar(p, LegacyColor.RED + "У вас не удалось купить кит");
        }
    }
}
