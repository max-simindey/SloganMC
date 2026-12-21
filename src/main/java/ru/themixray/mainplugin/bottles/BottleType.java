package ru.themixray.mainplugin.bottles;

import ru.themixray.mainplugin.util.LegacyColor;

public enum BottleType {
    RED(0, 0.2f, "red_bottle", LegacyColor.RED +"Красная бутылка", LegacyColor.BLUE + LegacyColor.UNDERLINE +"Редкая"),
    GREEN(1, 0.333f, "green_bottle", LegacyColor.GREEN +"Зеленая бутылка", LegacyColor.GRAY + LegacyColor.UNDERLINE +"Обычная"),
    BLUE(2, 5, "blue_bottle", LegacyColor.BLUE +"Синяя бутылка", LegacyColor.GOLD + LegacyColor.UNDERLINE +"Легендарная"),
    CAN(3, 1, "can_bottle", LegacyColor.BLUE +"Жестяная банка", LegacyColor.DARK_PURPLE + LegacyColor.UNDERLINE +"Эпическая");

    private final int id;
    private final float cost;
    private final String model;
    private final String item_name;
    private final String item_rarity;

    BottleType(int id,
               float cost,
               String model,
               String item_name,
               String item_rarity) {
        this.id = id;
        this.cost = cost;
        this.model = model;
        this.item_name = item_name;
        this.item_rarity = item_rarity;
    }

    public int getId() {
        return id;
    }

    public float getCost() {
        return cost;
    }

    public String getModel() {
        return model;
    }

    public String getItemName() {
        return item_name;
    }

    public String getItemRarity() {
        return item_rarity;
    }

    public static BottleType getByModel(String model) {
        for (BottleType type : values()) {
            if (type.getModel().equals(model)) {
                return type;
            }
        }
        return null;
    }

    public static BottleType getById(int id) {
        for (BottleType type : values()) {
            if (type.getId() == id) {
                return type;
            }
        }
        return null;
    }
}
