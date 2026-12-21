package ru.themixray.mainplugin.listeners;

import com.neovisionaries.ws.client.WebSocketFactory;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.OnlineStatus;
import net.dv8tion.jda.api.entities.Activity;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.Webhook;
import net.dv8tion.jda.api.entities.channel.Channel;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.events.session.ReadyEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.requests.GatewayIntent;
import net.dv8tion.jda.api.utils.cache.CacheFlag;
import net.dv8tion.jda.api.utils.messages.MessageCreateData;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.TextDecoration;
import okhttp3.*;
import org.apache.logging.log4j.core.tools.picocli.CommandLine;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.auth.PlayerLoginPassedEvent;
import ru.themixray.mainplugin.event.PlayerChatEvent;
import ru.themixray.mainplugin.event.WorldTeleportEvent;
import ru.themixray.mainplugin.site.MainSite;
import ru.themixray.mainplugin.util.AdventureColor;
import ru.themixray.mainplugin.util.CustomTextures;
import ru.themixray.mainplugin.util.LegacyColor;

import javax.imageio.ImageIO;
import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLSession;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.URL;
import java.util.*;

import static ru.themixray.mainplugin.MainPlugin.remove_invalid_chars;
import static ru.themixray.mainplugin.listeners.AntimatListener.removeMats;

public class BridgeListener extends ListenerAdapter implements Listener {
    private JavaPlugin plugin;

    private final long channel_id;
    private final long guild_id;
    private final OkHttpClient httpClient;
    private final JDA bot;
    private final World hub;

    private TextChannel channel;
    private Webhook webhook;

    public BridgeListener(JavaPlugin plugin) {
        this.plugin = plugin;

        hub = Bukkit.getWorld("hub");

        channel_id = plugin.getConfig().getLong("discord-channel-id");
        guild_id = plugin.getConfig().getLong("discord-guild-id");

        httpClient = new OkHttpClient.Builder()
            .proxy(new Proxy(
                Proxy.Type.HTTP,
                new InetSocketAddress("127.0.0.1", 8080)
            ))
            .dns(Dns.SYSTEM)
            .build();

        WebSocketFactory factory = new WebSocketFactory();
        factory.getProxySettings()
                .setHost("127.0.0.1")
                .setPort(8080);

        JDABuilder builder = JDABuilder.createDefault(plugin.getConfig().getString("discord-key"));
        builder.setWebsocketFactory(factory);
        builder.disableCache(CacheFlag.VOICE_STATE, CacheFlag.STICKER);
        builder.setHttpClient(httpClient);
        builder.setEnabledIntents(Arrays.asList(GatewayIntent.values()));
        builder.setStatus(OnlineStatus.OFFLINE);

        bot = builder.build();
        bot.addEventListener(this);

        MainPlugin.me.onDisable.add(bot::shutdownNow);

        new BukkitRunnable() {
            public int last_online = 0;

            public void run() {
                int online = MainPlugin.me.getOnline(null);

                if (online != last_online) {
                    channel.getManager().setName("онлайн-"+online).complete();
                    last_online = online;
                }
            }
        }.runTaskTimer(plugin,20*60*5,20*60*5);

        plugin.getServer().getPluginManager().registerEvents(this,plugin);
    }

    public void sendFromDiscord(String author, String text) {
        if (text.isEmpty()) return;
        String text2 = text.substring(0, Math.min(256, text.length()))
                .replace("\n","")
                .replace("§","");
        new BukkitRunnable() {
            public void run() {
                Component message = Component.text(CustomTextures.me.getCustomChar("roles/discord"))
                        .appendSpace()
                        .append(Component.text(author))
                        .append(Component.text(" > ").color(AdventureColor.GRAY));
                for (Player player : hub.getPlayers()) {
                    Component comp;
                    if (!MainPlugin.me.player.getPlayer(player).getMatsView()) {
                        String rem = removeMats(text2);
                        comp = message.append(remove_invalid_chars(Component.text(Objects.requireNonNullElse(rem, text2))));
                    } else {
                        comp = message.append(remove_invalid_chars(Component.text(text2)));
                    }
                    player.sendMessage(comp.clickEvent(ClickEvent.openUrl("https://sloganmc.ru/discord"))
                            .hoverEvent(HoverEvent.showText(Component.text("Нажмите чтобы перейти в дискорд сервер")
                                    .color(AdventureColor.GOLD)
                                    .decorate(TextDecoration.UNDERLINED))));
                }
            }
        }.runTaskLater(plugin, 1);
    }

