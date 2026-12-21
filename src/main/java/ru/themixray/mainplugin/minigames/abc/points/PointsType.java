package ru.themixray.mainplugin.minigames.abc.points;

public enum PointsType {
    BEDWARS("bedwars"),
    DUELS("duels"),
    LANDIO("landio"),
    TNTRUN("tntrun"),
    SKYWARS("skywars"),
    HIDENSEEK("hidenseek"),
    RANDOMRUSH("randomrush"),
    COLORBATTLE("colorbattle");

    public String name;

    PointsType(String name) {
        this.name = name;
    }
}
