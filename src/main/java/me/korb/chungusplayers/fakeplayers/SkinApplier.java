/*
 * Copyright 2025 korb. All rights reserved.
 */

package me.korb.chungusplayers.fakeplayers;

import com.destroystokyo.paper.profile.ProfileProperty;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * Fetches and applies Minecraft skins to fake players based on their username.
 * If the username matches a real Mojang account, their skin is applied.
 */
public class SkinApplier {

  private static final HttpClient HTTP = HttpClient.newHttpClient();

  /**
   * Asynchronously fetches and applies a skin for the given player based on their name.
   */
  public static void apply(Plugin plugin, Player player) {
    Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
      try {
        // Step 1: Get UUID from username
        var uuidReq = HttpRequest.newBuilder()
            .uri(URI.create("https://api.mojang.com/users/profiles/minecraft/" + player.getName()))
            .GET().build();
        var uuidResp = HTTP.send(uuidReq, HttpResponse.BodyHandlers.ofString());
        if (uuidResp.statusCode() != 200) return;

        JsonObject uuidJson = JsonParser.parseString(uuidResp.body()).getAsJsonObject();
        String uuid = uuidJson.get("id").getAsString();

        // Step 2: Get profile with textures
        var profileReq = HttpRequest.newBuilder()
            .uri(URI.create("https://sessionserver.mojang.com/session/minecraft/profile/" + uuid + "?unsigned=false"))
            .GET().build();
        var profileResp = HTTP.send(profileReq, HttpResponse.BodyHandlers.ofString());
        if (profileResp.statusCode() != 200) return;

        JsonObject profileJson = JsonParser.parseString(profileResp.body()).getAsJsonObject();
        var properties = profileJson.getAsJsonArray("properties");
        if (properties == null || properties.isEmpty()) return;

        JsonObject textures = properties.get(0).getAsJsonObject();
        String value = textures.get("value").getAsString();
        String signature = textures.has("signature") ? textures.get("signature").getAsString() : null;

        // Step 3: Apply skin on main thread
        Bukkit.getScheduler().runTask(plugin, () -> {
          if (!player.isOnline()) return;
          var profile = player.getPlayerProfile();
          profile.setProperty(new ProfileProperty("textures", value, signature));
          player.setPlayerProfile(profile);
        });
      } catch (Exception ignored) {
        // Skin fetch failed silently — player just won't have a skin
      }
    });
  }
}
