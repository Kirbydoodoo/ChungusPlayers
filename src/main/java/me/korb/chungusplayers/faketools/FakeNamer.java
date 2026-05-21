/*
 * Copyright 2025 korb. All rights reserved.
 */

package me.korb.chungusplayers.faketools;

import com.google.common.collect.ImmutableList;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import java.util.concurrent.ThreadLocalRandom;
import lombok.Getter;
import me.korb.chungusplayers.config.ChungusYamlDoc;

/**
 * A singleton class responsible for generating fake names. This class relies on {@link FakeLister}
 * to ensure uniqueness of names among fake players. It also uses {NameListYml} to retrieve and
 * store a list of names.
 */
@Singleton
public class FakeNamer {

  private final FakeLister fakeLister;
  @Getter
  private final ImmutableList<String> names;

  @Inject
  FakeNamer(@Named("nameList") ChungusYamlDoc nameList, FakeLister fakeLister) {
    this.fakeLister = fakeLister;
    names = ImmutableList.copyOf(nameList.getStringList("names"));

    int maxFakePlayers = nameList.getInt("max-fake-players");
    if (maxFakePlayers > names.size()) {
      throw new IllegalStateException("Number of names in name-list.yml must not be less "
          + "than max-fake-players in config.yml!");
    }
  }

  /**
   * Retrieves a random, unique name from the list of names. This method ensures that the returned
   * name is not already used by any existing fake player.
   *
   * @return a unique random name as a {@link String}.
   */
  public String getRandomName() {
    var rawFakePlayersByName = fakeLister.getRawFakePlayersByName();
    String name;
    do {
      name = names.get(ThreadLocalRandom.current().nextInt(names.size()));
    } while (rawFakePlayersByName.containsKey(name));
    return name;
  }
}
