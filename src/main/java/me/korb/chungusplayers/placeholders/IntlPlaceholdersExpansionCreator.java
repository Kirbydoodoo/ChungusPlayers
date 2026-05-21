/*
 * Copyright 2025 korb. All rights reserved.
 */

package me.korb.chungusplayers.placeholders;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import io.github.miniplaceholders.api.Expansion;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.Tag;
import org.bukkit.entity.Player;

/**
 * Class used to create an 'internal' placeholders expansion for the plugin.
 */
@RequiredArgsConstructor(onConstructor_ = {@Inject}, access = AccessLevel.PACKAGE)
@Singleton
public class IntlPlaceholdersExpansionCreator {

  /**
   * Creates an 'internal' Expansion with placeholders.
   *
   * @return Expansion object with defined placeholders.
   */
  public Expansion createExpansion() {
    return Expansion.builder("internal")
        .audiencePlaceholder(Player.class, "player_name", (player, queue, ctx) -> {
          return getPlayerNameTag(player);
        })
        .relationalPlaceholder(Player.class, "1_player_name", (player, otherPlayer, queue, ctx) -> {
          return getPlayerNameTag(player);
        })
        .relationalPlaceholder(Player.class, "2_player_name", (player, otherPlayer, queue, ctx) -> {
          return getPlayerNameTag(otherPlayer);
        })
        .build();
  }

  static Tag getPlayerNameTag(Player player) {
    return Tag.selfClosingInserting(Component.text(player.getName()));
  }
}
