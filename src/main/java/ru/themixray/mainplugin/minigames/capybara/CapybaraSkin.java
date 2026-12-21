package ru.themixray.mainplugin.minigames.capybara;

import org.bukkit.Material;
import org.bukkit.entity.ArmorStand;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import ru.themixray.mainplugin.util.CustomTextures;

public class CapybaraSkin {
    private final CapybaraMinigame capybaraMinigame;
    private String name;
    private int size;
    private InfoCapybaraSkin info;

    public CapybaraSkin(CapybaraMinigame capybaraMinigame, String name, int size) {
        this.capybaraMinigame = capybaraMinigame;
        this.name = name;
        this.size = size;
        findInfo();
    }

    private void findInfo() {
        for (InfoCapybaraSkin i : capybaraMinigame.skins) {
            if (i.getName().equals(getName())) {
                info = i;
                break;
            }
        }
    }

    public void setSize(int size) {
        this.size = size;
    }

    public void setName(String name) {
        this.name = name;
        findInfo();
    }

    public int getSize() {
        return size;
    }

    public String getName() {
        return name;
    }

    public InfoCapybaraSkin getInfo() {
        return info;
    }

    public String getCIT() {
        return info.getCIT() + getSize();
    }

    public void reloadSkin(ArmorStand a) {
        EntityEquipment eq = a.getEquipment();
        eq.setHelmet(CustomTextures.me.setCustomModel(new ItemStack(Material.RED_STAINED_GLASS), getCIT()));
    }
}
