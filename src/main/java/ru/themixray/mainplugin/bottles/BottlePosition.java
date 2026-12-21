package ru.themixray.mainplugin.bottles;

import org.bukkit.Location;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class BottlePosition {
    private final int id;
    private @Nullable UUID uuid;
    private Location loc;
    private BottleType type;

    public BottlePosition(int id,
                          @Nullable UUID uuid,
                          Location loc,
                          BottleType type) {
        this.id = id;
        this.uuid = uuid;
        this.loc = loc;
        this.type = type;
    }

    public void setType(BottleType type) {
        this.type = type;
    }

    public BottleType getType() {
        return type;
    }

    public int getId() {
        return id;
    }

    public void setLocation(Location loc) {
        this.loc = loc;
    }

    public Location getLocation() {
        return loc;
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public UUID getUuid() {
        return uuid;
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof BottlePosition pos && pos.getId() == getId();
    }
}
