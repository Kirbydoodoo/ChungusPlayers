/*
 * Copyright 2025 korb. All rights reserved.
 */

package me.korb.chungusplayers.config;

import com.google.inject.AbstractModule;
import com.google.inject.assistedinject.FactoryModuleBuilder;

public class ConfigModule extends AbstractModule {

  @Override
  protected void configure() {
    install(new FactoryModuleBuilder().build(ChungusYamlDocFactory.class));
  }
}
