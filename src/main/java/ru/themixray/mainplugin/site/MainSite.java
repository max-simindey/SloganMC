package ru.themixray.mainplugin.site;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Charsets;
import com.google.common.hash.Hashing;
import org.bukkit.*;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.json.JSONObject;
import org.json.simple.JSONArray;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.event.PlayerDonateEvent;
import ru.themixray.mainplugin.listeners.PlayerManager;
import ru.themixray.mainplugin.stats.DayStatistic;
import ru.themixray.mainplugin.util.ConfigReader;
import ru.themixray.mainplugin.util.SendLog;
import ru.themixray.mainplugin.util.SomeUtil;

import java.io.*;
import java.net.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.logging.Level;

/*
Site must have:

1. index.html
    ¯\_(ツ)_/¯
2. 404.html
    ¯\_(ツ)_/¯
3. whitelist.yml
    paths:
        - /404.html
        - /index.html
*/

public class MainSite extends JustSite implements Listener {
    private static final int port = 8081;
    private static final InetAddress host;

    static {
        try {
            host = InetAddress.getLocalHost();
        } catch (UnknownHostException e) {
            throw new RuntimeException(e);
        }
    }

    private JavaPlugin plugin;
    private static HttpClient httpClient;
    public static String my_url = "https://"+MainPlugin.ip;
    private List<String> whitelist;
    private List<String> blacklist_ip;
    private ConfigReader v_conf;
    private FileConfiguration v_file;

    public static Map<String, byte[]> temp_files = new HashMap<>();

    public MainSite(JavaPlugin plugin) {
        super(port, host);
        this.plugin = plugin;

        v_conf = new ConfigReader(plugin,"./","voting.yml");
        v_conf.saveDefaultConfig(); v_file = v_conf.getConfig();

        httpClient = HttpClient.newBuilder().version(HttpClient.Version.HTTP_2).build();

        start();

//        try {
//            httpServer = HttpServer.create(new InetSocketAddress(InetAddress.getByName("172.16.1.32"), defaultPort), 50);
//            httpServer.createContext("/", this);
//            httpServer.setExecutor(null);
//            start(defaultPort);
//        } catch (IOException e) {
//            e.printStackTrace();
//        }

        MainPlugin.me.onDisable.add(this::close);
    }

    public void loadWhitelist() {
        YamlConfiguration whyc = new YamlConfiguration();
        try {
            whyc.load(new File(getFullPath("/whitelist.yml")));
            whitelist = whyc.getStringList("paths");
            blacklist_ip = whyc.getStringList("blacklist-ip");
        } catch (IOException | InvalidConfigurationException exc) {
            exc.printStackTrace();
        }
    }

    public boolean checkWhitelist(String path) {
        for (String s:whitelist)
            if (s.equals(path) || (s.endsWith("*") &&
                    path.startsWith(s.substring(0,s.length()-1))))
                return true;
        return false;
    }

    public boolean checkBlacklist(String ip) {
        return blacklist_ip.contains(ip);
    }


    public String getYoomoneyHash(Map<String,Object> params, String token) {
        return Hashing.sha1().hashString(
                params.get("notification_type")+
                        "&"+params.get("operation_id")+
                        "&"+params.get("amount")+
                        "&"+params.get("currency")+
                        "&"+params.get("datetime")+
                        "&"+params.get("sender")+
                        "&"+params.get("codepro")+
                        "&"+token+"&"+params.get("label"),
                Charsets.UTF_8).toString();
    }

