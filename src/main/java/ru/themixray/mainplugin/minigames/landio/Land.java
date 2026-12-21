package ru.themixray.mainplugin.minigames.landio;

import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.minigames.abc.points.PointsType;
import ru.themixray.mainplugin.util.SomeUtil;
import ru.themixray.mainplugin.util.LegacyColor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Land {
    private final LandioMinigame landioMinigame;
    public Player player;
    public LandColor color;
    public boolean spectator;

    public List<LandBlock> drawing;
    public List<LandBlock> filling;

    public Land(LandioMinigame landioMinigame, Player p) {
        this.landioMinigame = landioMinigame;
        this.player = p;
        this.color = null;
        this.drawing = new ArrayList<>();
        this.filling = new ArrayList<>();
        landioMinigame.rsp.addPlayer(p);
        spectate();
    }

    private void spectate() {
        player.teleport(new Location(LandioMinigame.world, 0.5, LandioMinigame.default_y + 20, 0.5));
        player.removePotionEffect(PotionEffectType.JUMP_BOOST);
        player.getInventory().setItem(4, landioMinigame.spawn_item);
        player.getInventory().setHeldItemSlot(4);
        landioMinigame.setSpeed(player.getInventory(), player);
        spectator = true;
    }

    public void spawn() {
        spectator = false;

        color = null;
        List<LandColor> colors = new ArrayList<>(List.of(LandColor.values()));
        Collections.shuffle(colors);
        for (LandColor c : colors) {
            boolean has = false;
            for (Land l : landioMinigame.lands) {
                if (l.color == c) {
                    has = true;
                    break;
                }
            }
            if (!has) {
                color = c;
            }
        }
        if (color == null) {
            SomeUtil.sendActionBar(player, LegacyColor.RED + "Для тебя закончились цвета! =(");
            return;
        }

        int x = SomeUtil.randint(0, LandioMinigame.default_limit) - (LandioMinigame.default_limit / 2);
        int z = SomeUtil.randint(0, LandioMinigame.default_limit) - (LandioMinigame.default_limit / 2);

        filling.addAll(List.of(
                new LandBlock(x, z),
                new LandBlock(x + 1, z + 1),
                new LandBlock(x, z + 1),
                new LandBlock(x - 1, z + 1),
                new LandBlock(x + 1, z),
                new LandBlock(x + 1, z - 1),
                new LandBlock(x, z - 1),
                new LandBlock(x - 1, z - 1),
                new LandBlock(x - 1, z)));

        for (LandBlock l : filling)
            l.setType(color.filling);
        for (LandBlock l : drawing)
            l.setType(color.drawing);

        for (Land l : landioMinigame.lands)
            if (l != this && !l.spectator)
                l.cut(filling);

        player.teleport(new Location(LandioMinigame.world, x + 0.5, LandioMinigame.default_y + 1, z + 0.5));
        player.getInventory().setItem(4, null);
        player.addPotionEffect(new PotionEffect(
                PotionEffectType.JUMP_BOOST, 20 * 60, 250,
                false, false, false));

        for (Land l : landioMinigame.lands) MainPlugin.me.scoreboard.update(l.player);
    }

    public void kill(String reason, boolean message) {
        if (spectator) return;

        player.removePotionEffect(PotionEffectType.JUMP_BOOST);
        for (LandBlock b : drawing) b.setType(LandioMinigame.default_material);
        for (LandBlock b : filling) b.setType(LandioMinigame.default_material);
        filling.clear();
        drawing.clear();
        spectate();
        player.sendTitle(LegacyColor.RED + "Вы умерли!", LegacyColor.GOLD + reason, 10, 10, 5);

        if (message) {
            String msg = SomeUtil.randelem(List.of(
                    LegacyColor.DARK_RED + player.getName() + LegacyColor.RED + " умер",
                    LegacyColor.DARK_RED + player.getName() + LegacyColor.RED + " погиб в бою",
                    LegacyColor.DARK_RED + player.getName() + LegacyColor.RED + " сделал сальто",
                    LegacyColor.DARK_RED + player.getName() + LegacyColor.RED + " доказал что не терпила",
                    LegacyColor.DARK_RED + player.getName() + LegacyColor.RED + " в лепешку",
                    LegacyColor.DARK_RED + player.getName() + LegacyColor.RED + " не сохранил империю",
                    LegacyColor.DARK_RED + player.getName() + LegacyColor.RED + " умер как про",
                    LegacyColor.DARK_RED + player.getName() + LegacyColor.RED + " залагал",
                    LegacyColor.DARK_RED + player.getName() + LegacyColor.RED + " тепнулся на спавн",
                    LegacyColor.DARK_RED + player.getName() + LegacyColor.RED + " специально умер",
                    LegacyColor.DARK_RED + player.getName() + LegacyColor.RED + " зачем-то умер"));
            MainPlugin.me.sendPlayerDeath(player, Component.text(msg));
        }

        for (Land l : landioMinigame.lands) {
            MainPlugin.me.scoreboard.update(l.player);
        }
    }

    public void killBy(Land l) {
        if (spectator) return;

        MainPlugin.me.points.plusPoints(l.player, PointsType.LANDIO, 5);
        landioMinigame.setSpeed(l.player.getInventory(), l.player);
        player.removePotionEffect(PotionEffectType.JUMP_BOOST);
        l.filling.addAll(filling);
        for (LandBlock b : drawing) b.setType(LandioMinigame.default_material);
        for (LandBlock b : l.filling) b.setType(l.color.filling);
        filling.clear();
        drawing.clear();
        spectate();
        player.sendTitle(LegacyColor.RED + "Вы умерли!", LegacyColor.GOLD + "Тебя съел " + l.player.getName(), 10, 10, 5);
        for (Land b : landioMinigame.lands) {
            MainPlugin.me.scoreboard.update(b.player);
            b.player.sendMessage(LegacyColor.DARK_RED + l.player.getName() + LegacyColor.RED + " убил " + LegacyColor.DARK_RED + player.getName());
        }
    }

    public void remove() {
        for (LandBlock b : drawing) b.setType(LandioMinigame.default_material);
        for (LandBlock b : filling) b.setType(LandioMinigame.default_material);
        player.removePotionEffect(PotionEffectType.JUMP_BOOST);
        landioMinigame.rsp.removePlayer(player);
        landioMinigame.lands.remove(this);
        for (Land l : landioMinigame.lands) MainPlugin.me.scoreboard.update(l.player);
    }

    public void cut(List<LandBlock> blocks) {
        filling.removeIf(blocks::contains);
        if (filling.isEmpty())
            kill("Тебя съели", true);
    }

    public void draw(Location from, Location to) {
        Block from_b = from.getBlock();
        Material from_m = from_b.getType();

        Block to_b = to.getBlock();
        Material to_m = to_b.getType();

        for (Land l : landioMinigame.lands) {
            if (l != this && !l.spectator) {
                if (to_m.equals(l.color.drawing)) {
                    l.killBy(this);
                }
            }
        }

        if (!to_m.equals(color.filling) && !to_m.equals(color.drawing)) {
            to_b.setType(color.drawing);
            drawing.add(new LandBlock(to.getBlockX(), to.getBlockZ()));
            for (Land l : landioMinigame.lands) {
                if (l != this && !l.spectator) l.cut(drawing);
                MainPlugin.me.scoreboard.update(l.player);
            }
        } else if (from_m.equals(color.drawing)) {
            if (to_m.equals(color.drawing)) {
                kill("Врезался сам в себя", true);
            } else if (to_m.equals(color.filling)) {
                for (LandBlock l : drawing)
                    l.setType(color.drawing);

                List<LandBlock> drawing2 = new ArrayList<>(drawing);

                filling.addAll(drawing);
                drawing.clear();

                for (LandBlock l : filling)
                    l.setType(color.filling);

                List<Material> skip = new ArrayList<>();
                for (Land l : landioMinigame.lands) if (!l.spectator) skip.add(l.color.drawing);

                List<LandBlock> fig = null;
                List<List<LandBlock>> figures = FillAlgorithm.separateFigures(filling);
                for (List<LandBlock> l : figures) {
                    if (l.containsAll(drawing2)) {
                        fig = l;
                        break;
                    }
                }
                if (fig == null) fig = filling;

                while (true) {
                    FillAlgorithm a = new FillAlgorithm(color.filling, fig, drawing2, skip);
                    List<LandBlock> bl = a.fill();
                    if (bl == null) {
                        break;
                    } else {
                        filling.addAll(bl);
                    }
                }

                for (LandBlock l : filling)
                    l.setType(color.filling);

                for (Land l : landioMinigame.lands) {
                    if (l != this && !l.spectator) l.cut(filling);
                    MainPlugin.me.scoreboard.update(l.player);
                }
            }
        }
    }

    public int getPlace() {
        List<Land> sorted = new ArrayList<>(landioMinigame.lands);
        sorted.sort((v1, v2) -> v2.getPercent() - v1.getPercent());
        for (int i = 0; i < sorted.size(); i++) {
            Land l = sorted.get(i);
            if (l == this) return i + 1;
        }
        return 0;
    }

    public int getPercent() {
        if (spectator) return 0;
        return 100 - ((int) (((LandioMinigame.default_map_size - filling.size()) / (float) LandioMinigame.default_map_size) * 100));
    }
}
