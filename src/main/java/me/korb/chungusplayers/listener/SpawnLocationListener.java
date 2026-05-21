/*
 * Copyright 2025 korb. All rights reserved.
 */

package me.korb.chungusplayers.listener;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.korb.chungusplayers.config.ChungusYamlDoc;
import me.korb.chungusplayers.faketools.FakeLister;
import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.spigotmc.event.player.PlayerSpawnLocationEvent;

/**
 * Sets spawn location from config for fake players.
 */
@RequiredArgsConstructor(onConstructor_ = {@Inject}, access = AccessLevel.PACKAGE)
@Singleton
public class SpawnLocationListener implements Listener {

  private final FakeLister fakeLister;
  @Named("config")
  private final ChungusYamlDoc config;

  /**
   * Listens to PlayerSpawnLocationEvent, if a fake player then change spawn location to the one
   * from config if it's present.
   *
   * @param e the PlayerSpawnLocationEvent
   */
  @EventHandler(priority = EventPriority.HIGHEST)
  public void onSpawnLocation(PlayerSpawnLocationEvent e) {
    if (!fakeLister.isFakePlayer(e.getPlayer().getUniqueId())) {
      return;
    }

    var configSpawnLocation = config.getAsOptional("spawn-location", Location.class);
    if (configSpawnLocation.isPresent()) {
      e.setSpawnLocation(configSpawnLocation.get());
    }
  }
}
