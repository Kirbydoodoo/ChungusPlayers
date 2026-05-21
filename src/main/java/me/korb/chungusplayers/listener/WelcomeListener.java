/*
 * Copyright 2025 korb. All rights reserved.
 */

package me.korb.chungusplayers.listener;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.korb.chungusplayers.ChungusPlayers;
import me.korb.chungusplayers.config.ChungusYamlDoc;
import me.korb.chungusplayers.fakeplayers.FakePlayer;
import me.korb.chungusplayers.faketools.FakeLister;
import me.korb.chungusplayers.minimessage.MiniMsgAsst;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.scheduler.BukkitRunnable;

/**
 * Class used for forcing fakeplayers to welcome incoming players.
 */
@RequiredArgsConstructor(onConstructor_ = {@Inject}, access = AccessLevel.PACKAGE)
@Singleton
public class WelcomeListener implements Listener {

  @Named("config")
  private final ChungusYamlDoc config;
  private final FakeLister fakeLister;
  private final ChungusPlayers pl;
  private final MiniMsgAsst miniMsgAsst;

  private final List<String> welcomed = new ArrayList<>();
  private final List<FakePlayer> welcomers = new ArrayList<>();

  /**
   * Listens to PlayerJoinEvent and gets some random fake player to welcome them if configured so.
   *
   * @param e the PlayerJoinEvent.
   */
  @EventHandler(priority = EventPriority.LOWEST)
  public void welcomeOnJoin(PlayerJoinEvent e) {
    if (!config.getBoolean("welcome.enable")) {
      return;
    }
    var fakePlayers = fakeLister.getFakePlayers();
    if (fakePlayers.isEmpty()) {
      return;
    }
    if (welcomers.size() >= config.getInt("welcome.max-welcomers")) {
      return;
    }
    var player = e.getPlayer();
    var name = player.getName();
    if (welcomed.contains(name)) {
      return;
    } else {
      welcomed.add(name);
      new BukkitRunnable() {
        @Override
        public void run() {
          welcomed.remove(name);
        }
      }.runTaskLater(pl, 20L * config.getInt("welcome.frequency"));
    }
    if (ThreadLocalRandom.current().nextInt(100) > config.getInt("welcome.chance")) {
      return;
    }
    int delay = 20 * ThreadLocalRandom.current().nextInt(
        config.getInt("welcome.delay.min"),
        config.getInt("welcome.delay.max") + 1
    );
    var scheduler = Bukkit.getScheduler();
    scheduler.runTaskLater(pl, () -> {
      // Better safe than sorry
      if (!player.isOnline()) {
        return;
      }
      // Double check is important here, we want before/after
      if (fakePlayers.isEmpty()) {
        return;
      }
      var upForGrabsFakePlayers = new ArrayList<>(fakePlayers);
      var possibleSelfFakePlayer = fakeLister.getFakePlayersByName().get(player.getName());
      if (possibleSelfFakePlayer != null) {
        upForGrabsFakePlayers.remove(possibleSelfFakePlayer);
      }
      upForGrabsFakePlayers.removeAll(welcomers);
      if (upForGrabsFakePlayers.isEmpty()) {
        return;
      }
      var fakePlayer = upForGrabsFakePlayers.get(ThreadLocalRandom.current()
          .nextInt(upForGrabsFakePlayers.size()));
      var fakePlayerBukkit = fakePlayer.getPlayer();
      var messages = player.hasPlayedBefore()
          ? config.getStringList("welcome.rejoin-messages")
          : config.getStringList("welcome.first-join-messages");
      var message = miniMsgAsst.serializeStringListRandomAsPlainText(messages, fakePlayerBukkit,
          player);
      fakePlayerBukkit.chat(message);
      welcomers.add(fakePlayer);
      scheduler.runTaskLater(pl, () -> {
        welcomers.remove(fakePlayer);
      }, 20L * config.getInt("welcome.period"));
    }, delay);
  }
}
