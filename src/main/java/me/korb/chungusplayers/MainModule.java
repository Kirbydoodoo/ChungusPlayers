/*
 * Copyright 2025 korb. All rights reserved.
 */

package me.korb.chungusplayers;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.google.inject.name.Names;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.korb.chungusplayers.config.ChungusYamlDoc;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;

/**
 * This is the main module of this plugin. It provides some general things for the entire plugin.
 */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public class MainModule extends AbstractModule {

  private final ChungusPlayers pl;

  @Override
  protected void configure() {
    bind(ChungusPlayers.class).toInstance(pl);
    bind(String.class).annotatedWith(Names.named("pluginName")).toInstance(pl.getName());
    bind(ComponentLogger.class).toInstance(pl.getComponentLogger());
  }

  @Provides
  @Singleton
  @Named("nameList")
  public ChungusYamlDoc provideNameList(ChungusPlayers pl) {
    return pl.getNameList();
  }

  @Provides
  @Singleton
  @Named("config")
  public ChungusYamlDoc provideConfig(ChungusPlayers pl) {
    return pl.getConfik();
  }
}
