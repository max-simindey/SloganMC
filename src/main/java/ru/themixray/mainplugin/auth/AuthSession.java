package ru.themixray.mainplugin.auth;

import org.bukkit.entity.Player;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.listeners.PlayerManager;
import ru.themixray.mainplugin.privileges.Role;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;

public class AuthSession {
    private PlayerManager.PlayerField field;
    private Player player;
    private List<Object> afterLogin;

    private final AuthManager authManager;

    public AuthSession(AuthManager authManager, Player player) {
        this.authManager = authManager;
        this.field = MainPlugin.me.player.getPlayer(player);
        this.player = player;
    }

    public void takeAfterLogin() {
        afterLogin = List.of(player.isOp(), MainPlugin.me.roles.getRoles(player));

        player.setOp(false);
        MainPlugin.me.roles.setRoles(player, MainPlugin.me.roles.getRole("default"));
    }

    public void giveAfterLogin() {
        player.setOp((boolean) afterLogin.get(0));
        MainPlugin.me.roles.setRoles(player, (List<Role>) afterLogin.get(1));
    }

    public static String sha512(String str){
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-512");
            byte[] hashed = md.digest(str.getBytes(StandardCharsets.UTF_8));
            return new String(hashed);
        } catch (NoSuchAlgorithmException e) {
            return null;
        }
    }

    public String getHashedPassword() {
        return isRegistered() ? field.getPass() : null;
    }

    public boolean isRegistered() {
        return field.getPass() != null && !field.getPass().isEmpty();
    }

    public boolean login(String password) {
        return field.getPass().equals(sha512(password));
    }

    public void register(String password) {
        field.setPass(sha512(password));
    }

    public PlayerManager.PlayerField getPlayerField() {
        return field;
    }

    public Player getPlayer() {
        return player;
    }
}
