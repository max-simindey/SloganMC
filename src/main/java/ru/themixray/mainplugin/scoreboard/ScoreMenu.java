package ru.themixray.mainplugin.scoreboard;

import io.papermc.paper.scoreboard.numbers.NumberFormat;
import net.kyori.adventure.text.Component;
import org.bukkit.scoreboard.*;
import ru.themixray.mainplugin.util.CharWidths;
import ru.themixray.mainplugin.util.LegacyColor;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ScoreMenu {
    private String name;
    private List<String> scores = new ArrayList<>();
    private Scoreboard sb;
    private boolean center;
    private Objective obj = null;
    private boolean removed = false;

    public ScoreMenu(String name,
                     Scoreboard sb,
                     boolean center) {
        this.name = name;
        this.sb = sb;
        this.center = center;
    }

    public void set(String name) {
        scores.add(name);
    }

    public void remove() {
        for (Objective o : sb.getObjectives()) {
            if (Objects.equals(o.getName(), "score")) {
                o.unregister();
                break;
            }
        }
        removed = true;
    }

    public void open() {
        if (removed) return;
        remove();
        List<String> css = new ArrayList<>();
        if (center) {
            float max = CharWidths.getWidth(name);
            for (String s : scores) {
                float sl = CharWidths.getWidth(s);
                if (max < sl) max = sl;
            }
            for (String s : scores) {
                String n = CharWidths.centerStringRemoveRight(
                        s + LegacyColor.RESET, " ", (int) max, Integer.MAX_VALUE, 4);
                while (css.contains(n)) n += LegacyColor.RESET;
                css.add(n);
            }
        } else {
            for (String s : scores) {
                String n = s;
                while (css.contains(n)) n += LegacyColor.RESET;
                css.add(n);
            }
        }
        obj = sb.registerNewObjective("score", Criteria.DUMMY, Component.text(name));
        obj.setDisplaySlot(DisplaySlot.SIDEBAR);
        obj.numberFormat(NumberFormat.blank());
        Score score;
        for (int i = 0; i < css.size(); i++) {
            score = obj.getScore(css.get(i));
            score.setScore(css.size() - i);
        }
    }
}
