package ru.themixray.mainplugin.util;

import net.skinsrestorer.api.exception.DataRequestException;
import net.skinsrestorer.api.property.SkinProperty;
import ru.themixray.mainplugin.MainPlugin;

public class SkinFinder {
//    public static HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    public static String[] getFromName(String name) {
//        try {
//            String uuid = new JsonParser().parse(httpClient.send(HttpRequest.newBuilder().uri(
//                    URI.create("https://api.mojang.com/users/profiles/minecraft/"+name)).GET().timeout(Duration.ofSeconds(10)).build(),
//                    HttpResponse.BodyHandlers.ofString()).body()).getAsJsonObject().get("id").getAsString();
//
//            JsonObject textureProperty = new JsonParser().parse(httpClient.send(HttpRequest.newBuilder().uri(
//                    URI.create("https://sessionserver.mojang.com/session/minecraft/profile/" + uuid + "?unsigned=false")).GET().timeout(Duration.ofSeconds(10)).build(),
//                    HttpResponse.BodyHandlers.ofString()).body()).getAsJsonObject().get("properties").getAsJsonArray().get(0).getAsJsonObject();
//            String texture = textureProperty.get("value").getAsString();
//            String signature = textureProperty.get("signature").getAsString();
//
//            return new String[] {texture, signature};
//        } catch (Exception e) {}
//        return new String[] {"",""};
//        OfflinePlayer player = SomeUtil.getOfflinePlayer(name);
//        if (player != null) {
//            SkinProperty skin_prop_1 = MainPlugin.skinsRestorerAPI.getPlayerStorage()
//                    .getSkinOfPlayer(player.getUniqueId()).orElse(null);
//            if (skin_prop_1 != null) {
//                return new String[]{skin_prop_1.getValue(), skin_prop_1.getSignature()};
//            }
//            SkinProperty skin_prop_2 = null;
//            try {
//                skin_prop_2 = MainPlugin.skinsRestorerAPI.getPlayerStorage()
//                        .getSkinForPlayer(player.getUniqueId(),name).orElse(null);
//            } catch (DataRequestException e) {
//                e.printStackTrace();
//            }
//            if (skin_prop_2 != null) {
//                return new String[]{skin_prop_2.getValue(), skin_prop_2.getSignature()};
//            }
//        }
//        InputDataResult storage_res = MainPlugin.skinsRestorerAPI.getSkinStorage()
//                .findSkinData(name).orElse(null);
//        if (storage_res != null) {
//            SkinProperty prop = storage_res.getProperty();
//            return new String[]{prop.getValue(), prop.getSignature()};
//        }
        net.skinsrestorer.api.property.MojangSkinDataResult mojang_res = null;
        try {
            mojang_res = MainPlugin.skinsRestorerAPI.getMojangAPI()
                    .getSkin(name).orElse(null);
        } catch (DataRequestException e) {
            e.printStackTrace();
        }
        if (mojang_res != null) {
            SkinProperty prop = mojang_res.getSkinProperty();
            return new String[]{prop.getValue(), prop.getSignature()};
        }
        return new String[]{"",""};
    }
}
