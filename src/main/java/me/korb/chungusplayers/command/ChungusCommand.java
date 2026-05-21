/*
 * Copyright 2025 korb. All rights reserved.
 */

package me.korb.chungusplayers.command;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import java.io.IOException;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.korb.chungusplayers.config.ChungusYamlDoc;
import me.korb.chungusplayers.fakeplayers.FakePlayerManager;
import me.korb.chungusplayers.faketools.FakeLister;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import org.bukkit.entity.Player;
import revxrsal.commands.annotation.Command;
import revxrsal.commands.annotation.DefaultFor;
import revxrsal.commands.annotation.Subcommand;
import revxrsal.commands.bukkit.BukkitCommandActor;
import revxrsal.commands.bukkit.annotation.CommandPermission;
import revxrsal.commands.util.Either;

/**
 * The main command of the plugin.
 */
@Command("cpl")
@CommandPermission("chungusplayers.admin")
@RequiredArgsConstructor(onConstructor_ = {@Inject}, access = AccessLevel.PACKAGE)
public class ChungusCommand {

  private static final MiniMessage MM = MiniMessage.miniMessage();
  private static final String PREFIX = "<gradient:#ff6b6b:#feca57><bold>ChungusPlayers</bold></gradient> <dark_gray>» </dark_gray>";

  @Named("config")
  private final ChungusYamlDoc config;
  private final ComponentLogger logger;
  private final FakeLister fakeLister;
  private final FakePlayerManager fakePlayerManager;

  private void msg(BukkitCommandActor actor, String message) {
    actor.getSender().sendMessage(MM.deserialize(PREFIX + message));
  }

  @DefaultFor("cpl")
  public void help(BukkitCommandActor actor) {
    actor.getSender().sendMessage(MM.deserialize(String.join("\n",
        "",
        PREFIX + "<gray>v1.0.0",
        "",
        " <yellow>Commands:",
        " <white>/cpl add <name|number></white> <dark_gray>─</dark_gray> <gray>Add fake player(s)",
        " <white>/cpl remove <name|number|all></white> <dark_gray>─</dark_gray> <gray>Remove fake player(s)",
        " <white>/cpl list</white> <dark_gray>─</dark_gray> <gray>List online fake players",
        " <white>/cpl setspawn</white> <dark_gray>─</dark_gray> <gray>Set fake player spawn point",
        " <white>/cpl reload</white> <dark_gray>─</dark_gray> <gray>Reload configuration",
        ""
    )));
  }

  @Subcommand("list")
  public void list(BukkitCommandActor actor) {
    var names = fakeLister.getFakePlayersByName().keySet();
    int count = names.size();
    int max = config.getInt("max-fake-players");

    if (names.isEmpty()) {
      msg(actor, "<gray>No fake players online. <dark_gray>(<white>" + count + "</white>/<white>" + max + "</white>)");
    } else {
      msg(actor, "<gray>Online <dark_gray>(<white>" + count + "</white>/<white>" + max + "</white>)<dark_gray>: <white>" +
          String.join("<dark_gray>, </dark_gray><white>", names));
    }
  }

  @Subcommand("setspawn")
  public void setSpawn(BukkitCommandActor actor) {
    Player player = actor.requirePlayer();
    try {
      config.set("spawn-location", player.getLocation());
      config.save();
      msg(actor, "<green>Set spawn location to your current position.");
    } catch (IOException e) {
      msg(actor, "<red>Failed to save spawn location! Check console.");
      logger.error("Error while setting spawn location in config!", e);
    }
  }

  @Subcommand("reload")
  public void reload(BukkitCommandActor actor) {
    try {
      config.reload();
      msg(actor, "<green>Config reloaded.");
    } catch (IOException e) {
      msg(actor, "<red>Failed to reload config! Check console.");
      logger.error("Error while config was reloading!", e);
    }
  }

  @Subcommand("add")
  public void add(BukkitCommandActor actor, Either<Integer, String> numberOrName) {
    var fakePlayersNumber = fakeLister.getRawFakePlayers().size();
    var maxFakePlayers = config.getInt("max-fake-players");
    numberOrName.ifFirst(number -> {
      if ((number + fakePlayersNumber) > maxFakePlayers) {
        msg(actor, "<red>Cannot add — would exceed max <white>(" + maxFakePlayers + ")</white>.");
      } else {
        fakePlayerManager.addNumber(number);
        msg(actor, "<green>Adding <white>" + number + "</white> fake player(s).");
      }
    }).ifSecond(name -> {
      if (fakePlayersNumber >= maxFakePlayers) {
        msg(actor, "<red>Cannot add — max reached <white>(" + maxFakePlayers + ")</white>.");
      } else if (fakeLister.getRawFakePlayersByName().containsKey(name)) {
        msg(actor, "<red>Fake player <white>" + name + "</white> already exists!");
      } else {
        fakePlayerManager.add(name);
        msg(actor, "<green>Added <white>" + name + "</white>.");
      }
    });
  }

  @Subcommand("remove")
  public void remove(BukkitCommandActor actor, Either<Integer, String> numberOrName) {
    numberOrName.ifFirst(number -> {
      fakePlayerManager.removeNumber(number);
      msg(actor, "<green>Removing <white>" + number + "</white> fake player(s).");
    }).ifSecond(name -> {
      if ("all".equals(name)) {
        fakePlayerManager.removeAll();
        msg(actor, "<green>Removed all fake players.");
        return;
      }
      if (fakeLister.getRawFakePlayersByName().containsKey(name)) {
        fakePlayerManager.remove(name);
        msg(actor, "<green>Removed <white>" + name + "</white>.");
      } else {
        msg(actor, "<red>No fake player named <white>" + name + "</white>.");
      }
    });
  }
}
