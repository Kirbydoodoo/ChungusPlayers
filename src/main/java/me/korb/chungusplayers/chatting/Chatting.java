/*
 * Copyright 2025 korb. All rights reserved.
 */

package me.korb.chungusplayers.chatting;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicBoolean;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.korb.chungusplayers.ChungusPlayers;
import me.korb.chungusplayers.config.ChungusYamlDoc;
import me.korb.chungusplayers.fakeplayers.FakePlayer;
import me.korb.chungusplayers.minimessage.MiniMsgAsst;
import org.bukkit.Bukkit;

/**
 * With this class fake players can automatically chat.
 */
@RequiredArgsConstructor(onConstructor_ = {@Inject}, access = AccessLevel.PACKAGE)
@Singleton
public class Chatting {

  private static final int RECENT_CACHE_SIZE = 50;

  @Named("config")
  private final ChungusYamlDoc config;
  private final ChungusPlayers pl;
  private final MiniMsgAsst miniMsgAsst;

  private final List<FakePlayer> chatters = new ArrayList<>();
  private final Deque<String> recentMessages = new ArrayDeque<>();

  /**
   * Forces the fake player to continuously chat if configured so.
   */
  public void startChatting(FakePlayer fakePlayer) {
    if (!config.getBoolean("chatting.enable")) {
      return;
    }
    if (chatters.size() >= config.getInt("chatting.max-chatters")) {
      return;
    }
    AtomicBoolean firstRun = new AtomicBoolean(true);
    int firstDelay = 20 * ThreadLocalRandom.current().nextInt(
        config.getInt("chatting.first-delay.min"),
        config.getInt("chatting.first-delay.max") + 1
    );
    var scheduler = Bukkit.getScheduler();
    scheduler.runTaskLater(pl, new Runnable() {
      @Override
      public void run() {
        if (fakePlayer.isRemoved()) {
          return;
        }
        chatRandomMessage(fakePlayer, firstRun.get());
        chatters.add(fakePlayer);
        scheduler.runTaskLater(pl, () -> {
          chatters.remove(fakePlayer);
        }, 20L * config.getInt("chatting.period"));
        int delay = 20 * ThreadLocalRandom.current().nextInt(
            config.getInt("chatting.delay.min"),
            config.getInt("chatting.delay.max") + 1
        );
        firstRun.compareAndSet(true, false);
        scheduler.runTaskLater(pl, this, delay);
      }
    }, firstDelay);
  }

  private void chatRandomMessage(FakePlayer fakePlayer, boolean firstMessage) {
    var player = fakePlayer.getPlayer();
    String message;

    var firstMessages = config.getOptionalStringList("chatting.first-messages");
    if (firstMessage && firstMessages.isPresent()) {
      message = miniMsgAsst.serializeStringListRandomAsPlainText(firstMessages.get(), player);
    } else {
      message = getUniqueMessage(fakePlayer);
    }

    recentMessages.addLast(message);
    if (recentMessages.size() > RECENT_CACHE_SIZE) {
      recentMessages.removeFirst();
    }
    player.chat(message);
  }

  private String getUniqueMessage(FakePlayer fakePlayer) {
    // Try up to 10 times to get a non-duplicate message
    for (int i = 0; i < 10; i++) {
      String msg;
      if (ThreadLocalRandom.current().nextBoolean()) {
        msg = MessageGenerator.generate();
      } else {
        List<String> messages = config.getStringList("chatting.messages");
        msg = miniMsgAsst.serializeStringListRandomAsPlainText(messages, fakePlayer.getPlayer());
      }
      if (!recentMessages.contains(msg)) {
        return msg;
      }
    }
    // Fallback: always unique from generator
    return MessageGenerator.generate();
  }
}
