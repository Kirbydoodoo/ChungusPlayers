/*
 * Copyright 2025 korb. All rights reserved.
 */

package me.korb.chungusplayers.bytecodeedit;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import net.bytebuddy.agent.ByteBuddyAgent;

/**
 * Responsible for registering bytecode modifications.
 */
@RequiredArgsConstructor(onConstructor_ = {@Inject}, access = AccessLevel.PACKAGE)
@Singleton
public class BytecodeEditingRegistrar {

  private final SecretClasser secretClasser;
  private final LoginListenerEditor loginListenerEditor;

  /**
   * Initiates all bytecode modifications.
   */
  public void registerBytecodeEditions() {
    ByteBuddyAgent.install();
    secretClasser.createSecretClass();
    loginListenerEditor.startEditing();
  }
}
