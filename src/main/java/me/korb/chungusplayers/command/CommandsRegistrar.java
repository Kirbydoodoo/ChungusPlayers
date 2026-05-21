/*
 * Copyright 2025 korb. All rights reserved.
 */

package me.korb.chungusplayers.command;

import com.google.inject.Inject;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.korb.chungusplayers.ChungusPlayers;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import revxrsal.commands.bukkit.BukkitCommandHandler;

/**
 * Class that's used for registering commands of this plugin. Used only once.
 */
@RequiredArgsConstructor(onConstructor_ = {@Inject}, access = AccessLevel.PACKAGE)
public class CommandsRegistrar {

  private final ChungusPlayers pl;

  private final ChungusCommand chungusCommand;

  /**
   * Registers commands of this plugin.
   */
  public void registerCommands() {
    BukkitCommandHandler handler = BukkitCommandHandler.create(pl);
    handler.register(chungusCommand);
  }
}
