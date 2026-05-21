/*
 * Copyright 2025 korb. All rights reserved.
 */

package me.korb.chungusplayers.autojoin;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import java.util.concurrent.ThreadLocalRandom;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.korb.chungusplayers.ChungusPlayers;
import me.korb.chungusplayers.config.ChungusYamlDoc;
import me.korb.chungusplayers.fakeplayers.FakePlayerManager;
import org.bukkit.Bukkit;

/**
 * Fake player auto join, automatically add fake players.
 */
@RequiredArgsConstructor(onConstructor_ = {@Inject}, access = AccessLevel.PACKAGE)
@Singleton
public class AutoJoin {

  private final ChungusPlayers pl;
  @Named("config")
  private final ChungusYamlDoc config;
  private final FakePlayerManager fakePlayerManager;

  /**
   * Start auto-adding fake players.
   */
  public void startAutoJoin() {
    if (!config.getBoolean("auto-join.enable")) {
      return;
    }
    int startupDelay = 20 * config.getInt("auto-join.startup-delay");
    var scheduler = Bukkit.getScheduler();
    scheduler.runTaskLater(pl, new Runnable() {
      @Override
      public void run() {
        fakePlayerManager.addNumber(1);
        int delay = 20 * ThreadLocalRandom.current().nextInt(
            config.getInt("auto-join.delay.min"),
            config.getInt("auto-join.delay.max") + 1
        );
        // Schedule the next execution(s)
        scheduler.runTaskLater(pl, this, delay);
      }
    }, startupDelay);
  }
}