    public JustResponse callback(JustRequest req) {
        String path = req.getPath();
        String mime_type = req.getMimeType();
        String req_type = req.getRequestType();
        Map<String,Object> params = req.getParams();
        String addr = req.getAddress().getHostAddress();

        if (List.of("GET","POST","HEAD").contains(req_type)) {
            if (path.equals("/api/donate_url.html")) {
                if (params.containsKey("type")) {
                    if (params.containsKey("nick")) {
                        String type = (String) params.get("type");
                        String nick = (String) params.get("nick");

                        switch (type) {
                            case "blins" -> {
                                if (params.containsKey("blins")) {
                                    return JustResponse.ofString(getQuickpayPage(nick, '0', Integer.parseInt((String) params.get("blins"))/2));
                                }
                            }
                            case "sg" -> {
                                return JustResponse.ofString(getQuickpayPage(nick, '1', MainPlugin.me.sgCost));
                            }
                            case "sgplus" -> {
                                return JustResponse.ofString(getQuickpayPage(nick, '2', MainPlugin.me.sgplusCost));
                            }
                        }
                    }
                }
            } else if (path.equals("/api/donate_callback.html")) {
                log(params.toString());
                if (req_type.equals("POST")) {
                    log("checking donate");
                    if (params.get("sha1_hash").equals(getYoomoneyHash(
                            params,MainPlugin.me.getConfig().getString("yoomoney-key")))) {
                        log("hash is valid");
                        String label = (String) params.get("label");
                        log("label is " + label);
                        if (!label.equals("")) {
                            String player = label.substring(1);
                            double cost = Double.parseDouble((String) params.get("withdraw_amount"));
                            if (label.charAt(0) == '0') {
                                int m = (int) Math.round(cost*2);
                                PlayerManager.PlayerField f = MainPlugin.me.player.getPlayer(player);
                                f.plusBlins(m);
                                new BukkitRunnable() {
                                    public void run() {
                                        Bukkit.getPluginManager().callEvent(
                                                new PlayerDonateEvent(player,String.valueOf(m),
                                                        PlayerDonateEvent.DonateType.BLINS,cost));
                                    }
                                }.runTaskLater(plugin,1);
                                log(player + " get " + m + " blins");
                                MainPlugin.me.loggerCord.send_notify("`"+player + "` задонатил на `"+m+"` блинов");
                            } else if (label.charAt(0) == '1') {
                                MainPlugin.me.roles.addRole(player, "sg");
                                new BukkitRunnable() {
                                    public void run() {
                                        Bukkit.getPluginManager().callEvent(
                                                new PlayerDonateEvent(player,"sg",
                                                        PlayerDonateEvent.DonateType.PRIVILEGE,cost));
                                    }
                                }.runTaskLater(plugin,1);
                                log(player + " get sg");
                                MainPlugin.me.loggerCord.send_notify("`"+player + "` задонатил на `SG`");
                            } else if (label.charAt(0) == '2') {
                                MainPlugin.me.roles.addRole(player, "sgplus");
                                new BukkitRunnable() {
                                    public void run() {
                                        Bukkit.getPluginManager().callEvent(
                                                new PlayerDonateEvent(player,"sgplus",
                                                        PlayerDonateEvent.DonateType.PRIVILEGE,cost));
                                    }
                                }.runTaskLater(plugin,1);

                                log(player + " get sg+");
                                MainPlugin.me.loggerCord.send_notify("`"+player + "` задонатил на `SG+`");
                            }
                            return JustResponse.ofString("done");
                        }
                    }
                    MainPlugin.me.getLogger().log(Level.WARNING,"donate is invalid");
                    MainPlugin.me.getLogger().log(Level.WARNING,String.valueOf(params));
                }
                return new JustResponse.Builder().response("error").statusCode(500).build();
            } else if (path.startsWith("/player/")) {
                return JustResponse.ofString(getRedirectingPage(
                        "http://" + req.getHeader("Host") + "/info?player=" +
                        URLEncoder.encode(path.substring(8), StandardCharsets.UTF_8)));
            } else if (path.startsWith("/vote.html")) {
                if (!v_file.getStringList("votes").contains(addr)) {
                    List l = new ArrayList<>(v_file.getStringList("votes"));
                    l.add(addr); v_file.set("votes",l); v_conf.saveConfig();
                }
                return JustResponse.ofString(String.valueOf(v_file.getStringList("votes").size()));
            } else if (path.startsWith("/discord")) {
                return JustResponse.ofString(getRedirectingPage("https://discord.gg/6dWnB92fs5"));
            } else if (path.equals("/api/statistics.html")) {
                if (req_type.equals("POST")) {
                    if (params.get("pass").equals(MainPlugin.me.getConfig().getString("statistic-key"))) {
                        String promo = (String) params.getOrDefault("promo", null);
                        JSONArray j = new JSONArray();
                        Calendar cal = Calendar.getInstance();
                        cal.setTime(new Date());
                        for (int i = 0; i < Integer.parseInt((String) params.getOrDefault("days","8")); i++) {
                            DayStatistic s = MainPlugin.me.statistic.getStatistic(
                                    new SimpleDateFormat("yyyy-MM-dd").format(cal.getTime()), promo);
                            j.add(s.getDonates()+","+s.getMaxPlayers()+","+s.getNewPlayers());
                            cal.add(Calendar.DATE,-1);
                        }
                        return JustResponse.ofString(j.toJSONString());
                    }
                }
            } else if (path.equals("/api/status.html")) {
                if (req_type.equals("GET")) {
                    Map<String,Object> data = new HashMap<>();
                    if (params.containsKey("player")) {
                        PlayerManager.PlayerField f = MainPlugin.me.player.getPlayer((String) params.get("player"),false);
                        if (f == null) {
                            return JustResponse.ofString("cooldown");
                        }

                        data.put("name",f.getName());
                        data.put("balance",f.getBalance());
                        data.put("friends count",MainPlugin.me.friend.getFriends(f.getName()).size());
                        data.put("blacklist count",MainPlugin.me.messenger.getIgnore(f.getName()).size());
//                        data.put("privilege",MainPlugin.me.pr.getPrivilegeById(f.getPrivilege()).getRawPrefix());
                    } else if (params.containsKey("help")) {
                        return JustResponse.ofString(
                                "get server info: GET /other/api.html<br>" +
                                "get player info: GET /other/api.html?player={player}");
                    } else {
                        data.put("online_players",MainPlugin.me.getOnline(MainPlugin.me.subdomain.getSubdomain(null)));
                        data.put("offline_players",MainPlugin.me.player.getPlayersCount());
                        data.put("max_players",MainPlugin.me.statistic.getStatistic().getMaxPlayers());
                        data.put("new_players",MainPlugin.me.statistic.getStatistic().getNewPlayers());
                        data.put("ban_players",Bukkit.getBanList(BanList.Type.NAME).getBanEntries().size());
                        data.put("splash",MainPlugin.me.scoreboard.splash_now);
//                        data.put("quick_game",MainPlugin.me.quickgame.getQuickGame().toString());

                        double latency = 0;
                        double latency_count = 0;
                        for (Player p:Bukkit.getOnlinePlayers()) {
                            latency += p.getPing();
                            latency_count++;
                        }

                        data.put("average_latency",latency/latency_count);
                    }
                    try {
                        return JustResponse.ofString(new ObjectMapper().writeValueAsString(data));
                    } catch (JsonProcessingException e) {
                        e.printStackTrace();
                    }
                }
            } else if (path.equals("/api/vote/hotmc.html")) {
                if (req_type.equals("POST")) {
                    if (params.size() == 3) {
                        if (params.containsKey("nick") &&
                                params.containsKey("time") &&
                                params.containsKey("sign")) {
                            String name = (String) params.get("nick");
                            String time = (String) params.get("time");
                            String sign = (String) params.get("sign");
                            String sign_gen = sha1(name+time+HOTMC_TOKEN);

                            if (sign.equals(sign_gen)) {
                                new BukkitRunnable() {
                                    public void run() {
                                        PlayerManager.PlayerField field = MainPlugin.me.player.getPlayer(name,false);
                                        if (field != null) {
                                            Player p = Bukkit.getPlayer(name);
                                            if (p != null)
                                                SendLog.sendAlert(p, "Вы проголосовали за сервер на " + SendLog.focus("HotMC") + ". Спасибо!");
                                            MainPlugin.me.money.getBalance(name).plus(SomeUtil.randint(5, 15));
                                        }
                                    }
                                }.runTaskLater(MainPlugin.me,1);

                                return JustResponse.ofString("ok");
                            }
                        }
                    }
                }
            } else if (path.equals("/api/vote/mineserv.html")) {
                if (req_type.equals("POST")) {
                    if (params.size() == 4) {
                        if (params.containsKey("project") &&
                                params.containsKey("username") &&
                                params.containsKey("timestamp") &&
                                params.containsKey("signature")) {
                            String project = (String) params.get("project");
                            String name = (String) params.get("username");
                            String timestamp = (String) params.get("timestamp");
                            String signature = (String) params.get("signature");
                            String sign_gen = sha256(project+"."+MINESERV_TOKEN+"."+timestamp+"."+name);

                            if (signature.equals(sign_gen)) {
                                new BukkitRunnable() {
                                    public void run() {
                                        PlayerManager.PlayerField field = MainPlugin.me.player.getPlayer(name,false);
                                        if (field != null) {
                                            Player p = Bukkit.getPlayer(name);
                                            if (p != null)
                                                SendLog.sendAlert(p, "Вы проголосовали за сервер на " + SendLog.focus("MineServ") + ". Спасибо!");
                                            MainPlugin.me.money.getBalance(name).plus(SomeUtil.randint(10, 25));
                                        }
                                    }
                                }.runTaskLater(MainPlugin.me,1);

                                return JustResponse.ofString("done");
                            }
                        }
                    }
                }
            } else if (path.equals("/api/vote/froggymonitor.html")) {
                if (req_type.equals("GET")) {
                    if (params.size() == 3) {
                        if (params.containsKey("nickname") &&
                                params.containsKey("secret") &&
                                params.containsKey("timestamp")) {
                            String name = (String) params.get("nickname");
                            String timestamp = (String) params.get("timestamp");
                            String signature = (String) params.get("secret");
                            String sign_gen = sha256(name+timestamp+FROGGYMONITOR_TOKEN);

                            if (signature.equals(sign_gen)) {
                                new BukkitRunnable() {
                                    public void run() {
                                        PlayerManager.PlayerField field = MainPlugin.me.player.getPlayer(name,false);
                                        if (field != null) {
                                            Player p = Bukkit.getPlayer(name);
                                            if (p != null)
                                                SendLog.sendAlert(p, "Вы проголосовали за сервер на " + SendLog.focus("FroggyMonitor") + ". Спасибо!");
                                            MainPlugin.me.money.getBalance(name).plus(SomeUtil.randint(5, 15));
                                        }
                                    }
                                }.runTaskLater(MainPlugin.me,1);

                                return JustResponse.ofString("done");
                            }
                        }
                    }
                }
            } else if (path.equals("/api/comment/froggymonitor.html")) {
                if (req_type.equals("GET")) {
                    if (params.size() == 5) {
                        if (params.containsKey("nickname") &&
                                params.containsKey("secret") &&
                                params.containsKey("timestamp") &&
                                params.containsKey("username") &&
                                params.containsKey("type")) {
                            String type = (String) params.get("type");

                            String username = (String) params.get("username");
                            String name = (String) params.get("nickname");
                            String timestamp = (String) params.get("timestamp");
                            String signature = (String) params.get("secret");
                            String sign_gen = sha256(username + name + timestamp + FROGGYMONITOR_TOKEN);

                            if (signature.equals(sign_gen)) {
                                if (type.equals("insert")) {
                                    new BukkitRunnable() {
                                        public void run() {
                                            PlayerManager.PlayerField field = MainPlugin.me.player.getPlayer(name, false);
                                            if (field != null) {
                                                Player p = Bukkit.getPlayer(name);
                                                if (p != null)
                                                    SendLog.sendAlert(p, "Вы написали отзыв на " + SendLog.focus("FroggyMonitor") + ". Спасибо!");
                                                MainPlugin.me.money.getBalance(name).plus(10);
                                            }
                                        }
                                    }.runTaskLater(MainPlugin.me, 1);
                                } else if (type.equals("delete")) {
                                    new BukkitRunnable() {
                                        public void run() {
                                            PlayerManager.PlayerField field = MainPlugin.me.player.getPlayer(name, false);
                                            if (field != null) {
                                                MainPlugin.me.money.getBalance(name).minus(10);
                                            }
                                        }
                                    }.runTaskLater(MainPlugin.me, 1);
                                }
                            }
                            return JustResponse.ofString("done");
                        }
                    }
                }
            } else {
                if (temp_files.containsKey(path)) {
                    byte[] bytes = temp_files.remove(path);

                    return new JustResponse.Builder()
                        .statusCode(200)
                        .response(new ByteArrayInputStream(bytes)).build();
                }

                String fpath = getFullPath(path);
                if (!path.equals("/")) {
                    if (Files.isDirectory(Path.of(fpath))) {
                        path += "/index.html";
                    } else if (Files.exists(Paths.get(fpath + ".html"))) {
                        path += ".html";
                    }
                } else {
                    path += "index.html";
                }

//                log(path+" "+fpath+" "+checkWhitelist(path));

                if (checkWhitelist(path)) {
                    Path full_path = Path.of(getFullPath(path));

                    if (mime_type.split("/")[0].equals("text")) {
                        if (Files.exists(full_path)) {
                            return new JustResponse.Builder().statusCode(200)
                                .response(getPage(addr, path, req_type, params, req)).build();
                        } else {
                            return new JustResponse.Builder().statusCode(404)
                                .response(getRedirectingPage("http://" +
                                    req.getHeader("Host") + "/404.html")).build();
                        }
                    } else {
                        if (Files.exists(full_path)) {
                            try {
                                return new JustResponse.Builder().statusCode(200)
                                    .response(Files.newInputStream(full_path)).build();
                            } catch (IOException e) {
                                throw new RuntimeException(e);
                            }
                        } else {
                            return new JustResponse.Builder().statusCode(404)
                                .response(getRedirectingPage("http://" +
                                    req.getHeader("Host") + "/404.html")).build();
                        }
                    }
                } else {
                    return new JustResponse.Builder().statusCode(404)
                        .response(getRedirectingPage("http://" +
                            req.getHeader("Host") + "/404.html")).build();
                }
            }
        }
        return null;
    }

