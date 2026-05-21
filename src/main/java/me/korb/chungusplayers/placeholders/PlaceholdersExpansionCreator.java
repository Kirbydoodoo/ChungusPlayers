/*
 * Copyright 2025 korb. All rights reserved.
 */

package me.korb.chungusplayers.placeholders;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import io.github.miniplaceholders.api.Expansion;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.korb.chungusplayers.faketools.FakeLister;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.Tag;
import org.bukkit.Bukkit;

/**
 * Class used to create a placeholders expansion for the plugin.
 */
@RequiredArgsConstructor(onConstructor_ = {@Inject}, access = AccessLevel.PACKAGE)
@Singleton
public class PlaceholdersExpansionCreator {

  private final FakeLister fakeLister;

  /**
   * Creates an Expansion with placeholders.
   *
   * @return Expansion object with defined placeholders.
   */
  public Expansion createExpansion() {
    return Expansion.builder("rfp")
        .globalPlaceholder("fakeplayers_count", (queue, ctx) -> {
          return Tag.selfClosingInserting(Component.text(fakeLister.getFakePlayers().size()));
        })
        .globalPlaceholder("rfp_player_count_no_fakeplayers", (queue, ctx) -> {
          int fakePlayersCount = fakeLister.getFakePlayers().size();
          int total = Bukkit.getOnlinePlayers().size();
          return Tag.selfClosingInserting(Component.text(total - fakePlayersCount));
        })
        .build();
  }
}
