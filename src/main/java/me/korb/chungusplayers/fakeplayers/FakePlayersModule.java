/*
 * Copyright 2025 korb. All rights reserved.
 */

package me.korb.chungusplayers.fakeplayers;

import com.google.inject.AbstractModule;
import com.google.inject.assistedinject.FactoryModuleBuilder;

/**
 * Module for installing fake player factory.
 */
public class FakePlayersModule extends AbstractModule {

  @Override
  protected void configure() {
    install(new FactoryModuleBuilder()
        .implement(FakePlayer.class, FakePlayerImpl.class)
        .build(FakePlayerFactory.class));
  }
}