    public String sha1(String s) {
        return Hashing.sha1().hashString(s, Charsets.UTF_8).toString();
    }
    public String sha256(String s) {
        return Hashing.sha256().hashString(s, Charsets.UTF_8).toString();
    }

    public String getRedirectingPage(String url) {
        return "<head><meta http-equiv=\"refresh\"content=\"0;URL="+url+"\"></head>";
    }

    public String getFullPath(String path) {
        return "plugins/" + plugin.getName() + "/site" + path;
    }

    public String getPage(String addr,
                          String path,
                          String type,
                          Map<String,Object> params,
                          JustRequest req) {
        return getPage(addr, path, path,
                type, params, req);
    }

    public String getPage(String addr,
                          String realpath,
                          String path,
                          String type,
                          Map<String,Object> params,
                          JustRequest req) {
        String fullpath = getFullPath(path);
        String cb = "";

        try {
            String content = String.join("\n",Files.readAllLines(Paths.get(fullpath),StandardCharsets.UTF_8));
            cb = content;
        } catch (IOException e0) {
            return getPage(addr,path,"/404.html",type,params,req);
        }

        boolean is_phone = new UAgentInfo(
                req.getHeader("User-Agent"),
                req.getHeader("Accept")).isMobilePhone;
        if (is_phone) {
            String new_html = onHFuncChanger(cb, "onphone", (String args, String html) -> getPage(addr, path, args, type, params, req));
            if (new_html != null) return new_html;
        } else {
            cb = onHFunc(cb,"onphone",(String args,String html)->"");
        }

        cb = onHVar(cb,"path",realpath);
        cb = onHVar(cb,"ip",addr);
        cb = onHVar(cb,"host",req.getHeader("Host"));
        cb = onHVar(cb,"type",type);
        cb = onHVar(cb,"params",new JSONObject(params).toString());
        cb = onHVar(cb,"myip",MainPlugin.ip);
        cb = onHVar(cb,"myurl",my_url);
        cb = onHVar(cb,"isphone",String.valueOf(is_phone));

        cb = onHVar(cb,"sg_cost", String.valueOf(MainPlugin.me.sgCost));
        cb = onHVar(cb,"sgplus_cost", String.valueOf(MainPlugin.me.sgplusCost));

        cb = onHVar(cb,"sg_features", String.join("<br>",MainPlugin.me.sgFeatures));
        cb = onHVar(cb,"sgplus_features", String.join("<br>",MainPlugin.me.sgplusFeatures));

        if (path.equals("/info.html")) {
            String nick = "TheMixRay";
            if (params.containsKey("player"))
                nick = (String) params.get("player");
            OfflinePlayer player = SomeUtil.getOfflinePlayer(nick);
            boolean found = player != null;

            cb = onHVar(cb,"info-found",String.valueOf(found));

            if (found) {
                cb = onHVar(cb,"info-nick", nick);
                int fb = MainPlugin.me.money.getBalance(nick).count;
                cb = onHVar(cb,"info-money",String.valueOf(fb));
                cb = onHVar(cb,"info-kills",String.valueOf(player.getStatistic(Statistic.PLAYER_KILLS)));
                cb = onHVar(cb,"info-deaths",String.valueOf(player.getStatistic(Statistic.DEATHS)));
                //cb = var(cb,"info-uuid",player.getUniqueId().toString());
//                PrivilegesManager.privilege fp = MainPlugin.me.pr.getPlayerPrivilege(nick);
//                if (fp == null) {
//                    fp = MainPlugin.me.pr.getPrivilegeById("default");
//                }
//                cb = onHVar(cb, "info-privilege-prefix", fp.getRawPrefix());
//                cb = onHVar(cb, "info-privilege-color", fp.getPrefixColor());
                //cb = var(cb, "info-skin", ((CraftPlayer)player.getPlayer()).getHandle().getProfile().getProperties().get("textures").iterator().next().getValue());

            } else {
                cb = onHVar(cb,"info-nick", "");
                cb = onHVar(cb,"info-money","");
                cb = onHVar(cb,"info-kills","");
                cb = onHVar(cb,"info-deaths","");
                cb = onHVar(cb, "info-privilege-prefix","");
                cb = onHVar(cb, "info-privilege-color","");
            }
        }

        if (path.equals("/voting.html")) cb = onHVar(cb,"votes",
                String.valueOf(v_file.getStringList("votes").size()));

        cb = onHFunc(cb,"header",(String args,String html)->req.getHeader(args));
        cb = onHFunc(cb,"param",(String args,String html)->{
            if (params.containsKey(args)) {
//                log((String) params.get(args));
                return "\""+params.get(args)+"\"";
            } else {
                return "null";
            }
        });
        cb = onHFunc(cb,"include",(String args,String html)-> getPage(addr,path,args,type,params,req));

        cb = clearHFuncs(cb);

        if (fullpath.endsWith(".html")) cb = cb.replaceAll("<!--.*?-->", "");

        return cb;
    }

