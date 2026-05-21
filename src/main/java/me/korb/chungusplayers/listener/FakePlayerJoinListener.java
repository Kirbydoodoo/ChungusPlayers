/*
 * Copyright 2025 korb. All rights reserved.
 */

package me.korb.chungusplayers.listener;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import java.util.concurrent.ThreadLocalRandom;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.korb.chungusplayers.ChungusPlayers;
import me.korb.chungusplayers.chatting.Chatting;
import me.korb.chungusplayers.config.ChungusYamlDoc;
import me.korb.chungusplayers.fakeplayers.FakePlayer;
import me.korb.chungusplayers.fakeplayers.SkinApplier;
import me.korb.chungusplayers.faketools.FakeLister;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

/**
 * Handles the joining process of fake players into the game. This class is responsible for setting
 * up fake players when they join the game, including hiding them from real players, applying
 * various effects and configurations, and handling their interactions with the game world.
 */
@RequiredArgsConstructor(onConstructor_ = {@Inject}, access = AccessLevel.PACKAGE)
@Singleton
public class FakePlayerJoinListener implements Listener {

  private final ChungusPlayers pl;
  private final FakeLister fakeLister;
  private final Chatting chatting;
  @Named("config")
  private final ChungusYamlDoc config;

  /**
   * Manages actions upon a fake player's join event. Sets up the fake player upon joining by
   * applying necessary configurations and effects. Unregisters the listener post setup to avoid
   * redundant interactions.
   *
   * @param e the player join event.
   */
  @EventHandler(priority = EventPriority.LOW)
  public void onJoin(PlayerJoinEvent e) {
    var player = e.getPlayer();
    var uuid = player.getUniqueId();
    var fakePlayer = fakeLister.getRawFakePlayersByUuid().get(uuid);
    if (fakePlayer == null) {
      return;
    }
    fakePlayer.setPlayer(player);
    handleJoin(fakePlayer);
  }

  private void handleJoin(FakePlayer fakePlayer) {
    fakeLister.getFakePlayers().add(fakePlayer);
    fakeLister.getFakePlayersByUuid().put(fakePlayer.getUuid(), fakePlayer);
    fakeLister.getFakePlayersByName().put(fakePlayer.getName(), fakePlayer);

    var player = fakePlayer.getPlayer();
    SkinApplier.apply(pl, player);
    if (config.getBoolean("hide")) {
      for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
        onlinePlayer.hidePlayer(pl, player);
      }
    }
    onSpawn(player);
    if (config.getBoolean("no-collision")) {
      player.setCollidable(false);
    }
    var consoleSender = Bukkit.getConsoleSender();
    config.getSerializedStringList("join-commands.as-console", player).forEach(c -> {
      Bukkit.dispatchCommand(consoleSender, c);
    });
    config.getSerializedStringList("join-commands.as-fake-player", player).forEach(c -> {
      player.performCommand(c);
    });
    chatting.startChatting(fakePlayer);
    if (config.getBoolean("auto-quit.enable")) {
      int delay = 20 * ThreadLocalRandom.current().nextInt(
          config.getInt("auto-quit.delay.min"),
          config.getInt("auto-quit.delay.max") + 1
      );
      Bukkit.getScheduler().runTaskLater(pl, fakePlayer::remove, delay);
    }
  }

  public void onSpawn(Player fakePlayer) {
    onSpawn(fakePlayer, false);
  }

  public void onSpawn(Player fakePlayer, boolean respawn) {
    if (config.getBoolean("invisibility-effect")) {
      addInvis(fakePlayer);
    }

    if (respawn) {
      var consoleSender = Bukkit.getConsoleSender();
      config.getSerializedStringList("respawn-commands.as-console", fakePlayer).forEach(c -> {
        Bukkit.dispatchCommand(consoleSender, c);
      });
      config.getSerializedStringList("respawn-commands.as-fake-player", fakePlayer).forEach(c -> {
        fakePlayer.performCommand(c);
      });
    }
  }

  private static void addInvis(Player player) {
    player.addPotionEffect(
        new PotionEffect(
            PotionEffectType.INVISIBILITY,
            PotionEffect.INFINITE_DURATION,
            1,
            false,
            false
        )
    );
  }
}
