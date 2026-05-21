/*
 * Copyright 2025 korb. All rights reserved.
 */

package me.korb.chungusplayers.fakeplayers;

import java.nio.charset.StandardCharsets;
import java.util.UUID;
import lombok.experimental.UtilityClass;

/**
 * Utility class with the purpose of creating distinct UUIDS for fakeplayers. Similar to
 * Minecraft's {@code net.minecraft.core.UUIDUtil}.
 */
@UtilityClass
public class FakePlayerUuidUtil {

  /**
   * Will be used like ReallyFakePlayer:nickname in the creation of a UUID via bytes from the
   * string, since it uses set bytes, the UUID gotten is always the same as long as the nickname is
   * the same. It functions similar to Minecraft's {@code net.minecraft.core.UUIDUtil}, but gives
   * different UUIDs.
   */
  public final String UUID_PREFIX_FAKE_PLAYER = "ReallyFakePlayer:";

  /**
   * Creates a UUID for a fake player. Different from existing minecraft offline/online UUIDs.
   *
   * @param nickname Name of a fake player
   * @return UUID for a fake player.
   */
  public UUID createFakePlayerUuid(String nickname) {
    return UUID.nameUUIDFromBytes((UUID_PREFIX_FAKE_PLAYER + nickname)
        .getBytes(StandardCharsets.UTF_8)
    );
  }
}