    public static String getQuickpayPage(String nickname, char c, int ruble) {
        String url = "https://yoomoney.ru/quickpay/confirm";

        Map<Object, Object> data = new HashMap<>();
        data.put("sum", ruble);
        data.put("successURL", my_url + "/successful");
        data.put("receiver", RECEIVER_CARD);
        data.put("quickpay-form", "button");
//        data.put("paymentType", "PC");
        data.put("label", "s"+c+nickname);

        try { return postRequest(url,data).body()
                .substring("Found. Redirecting to ".length());
        } catch (Exception e) { return null; }
    }

    private static HttpResponse<String> postRequest(
            String url, Map<Object, Object> data) throws IOException, InterruptedException {
        return httpClient.send(HttpRequest.newBuilder().POST(HttpRequest.BodyPublishers.noBody())
                .uri(URI.create(url+"?"+buildHttpParams(data))).build(),HttpResponse.BodyHandlers.ofString());
    }

    private static String buildHttpParams(Map<Object, Object> data) {
        StringBuilder builder = new StringBuilder();
        boolean first = true;
        for (Map.Entry<Object, Object> entry : data.entrySet()) {
            if (builder.length() > 0 && !first) {
                builder.append("&");
            } else {
                first = false;
            }
            builder.append(URLEncoder.encode(entry.getKey().toString(), StandardCharsets.UTF_8));
            builder.append("=");
            builder.append(URLEncoder.encode(entry.getValue().toString(), StandardCharsets.UTF_8));
        }
        return builder.toString();
    }

