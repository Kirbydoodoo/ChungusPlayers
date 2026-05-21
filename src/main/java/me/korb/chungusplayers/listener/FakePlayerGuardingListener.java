/*
 * Copyright 2025 korb. All rights reserved.
 */

package me.korb.chungusplayers.listener;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import io.papermc.paper.event.player.ChatEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.korb.chungusplayers.faketools.FakeLister;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerPreLoginEvent;
import org.bukkit.event.player.PlayerPreLoginEvent.Result;

/**
 * Listens to various player-related events to protect the integrity of fake players managed by the
 * server. This class intervenes in certain events to ensure that actions by other plugins or
 * processes do not inappropriately affect fake players. It operates by cancelling or un-cancelling
 * specific events based on the fake player status.
 */
@RequiredArgsConstructor(onConstructor_ = {@Inject}, access = AccessLevel.PACKAGE)
@Singleton
public class FakePlayerGuardingListener implements Listener {

  private final FakeLister fakeLister;

  /**
   * Handles the {@link ChatEvent}. If the event is cancelled and the player is a fake player, this
   * method un-cancels the event, allowing the fake player to chat.
   *
   * @param e the {@link ChatEvent} event that is occurring.
   */
  @EventHandler(priority = EventPriority.HIGHEST)
  public void onPlayerChat(ChatEvent e) {
    if (e.isCancelled() && fakeLister.isFakePlayer(e.getPlayer().getUniqueId())) {
      e.setCancelled(false);
    }
  }

  /**
   * Handles the {@link PlayerCommandPreprocessEvent}. If the event is cancelled and the player is a
   * fake player, this method un-cancels the event, allowing the fake player to process commands.
   *
   * @param e the {@link PlayerCommandPreprocessEvent} event that is occurring.
   */
  @EventHandler(priority = EventPriority.HIGHEST)
  public void onPlayerCommand(PlayerCommandPreprocessEvent e) {
    if (e.isCancelled() && fakeLister.isFakePlayer(e.getPlayer().getUniqueId())) {
      e.setCancelled(false);
    }
  }

  /**
   * Handles the {@link PlayerKickEvent}. If the event is not cancelled and the player is a fake
   * player, this method cancels the event, preventing the fake player from being kicked.
   *
   * @param e the {@link PlayerKickEvent} event that is occurring.
   */
  @EventHandler(priority = EventPriority.HIGHEST)
  public void onPlayerKick(PlayerKickEvent e) {
    if (!e.isCancelled() && fakeLister.isFakePlayer(e.getPlayer().getUniqueId())) {
      e.setCancelled(true);
    }
  }

  /**
   * Handles the {@link PlayerLoginEvent}. If the result is not ALLOWED and the player is a fake
   * player, this method alters the result to ALLOWED, permitting the fake player to log in.
   *
   * @param e the {@link PlayerLoginEvent} event that is occurring.
   */
  @EventHandler(priority = EventPriority.HIGHEST)
  public void onPlayerLogin(PlayerLoginEvent e) {
    if (!(e.getResult() == PlayerLoginEvent.Result.ALLOWED)
        && fakeLister.isFakePlayer(e.getPlayer().getUniqueId())) {
      e.allow();
    }
  }

  /**
   * Handles the {@link PlayerPreLoginEvent}. If the login result is not ALLOWED and the player is
   * identified as a fake player, this method changes the result to ALLOWED, allowing the fake
   * player's pre-login process.
   *
   * @param e the {@link PlayerPreLoginEvent} that is occurring.
   */
  @EventHandler(priority = EventPriority.HIGHEST)
  public void onPlayerPreLogin(PlayerPreLoginEvent e) {
    if (!(e.getResult() == PlayerPreLoginEvent.Result.ALLOWED)
        && fakeLister.isFakePlayer(e.getUniqueId())) {
      e.allow();
    }
  }

  /**
   * Handles the {@link AsyncPlayerPreLoginEvent}. If the login result is not ALLOWED and the player
   * is identified as a fake player, this method changes the result to ALLOWED, allowing the fake
   * player's pre-login process.
   *
   * @param e the {@link AsyncPlayerPreLoginEvent} that is occurring.
   */
  @EventHandler(priority = EventPriority.HIGHEST)
  public void onPlayerAsyncPreLogin(AsyncPlayerPreLoginEvent e) {
    if (!(e.getResult() == Result.ALLOWED)
        && fakeLister.isFakePlayer(e.getUniqueId())) {
      e.allow();
    }
  }
}
