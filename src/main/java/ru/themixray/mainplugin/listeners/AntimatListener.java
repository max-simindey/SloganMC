package ru.themixray.mainplugin.listeners;

import net.kyori.adventure.text.Component;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.event.PlayerRecvChatEvent;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AntimatListener implements Listener {
    private JavaPlugin plugin;

    private static Pattern mats_regex = Pattern.compile("(?iu)\\b(([уyu]|[нзnz3][аa]|(хитро|не)?[вvwb][зz3]?[ыьъi]|[сsc][ьъ']|(и|[рpr][аa4])[зсzs]ъ?|([оo0][тбtb6]|[пp][оo0][дd9])[ьъ']?|(.\\B)+?[оаеиeo])?-?([еёe][бb6](?!о[рй])|и[пб][ае][тц]).*?|([нn][иеаaie]|([дпdp]|[вv][еe3][рpr][тt])[оo0]|[рpr][аa][зсzc3]|[з3z]?[аa]|с(ме)?|[оo0]([тt]|дно)?|апч)?-?[хxh][уuy]([яйиеёюuie]|ли(?!ган)).*?|([вvw][зы3z]|(три|два|четыре)жды|(н|[сc][уuy][кk])[аa])?-?[бb6][лl]([яy](?!(х|ш[кн]|мб)[ауеыио]).*?|[еэe][дтdt][ь']?)|([рp][аa][сзc3z]|[знzn][аa]|[соsc]|[вv][ыi]?|[пp]([еe][рpr][еe]|[рrp][оиioеe]|[оo0][дd])|и[зс]ъ?|[аоao][тt])?[пpn][иеёieu][зz3][дd9].*?|([зz3][аa])?[пp][иеieu][дd][аоеaoe]?[рrp](ну.*?|[оаoa][мm]|([аa][сcs])?([иiu]([лl][иiu])?[нщктлtlsn]ь?)?|([оo](ч[еиei])?|[аa][сcs])?[кk]([оo]й)?|[юu][гg])[ауеыauyei]?|[мm][аa][нnh][дd]([ауеыayueiи]([лl]([иi][сзc3щ])?[ауеыauyei])?|[оo][йi]|[аоao][вvwb][оo](ш|sh)[ь']?([e]?[кk][ауеayue])?|юк(ов|[ауи])?)|[мm][уuy][дd6]([яyаиоaiuo0].*?|[еe]?[нhn]([ьюия'uiya]|ей))|мля([тд]ь)?|лять|([нз]а|по)х|м[ао]л[ао]фь([яию]|[её]й))\\b", Pattern.UNICODE_CASE);
    private static Pattern dup_regex = Pattern.compile("(.)\\1+", Pattern.UNICODE_CASE);

    public AntimatListener(JavaPlugin plugin) {
        this.plugin = plugin;
        plugin.getServer().getPluginManager().registerEvents(this,plugin);
    }

    public static String removeMats(String content) {
        if (content.startsWith("!")) content = content.substring(1);
        content = dup_regex.matcher(content).replaceAll("$1");
        Matcher m = mats_regex.matcher(content);
        boolean matched = false;
        while (m.find()) {
            content = content.substring(0, m.start()) +
                    "#".repeat(m.end()-m.start())
                    + content.substring(m.end());
            if (!matched) matched = true;
        }
        if (!matched) return null;
        return content;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onChat(PlayerRecvChatEvent e) {
        if (!MainPlugin.me.player.getPlayer(e.getPlayer()).getMatsView()) {
            String rem = removeMats(e.getMessage().content());
            if (rem != null) e.setMessage(Component.text(rem));
        }
    }
}
