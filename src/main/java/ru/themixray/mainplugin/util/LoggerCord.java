package ru.themixray.mainplugin.util;

import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.entities.Activity;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.events.session.ReadyEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.requests.GatewayIntent;
import net.dv8tion.jda.api.utils.cache.CacheFlag;
import net.kyori.adventure.text.Component;
import okhttp3.*;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import ru.themixray.mainplugin.MainPlugin;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class LoggerCord extends ListenerAdapter {
    public String user_token = "";
    public String bot_token = "";

    public boolean invalid = true;

    public long guild_id = 930383369005580318L;
    public long stats_id = 1045350143882432553L;
    public long logs_id = 1151582356193423380L;

    public OkHttpClient httpClient;
    public JDA jda;

    public Guild guild;
    public TextChannel channel;

    public ConsoleResultsSender sender;
    public JavaPlugin plugin;

    public boolean stopped = false;

    public List<String> to_send = new ArrayList<>();

    public LoggerCord(JavaPlugin plugin) {
        this.plugin = plugin;
        this.httpClient = new OkHttpClient();

        if (!invalid) {
            JDABuilder builder = JDABuilder.createDefault(bot_token);
            builder.disableCache(CacheFlag.VOICE_STATE, CacheFlag.STICKER);
            builder.setHttpClient(httpClient);
            builder.setActivity(Activity.watching("за сервером"));
            builder.setEnabledIntents(Arrays.asList(GatewayIntent.values()));

            jda = builder.build();
            jda.addEventListener(this);
        }

        sender = new ConsoleResultsSender(Bukkit.getConsoleSender());
    }

    @Override
    public void onMessageReceived(MessageReceivedEvent event) {
        Message message = event.getMessage();

        if (!event.getAuthor().isBot()) {
            if (message.getGuild().getIdLong() == guild_id) {
                if (message.getChannel().getIdLong() == logs_id) {
                    new BukkitRunnable() {
                        public void run() {
                            String content = message.getContentDisplay();
                            if (content.startsWith("/")) {
                                Bukkit.dispatchCommand(sender,content.substring(1));
                                String response = sender.getMessageLogStripColor();
                                if (!response.isEmpty()) message.reply(response).queue();
                                sender.clearMessageLog();
                            } else {
                                Bukkit.broadcast(Component.text(content));
                            }
                        }
                    }.runTaskLater(plugin, 1);
                }
            }
        }
    }

    @Override
    public void onReady(ReadyEvent event) {
        guild = jda.getGuildById(guild_id);
        channel = guild.getTextChannelById(logs_id);

        for (String t:to_send)
            channel.sendMessage(t).queue();
        to_send.clear();
    }

    public void send(String text) {
        if (!invalid && !stopped) {
            if (channel == null) {
                to_send.add(text);
                return;
            }
            channel.sendMessage(text).queue();
        }
    }

    public void send_notify(String text, int count) {
        for (int i = 0; i < count; i++) {
            if (!invalid && !stopped) {
                if (channel == null) {
                    to_send.add(text + "\n||@here||");
                    return;
                }
                channel.sendMessage(text + "\n||@here||").queue();
            }
        }
    }

    public void send_notify(String text) {
        send_notify(text, 1);
    }

    public void status(String status) {
        if (!invalid && !stopped) {
            if (!MainPlugin.isDebug) {
                try {
                    Response r = httpClient.newCall(new Request.Builder()
                            .url("https://discord.com/api/v9/channels/" + stats_id)
                            .header("Authorization", "Bot "+bot_token)
                            .header("Content-Type", "application/json")
                            .patch(RequestBody.create(("{\"name\":\"" + status + "\"}")
                                .getBytes(StandardCharsets.UTF_8))).build()).execute();
                    int code = r.code();
                    r.close();
                    if (code == 200) return;
                } catch (IOException e) {
                    e.printStackTrace();
                }
                force_status(status);
            }
        }
    }

    private void force_status(String status) {
        if (!invalid && !stopped) {
            if (!MainPlugin.isDebug) {
                try {
                    httpClient.newCall(new Request.Builder()
                            .url("https://discord.com/api/v9/channels/" + stats_id)
                            .header("Authorization", user_token)
                            .header("Content-Type", "application/json")
                            .patch(RequestBody.create(("{\"name\":\"" + status + "\"}")
                                    .getBytes(StandardCharsets.UTF_8))).build()).execute().close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public void stop() {
        if (!invalid) {
            jda.shutdownNow();
            stopped = true;
        }
    }
}
