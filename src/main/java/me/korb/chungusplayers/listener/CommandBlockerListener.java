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
import me.korb.chungusplayers.util.PermUtils;
import net.kyori.adventure.text.Component;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

/**
 * Makes blocking commands having fakeplayers names real.
 */
@RequiredArgsConstructor(onConstructor_ = {@Inject}, access = AccessLevel.PACKAGE)
@Singleton
public class CommandBlockerListener implements Listener {

  private final FakeLister fakeLister;
  @Named("pluginName")
  private final String pluginName;
  @Named("config")
  private final ChungusYamlDoc config;

  /**
   * Listens to PlayerCommandPreprocessEvent and blocks commands containing names of online fake
   * players if configured so.
   *
   * @param e the PlayerCommandPreprocessEvent event.
   */
  @EventHandler(priority = EventPriority.HIGHEST)
  public void onPlayerCommand(PlayerCommandPreprocessEvent e) {
    var player = e.getPlayer();
    if (!config.getBoolean("block-interaction.enable")
        || PermUtils.hasPermission("interaction", player)) {
      return;
    }
    String command = e.getMessage().toLowerCase();
    if (command.startsWith("/rfp") || command.startsWith("/" + pluginName + ":rfp")) {
      return;
    }
    for (String fakePlayerName : fakeLister.getRawFakePlayersByName().keySet()) {
      fakePlayerName = fakePlayerName.toLowerCase();
      if (command.contains(" " + fakePlayerName + " ")
          || command.endsWith(" " + fakePlayerName)) {
        e.setCancelled(true);
        Component blockMessage = config.getComponent("block-interaction.message", player);
        player.sendMessage(blockMessage);
      }
    }
  }
}