    @Override
    protected JustResponse onRequest(JustRequest req) {
        String address = req.getAddress().getHostAddress();

        String path = req.getPath();
        String req_type = req.getRequestType();

        try {
            loadWhitelist();

//            log(path+" "+req_type+" "+address);

            if (checkBlacklist(address)) {
                return new JustResponse.Builder()
                        .response("privet. cho delaesh?)\n".repeat(10))
                        .statusCode(200)
                        .build();
            }

            StringBuilder p = new StringBuilder();
            for (int i = 0; i < path.length(); i++) {
                char c = path.charAt(i);
                if ((" !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`" +
                        "abcdefghijklmnopqrstuvwxyz{|}~").contains(String.valueOf(c))) {
                    p.append(c);
                } else {
                    p.append("?");
                }
            }

            String on_server = "";

            List<PlayerManager.PlayerField> fs = MainPlugin.me.player.getPlayersByIP(address);
            if (fs.size() == 1) {
                on_server = " ["+fs.get(0).getName()+"]";
            } else if (fs.size() > 1) {
                on_server = " ["+fs.get(0).getName()+", ...]";
            }

            log(address+on_server+" запросил страницу "+p);

            return callback(req);
        } catch (Exception e) {
//            MainPlugin.me.getLogger().warning(e.getMessage());
        }
        return null;
    }

