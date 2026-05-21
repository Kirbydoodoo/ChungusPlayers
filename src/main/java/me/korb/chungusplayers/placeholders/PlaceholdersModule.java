/*
 * Copyright 2025 korb. All rights reserved.
 */

package me.korb.chungusplayers.placeholders;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import io.github.miniplaceholders.api.Expansion;

/**
 * Guice module for providing instances of placeholder expansions.
 */
public class PlaceholdersModule extends AbstractModule {

  /**
   * Provides a singleton instance of the standard placeholders expansion.
   *
   * @param creator The creator object responsible for generating the placeholders expansion.
   * @return An Expansion instance representing the standard placeholders.
   */
  @Provides
  @Singleton
  @Named("placeholdersExpansion")
  public Expansion providePlaceholdersExpansion(PlaceholdersExpansionCreator creator) {
    return creator.createExpansion();
  }

  /**
   * Provides a singleton instance of the internal placeholders expansion.
   *
   * @param creator The creator object responsible for generating the internal placeholders
   *                expansion.
   * @return An Expansion instance representing the internal placeholders.
   */
  @Provides
  @Singleton
  @Named("internalPlaceholdersExpansion")
  public Expansion provideIntlPlaceholdersExpansion(IntlPlaceholdersExpansionCreator creator) {
    return creator.createExpansion();
  }
}
