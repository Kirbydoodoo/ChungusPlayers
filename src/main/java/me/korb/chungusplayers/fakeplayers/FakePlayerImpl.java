/*
 * Copyright 2025 korb. All rights reserved.
 */

package me.korb.chungusplayers.fakeplayers;

import com.google.inject.assistedinject.Assisted;
import com.google.inject.assistedinject.AssistedInject;
import com.google.inject.name.Named;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import me.marlester.mcbotlib.BotSession;
import me.marlester.mcbotlib.BotSettings;
import me.korb.chungusplayers.ChungusPlayers;
import me.korb.chungusplayers.config.ChungusYamlDoc;
import me.korb.chungusplayers.faketools.FakeLister;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

@RequiredArgsConstructor(onConstructor_ = {@AssistedInject}, access = AccessLevel.PACKAGE)
class FakePlayerImpl implements FakePlayer {

  private final FakeLister fakeLister;
  @Named("config")
  private final ChungusYamlDoc config;
  private final ChungusPlayers pl;
  private final ComponentLogger logger;

  @Getter
  @Assisted
  private final String name;
  @Getter
  private UUID uuid;
  @Getter
  private UUID key;
  @Getter
  private BotSession client;
  @Getter
  @Setter
  private Player player;
  @Getter
  private boolean removed;

  public void join() {
    if (removed) {
      return;
    }
    // LoginListenerAsm.java takes part in applying this uuid further
    uuid = FakePlayerUuidUtil.createFakePlayerUuid(name);
    fakeLister.getRawFakePlayers().add(this);
    fakeLister.getRawFakePlayersByName().put(name, this);
    fakeLister.getRawFakePlayersByUuid().put(uuid, this);
    var fakePlayerUuidsByKey = fakeLister.getFakePlayerUuidsByKey();
    do {
      // Ain't no way they can crack this key
      key = UUID.randomUUID();
    } while (fakePlayerUuidsByKey.containsKey(key));
    fakePlayerUuidsByKey.put(key, uuid);
    String host = config.getOptionalString("join-ip").orElse("localhost");
    int port = config.getOptionalInt("join-port").orElse(Bukkit.getPort());
    client = new BotSession(name, host, port, BotSettings.builder()
        .renderDistance(config.getInt("render-distance"))
        .build());
    client.addListener(new FakePlayerSessionAdapter(this, key));
    client.connect();
    Bukkit.getScheduler().runTaskLater(pl, () -> {
      if (!removed && player == null) {
        logger.error("Fake player " + name
            + " doesn't seem to show any life signs after ~30 seconds,"
            + " meaning he didn't join/quit correctly! Aborting!");
        remove();
      }
    }, 30 * 20);
  }

  public void remove() {
    if (removed) {
      return;
    }
    if (!Bukkit.getServer().isStopping()) {
      client.disconnect("Removed");
    }
    fakeLister.removeFakePlayerFromAllMaps(this);
    removed = true;
  }
}
