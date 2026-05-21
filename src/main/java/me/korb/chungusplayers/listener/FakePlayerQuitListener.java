/*
 * Copyright 2025 korb. All rights reserved.
 */

package me.korb.chungusplayers.listener;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.korb.chungusplayers.faketools.FakeLister;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

/**
 * Listens to player quit events to manage the removal of fake players from the game. This class is
 * responsible for detecting when a fake player leaves the game and performs necessary cleanup
 * actions. It ensures that the fake player's data is appropriately handled upon their exit.
 */
@RequiredArgsConstructor(onConstructor_ = {@Inject}, access = AccessLevel.PACKAGE)
@Singleton
public class FakePlayerQuitListener implements Listener {

  private final FakeLister fakeLister;

  /**
   * Handles the {@link PlayerQuitEvent}. When a player quits, this method checks if the player is a
   * fake player. If so, it proceeds to remove the fake player, performing necessary cleanup
   * operations.
   *
   * @param e the player quit event.
   */
  @EventHandler(priority = EventPriority.LOW)
  public void onQuit(PlayerQuitEvent e) {
    var uuid = e.getPlayer().getUniqueId();
    var fakePlayer = fakeLister.getRawFakePlayersByUuid().get(uuid);
    if (fakePlayer == null) {
      return;
    }
    fakePlayer.remove();
  }
}