    private String onHVar(String html,String name,String value) {
        return html.replaceAll("<!"+name+"!>",value).replaceAll("<\\\\!"+name+"!>",value);
    }

    private static String onHFunc(String html, String name, HFuncRunnable func) {
        String html1 = html;
        for(String v: findHFuncs(html,"<!"+name+"(",")!>"))
            html1 = html1.replace("<!"+name+"("+v+")!>",func.run(v,html1));
        for(String v: findHFuncs(html,"<\\!"+name+"(",")!>"))
            html1 = html1.replace("<\\!"+name+"("+v+")!>",func.run(v,html1));
        return html1;
    }

    private static String onHFuncChanger(String html, String name, HFuncRunnable func) {
        String html1 = html;
        for(String v: findHFuncs(html,"<!"+name+"(",")!>"))
            return func.run(v,html1);
        for(String v: findHFuncs(html,"<\\!"+name+"(",")!>"))
            return func.run(v,html1);
        return null;
    }

    private static List<String> findHFuncs(String html, String start, String end) {
        List<String> finded = new ArrayList<>();
        try {
            String l = html;
            String l1 = "";
            while (true) {
                int i = l.indexOf(start);
                if (i == -1) break;
                l1 = l.substring(i + start.length(), l.indexOf(end));
                l = l.substring(i + start.length() + l1.length() + end.length());
                finded.add(l1);
            }
        } catch (Exception e) {}
        return finded;
    }

    private static String clearHFuncs(String html) {
        String l = html;
        for (String v: findHFuncs(l,"<!","!>")) {
            l = l.replace("<!" + v + "!>", "");
//            MainPlugin.me.getLogger().info(v);
        }
        for (String v: findHFuncs(l,"<\\!","!>")) {
            l = l.replace("<\\!" + v + "!>", "");
//            MainPlugin.me.getLogger().info(v);
        }
        return l;
    }

    private interface HFuncRunnable {
        String run(String args,String html);
    }

    @Override
    protected void log(String text) {
        MainPlugin.me.getLogger().info(text);
    }

    @Override
    protected void onError(Throwable error) {
        error.printStackTrace();
    }
}