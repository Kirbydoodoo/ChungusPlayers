/*
 * Copyright 2025 korb. All rights reserved.
 */

package me.korb.chungusplayers;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Key;
import com.google.inject.name.Names;
import io.github.miniplaceholders.api.Expansion;
import lombok.Getter;
import lombok.SneakyThrows;
import me.korb.chungusplayers.autojoin.AutoJoin;
import me.korb.chungusplayers.bytecodeedit.BytecodeEditingRegistrar;
import me.korb.chungusplayers.command.CommandsRegistrar;
import me.korb.chungusplayers.config.ConfigModule;
import me.korb.chungusplayers.config.ChungusYamlDoc;
import me.korb.chungusplayers.config.ChungusYamlDocFactory;
import me.korb.chungusplayers.fakeplayers.FakePlayerManager;
import me.korb.chungusplayers.fakeplayers.FakePlayerPhysics;
import me.korb.chungusplayers.fakeplayers.FakePlayersModule;
import me.korb.chungusplayers.listener.ListenersRegistrar;
import me.korb.chungusplayers.placeholders.PlaceholdersModule;
import me.korb.chungusplayers.vault.VaultIntegration;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * The main class of this plugin. It creates the injector, loads up all the needed processes and
 * creates the config files.
 */
public class ChungusPlayers extends JavaPlugin {

  private Injector injector;
  @Getter
  private ChungusYamlDoc confik;
  @Getter
  private ChungusYamlDoc nameList;

  @Override
  public org.bukkit.command.PluginCommand getCommand(String name) {
    // Paper plugins throw UnsupportedOperationException from getCommand.
    // Return null so Lamp falls back to registering via the command map.
    try {
      return super.getCommand(name);
    } catch (UnsupportedOperationException e) {
      return null;
    }
  }

  @SneakyThrows
  @Override
  public void onEnable() {
    injector = Guice.createInjector(
        new MainModule(this),
        new ConfigModule(),
        new FakePlayersModule(),
        new PlaceholdersModule()
    );

    var configFactory = injector.getInstance(ChungusYamlDocFactory.class);
    confik = configFactory.create("config.yml", true);
    nameList = configFactory.create("name-list.yml", false);
    injector.getInstance(BytecodeEditingRegistrar.class).registerBytecodeEditions();
    injector.getInstance(Key.get(Expansion.class, Names.named("placeholdersExpansion")))
        .register();
    injector.getInstance(VaultIntegration.class).setupPermissions();
    injector.getInstance(ListenersRegistrar.class).registerListeners();
    injector.getInstance(CommandsRegistrar.class).registerCommands();

    injector.getInstance(AutoJoin.class).startAutoJoin();
    injector.getInstance(FakePlayerPhysics.class).start();
  }

  @Override
  public void onDisable() {
    if (injector == null) return;
    injector.getInstance(FakePlayerPhysics.class).stop();
    injector.getInstance(FakePlayerManager.class).removeAll();
  }
}
