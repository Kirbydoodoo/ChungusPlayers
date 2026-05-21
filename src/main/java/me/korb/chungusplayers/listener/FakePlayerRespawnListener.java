package me.korb.chungusplayers.listener;

import com.destroystokyo.paper.event.player.PlayerPostRespawnEvent;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.korb.chungusplayers.faketools.FakeLister;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

@RequiredArgsConstructor(onConstructor_ = {@Inject}, access = AccessLevel.PACKAGE)
@Singleton
public class FakePlayerRespawnListener implements Listener {

  private final FakeLister fakeLister;
  private final FakePlayerJoinListener joinListener;

  @EventHandler
  public void onRespawn(PlayerPostRespawnEvent e) {
    var player = e.getPlayer();
    var fakePlayer = fakeLister.getRawFakePlayersByUuid().get(player.getUniqueId());
    if (fakePlayer == null) {
      return;
    }
    joinListener.onSpawn(player, true);
  }
}
