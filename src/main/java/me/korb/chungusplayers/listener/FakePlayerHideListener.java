/*
 * Copyright 2025 korb. All rights reserved.
 */

package me.korb.chungusplayers.listener;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.korb.chungusplayers.ChungusPlayers;
import me.korb.chungusplayers.config.ChungusYamlDoc;
import me.korb.chungusplayers.faketools.FakeLister;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

/**
 * Handles visibility of fake players during player join events. It ensures that real players, upon
 * joining the server, do not see fake players if the config is set to hide them. This listener
 * checks the configuration and acts accordingly, maintaining the intended visibility of fake
 * players.
 */
@RequiredArgsConstructor(onConstructor_ = {@Inject}, access = AccessLevel.PACKAGE)
@Singleton
public class FakePlayerHideListener implements Listener {

  private final ChungusPlayers pl;
  private final FakeLister fakeLister;
  @Named("config")
  private final ChungusYamlDoc config;

  /**
   * Handles the {@link PlayerJoinEvent}. When a player joins, this method checks the configuration.
   * If hiding fake players is enabled, it hides all fake players from the newly joined real player,
   * unless the joining player is a fake player.
   *
   * @param e the {@link PlayerJoinEvent} event that is occurring.
   */
  @EventHandler(priority = EventPriority.LOWEST)
  public void onJoin(PlayerJoinEvent e) {
    if (!config.getBoolean("hide")) {
      return;
    }
    var player = e.getPlayer();
    if (fakeLister.isFakePlayer(player.getUniqueId())) {
      return;
    }
    fakeLister.getFakePlayers().forEach(fakePlayer -> {
      player.hidePlayer(pl, fakePlayer.getPlayer());
    });
  }
}