    @Override
    public void onReady(ReadyEvent event) {
        channel = bot.getTextChannelById(channel_id);
        assert channel != null;
        webhook = channel.retrieveWebhooks().complete().getFirst();
    }

    private void sendWebhook(String author, String message, @Nullable BufferedImage avatar) throws IOException {
        var send = webhook.sendMessage(message.replace("@","\\@")).setUsername(author);
        if (avatar != null) {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(avatar, "png", baos);
            byte[] bytes = baos.toByteArray();
            String path = "/api/avatars/" + UUID.nameUUIDFromBytes(author.getBytes()) + ".png";
            MainSite.temp_files.put(path, bytes);
            send = send.setAvatarUrl("https://" + MainPlugin.ip + path);
        } else {
            send = send.setAvatarUrl("https://" + MainPlugin.ip + "/other/steve.png");
        }
        send = send.setAllowedMentions(new ArrayList<>());
        send.submit();
    }

    public void sendFromServer(Player player, String text) throws IOException {
        URL url = player.getPlayerProfile().getTextures().getSkin();

        if (url != null) {
            Request request = new Request.Builder()
                    .url(url)
                    .build();

            Call call = httpClient.newCall(request);
            call.enqueue(new Callback() {
                @Override
                public void onResponse(@NotNull Call call, @NotNull Response response) throws IOException {
                    assert response.body() != null;

                    BufferedImage image = ImageIO.read(response.body().byteStream());
                    BufferedImage overlay = image.getSubimage(40, 8, 8, 8);
                    image = image.getSubimage(8, 8, 8, 8);

                    BufferedImage scaledImage = new BufferedImage(256, 256, image.getType());

                    Graphics2D g = scaledImage.createGraphics();
                    g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
                    g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_SPEED);
                    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
                    g.drawImage(image, 0, 0, 256, 256, null);
                    g.drawImage(overlay, 0, 0, 256, 256, null);
                    g.dispose();

                    sendWebhook(player.getName(), text, scaledImage);
                }

                @Override
                public void onFailure(@NotNull Call call, @NotNull IOException e) {
                    System.out.println("bad env bridge");
                }
            });

            return;
        }

        sendWebhook(player.getName(), text, null);
    }

    @Override
    public void onMessageReceived(MessageReceivedEvent event) {
        if (!event.getAuthor().isBot()) {
            Message message = event.getMessage();

            if (message.getGuild().getIdLong() == guild_id) {
                if (message.getChannel().getIdLong() == channel_id) {
                    sendFromDiscord(message.getMember().getEffectiveName(), message.getContentDisplay());
                }
            }
        }
    }

    @EventHandler
    public void onChat(PlayerChatEvent event) {
        World world = event.getPlayer().getWorld();

        if (world != null && world.getName().equals("hub")) {
            try {
                sendFromServer(event.getPlayer(), event.getRawMessage().replace("-#", ""));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    @EventHandler
    public void onJoin(PlayerLoginPassedEvent event) {
        try {
            sendFromServer(event.getPlayer(), "> Зашел на сервер");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        try {
            sendFromServer(event.getPlayer(), "> Вышел с сервера");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @EventHandler
    public void onWorldTp(WorldTeleportEvent event) {
        String world_from = null;
        String world_to = null;

        try { world_from = event.getFrom().getWorldName(); } catch (NullPointerException ignored) {}
        try { world_to = event.getTo().getWorldName(); } catch (NullPointerException ignored) {}

        if (MainPlugin.me.auth.isLogged(event.getPlayer())) {
            if (Objects.equals(world_from, "hub") && !Objects.equals(world_to, "login") && !Objects.equals(world_to, "hub")) {
                try {
                    sendFromServer(event.getPlayer(), "> Вышел из хаба");
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
            if (Objects.equals(world_to, "hub") && !Objects.equals(world_from, "login") && !Objects.equals(world_from, "hub")) {
                try {
                    sendFromServer(event.getPlayer(), "> Зашел в хаб");
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        }
    }
}
