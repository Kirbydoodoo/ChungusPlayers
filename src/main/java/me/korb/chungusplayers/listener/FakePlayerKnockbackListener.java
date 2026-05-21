package me.korb.chungusplayers.listener;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.korb.chungusplayers.config.ChungusYamlDoc;
import me.korb.chungusplayers.fakeplayers.FakePlayerPhysics;
import me.korb.chungusplayers.faketools.FakeLister;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.util.Vector;

/**
 * Applies knockback to fake players when they are hit.
 */
@RequiredArgsConstructor(onConstructor_ = {@Inject}, access = AccessLevel.PACKAGE)
@Singleton
public class FakePlayerKnockbackListener implements Listener {

  private final FakeLister fakeLister;
  private final FakePlayerPhysics physics;
  @Named("config")
  private final ChungusYamlDoc config;

  @EventHandler(priority = EventPriority.HIGHEST)
  public void onDamage(EntityDamageByEntityEvent e) {
    if (!(e.getEntity() instanceof Player victim)) {
      return;
    }
    if (!fakeLister.isFakePlayer(victim.getUniqueId())) {
      return;
    }
    if (config.getBoolean("invulnerable")) {
      e.setDamage(0);
    }
    var damager = e.getDamager();
    Vector direction = victim.getLocation().toVector()
        .subtract(damager.getLocation().toVector())
        .normalize();
    Vector knockback = new Vector(direction.getX() * 0.4, 0.36, direction.getZ() * 0.4);
    physics.applyKnockback(victim.getUniqueId(), knockback);
  }
}
