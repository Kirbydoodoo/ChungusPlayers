/*
 * Copyright 2025 korb. All rights reserved.
 */

package me.korb.chungusplayers.listener;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.korb.chungusplayers.ChungusPlayers;
import org.bukkit.Bukkit;

/**
 * Class responsible for registering various event listeners related to fake player management. This
 * class holds references to different listener objects and provides a method to register all these
 * listeners with the Bukkit plugin manager. Each listener handles specific aspects of fake player
 * interaction within the game.
 */
@RequiredArgsConstructor(onConstructor_ = {@Inject}, access = AccessLevel.PACKAGE)
@Singleton
public class ListenersRegistrar {

  private final ChungusPlayers pl;

  private final FakePlayerJoinListener fakePlayerJoinListener;
  private final FakePlayerLoginListener fakePlayerLoginListener;
  private final FakePlayerRespawnListener fakePlayerRespawnListener;
  private final FakePlayerGuardingListener fakePlayerGuardingListener;
  private final CommandBlockerListener commandBlockerListener;
  private final FakePlayerQuitListener fakePlayerQuitListener;
  private final WelcomeListener welcomeListener;
  private final SpawnLocationListener spawnLocationListener;
  private final FakePlayerHideListener fakePlayerHideListener;
  private final PlayerKickListener playerKickListener;
  private final FakePlayerKnockbackListener fakePlayerKnockbackListener;

  /**
   * Registers all listeners with the Bukkit plugin manager. This method ensures that each listener
   * is activated and begins receiving the events they are designed to handle.
   */
  public void registerListeners() {
    var pluginManager = Bukkit.getPluginManager();
    pluginManager.registerEvents(fakePlayerJoinListener, pl);
    pluginManager.registerEvents(fakePlayerRespawnListener, pl);
    pluginManager.registerEvents(fakePlayerGuardingListener, pl);
    pluginManager.registerEvents(commandBlockerListener, pl);
    pluginManager.registerEvents(spawnLocationListener, pl);
    pluginManager.registerEvents(fakePlayerQuitListener, pl);
    pluginManager.registerEvents(fakePlayerHideListener, pl);
    pluginManager.registerEvents(fakePlayerLoginListener, pl);
    pluginManager.registerEvents(welcomeListener, pl);
    pluginManager.registerEvents(playerKickListener, pl);
    pluginManager.registerEvents(fakePlayerKnockbackListener, pl);
  }
}
