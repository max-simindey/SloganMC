package ru.themixray.mainplugin.minigames.capybara;

public class InfoCapybaraSkin {
    private String name;
    private int price;
    private String cit;

    public InfoCapybaraSkin(String name, int price, String cit) {
        this.name = name;
        this.price = price;
        this.cit = cit;
    }

    public String getCIT() {
        return cit;
    }

    public String getName() {
        return name;
    }

    public int getPrice() {
        return price;
    }
}
