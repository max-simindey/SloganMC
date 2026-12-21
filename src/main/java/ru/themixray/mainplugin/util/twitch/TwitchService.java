package ru.themixray.mainplugin.util.twitch;

import com.github.philippheuer.credentialmanager.domain.OAuth2Credential;
import com.github.twitch4j.TwitchClient;
import com.github.twitch4j.TwitchClientBuilder;
import com.github.twitch4j.chat.TwitchChat;
import com.github.twitch4j.chat.events.channel.ChannelMessageEvent;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.net.http.HttpClient;

public class TwitchService {
    public final String token = "";
    public final String client_id = "";
    public final String client_secret = "";
    public final String channel = "meexreay";

    public HttpClient httpClient;
    public TwitchClient client;
    public TwitchChat chat;
    public JavaPlugin plugin;

    public TwitchService(JavaPlugin plugin) {
        this.plugin = plugin;

        httpClient = HttpClient.newBuilder().version(HttpClient.Version.HTTP_2).build();
        client = TwitchClientBuilder.builder()
                .withEnableChat(true)
                .withEnableHelix(true)
                .withChatAccount(new OAuth2Credential("twitch", token))
                .withClientId(client_id)
                .withClientSecret(client_secret)
                .withTimeout(10)
                .build();

        chat = client.getChat();
        if (chat.getChannels().contains(channel)) {
            chat.joinChannel(channel);
            chat.getEventManager().onEvent(ChannelMessageEvent.class, event -> {
                if (event.getChannel().getName().equals(channel)) {
                    try {
                        new BukkitRunnable() {
                            @Override
                            public void run() {
                                Bukkit.getPluginManager().callEvent(new TwitchChatEvent(event));
                            }
                        }.runTask(plugin);
                    } catch (IllegalStateException e) {}
                }
            });
        }

        // test
        /*createPool("тест",1800,List.of(
                PollChoice.builder().id("0").title("0").build(),
                PollChoice.builder().id("1").title("1").build(),
                PollChoice.builder().id("2").title("2").build()));*/
    }

    public void sendMessage(String msg) {
        if (chat.isChannelJoined(channel))
            chat.sendMessage(channel,msg);
    }

    public void sendMessage(String msg,String nonce,String replyMsgId) {
        if (chat.isChannelJoined(channel))
            chat.sendMessage(channel,msg,nonce,replyMsgId);
    }

    /*public String nameToID(String name) {
        try {
            return (String)((Map<Object,Map<Object,Object>>)JSONValue.parse(httpClient.send(
                    HttpRequest.newBuilder().GET()
                            .uri(URI.create(URLEncoder.encode("https://api.twitch.tv/helix/users?login="+name, StandardCharsets.UTF_8)))
                            .header("Authorization","Bearer "+token)
                            .header("Client-Id",client_id)
                            .build(),
                    HttpResponse.BodyHandlers.ofString()).body())).get("data").get("id");
        } catch (IOException e) {
            e.printStackTrace();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return name;
    }*/

    /*public String createPool(String title,int seconds,List<PollChoice> choices) {
        PollsList next_event = client
                .getHelix()
                .createPoll(token,
                    Poll.builder()
                        .title(title)
                        .choices(choices)
                        .durationSeconds(seconds)
                        .broadcasterId("806922748")
                        .build()
        ).execute();
        client.getEventManager().onEvent(ChannelPollEndEvent.class, event -> {
            try {
                new BukkitRunnable() {
                    @Override
                    public void run() {
                        Bukkit.getPluginManager().callEvent(new TwitchPollEndEvent(event));
                    }
                }.runTask(plugin);
            } catch (IllegalStateException e) {}
        });

        return next_event.getPolls().get(0).getId();
    }*/

    public void close() {
        if (chat.isChannelJoined(channel))
            chat.leaveChannel(channel);
    }
}
