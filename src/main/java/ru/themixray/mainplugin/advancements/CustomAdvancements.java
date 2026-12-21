package ru.themixray.mainplugin.advancements;

import net.roxeez.advancement.AdvancementManager;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.advancement.AdvancementProgress;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.util.SQLReader;

public class CustomAdvancements implements Listener {
    public JavaPlugin plugin;
    public RootAdvancement root;
    public AdvancementManager manager;
    public SQLReader db;

    public CustomAdvancements(JavaPlugin plugin) {
        this.plugin = plugin;

        manager = new AdvancementManager(plugin);

        manager.register(new RootAdvancement(this));
        manager.register(new EndDenlix3Advancement(this));

        manager.register(new TraderBuyAdvancement(this));
        manager.register(new GetEnchantAdvancement(this));
        manager.register(new CrystalCraftAdvancement(this));
        manager.register(new FirstNetheriteAdvancement(this));

        manager.register(new Get10LevelAdvancement(this));
        manager.register(new Damage1HPAdvancement(this));
        manager.register(new Death100TimesAdvancement(this));
        manager.register(new First100BalanceAdvancement(this));
        manager.register(new UseBrewingStandAdvancement(this));

        manager.register(new WaterDrop100BlocksAdvancement(this));
        manager.register(new LavaDropAdvancement(this));
        manager.register(new SlimeDropAdvancement(this));
        manager.register(new WebDropAdvancement(this));

        manager.createAll(true);

        Bukkit.getPluginManager().registerEvents(this,plugin);
    }

    public void grantAdvancement(Player p, String id) {
        AdvancementProgress progress = p.getAdvancementProgress(
            Bukkit.getAdvancement(new NamespacedKey(plugin,id)));
        if (!progress.isDone())
            for (String s:progress.getRemainingCriteria())
                progress.awardCriteria(s);
    }

    public void revokeAdvancement(Player p, String id) {
        AdvancementProgress progress = p.getAdvancementProgress(
                Bukkit.getAdvancement(new NamespacedKey(plugin,id)));
        if (progress.isDone())
            for (String s:progress.getAwardedCriteria())
                progress.revokeCriteria(s);
    }
}
