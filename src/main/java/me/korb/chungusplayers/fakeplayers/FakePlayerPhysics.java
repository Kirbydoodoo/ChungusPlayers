package me.korb.chungusplayers.fakeplayers;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import me.korb.chungusplayers.ChungusPlayers;
import me.korb.chungusplayers.config.ChungusYamlDoc;
import me.korb.chungusplayers.faketools.FakeLister;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Simulates physics (gravity + knockback) for fake players by tracking velocity
 * and teleporting them each tick. The bot client confirms teleports, making
 * movement stick server-side.
 */
@Singleton
public class FakePlayerPhysics {

  private static final double GRAVITY = -0.08;
  private static final double DRAG = 0.98;
  private static final double STOP_THRESHOLD = 0.003;

  private final ChungusPlayers pl;
  private final FakeLister fakeLister;
  @Named("config")
  private final ChungusYamlDoc config;
  private final Map<UUID, Vector> velocities = new ConcurrentHashMap<>();
  private BukkitTask task;

  @Inject
  FakePlayerPhysics(ChungusPlayers pl, FakeLister fakeLister, @Named("config") ChungusYamlDoc config) {
    this.pl = pl;
    this.fakeLister = fakeLister;
    this.config = config;
  }

  public void start() {
    task = Bukkit.getScheduler().runTaskTimer(pl, this::tick, 1L, 1L);
  }

  public void stop() {
    if (task != null) {
      task.cancel();
      task = null;
    }
    velocities.clear();
  }

  public void applyKnockback(UUID uuid, Vector knockback) {
    velocities.merge(uuid, knockback, Vector::add);
  }

  private void tick() {
    boolean noGravity = config.getBoolean("no-gravity");

    for (FakePlayer fp : fakeLister.getFakePlayers()) {
      Player player = fp.getPlayer();
      if (player == null || !player.isOnline()) continue;

      UUID uuid = player.getUniqueId();
      Vector vel = velocities.get(uuid);

      // If no velocity and gravity is disabled, skip
      if (vel == null && noGravity) continue;

      if (vel == null) vel = new Vector(0, 0, 0);

      // Apply gravity if enabled
      if (!noGravity) {
        vel.setY(vel.getY() + GRAVITY);
      }

      // Apply drag
      vel.setX(vel.getX() * DRAG);
      vel.setY(vel.getY() * DRAG);
      vel.setZ(vel.getZ() * DRAG);

      Location loc = player.getLocation();
      double newX = loc.getX() + vel.getX();
      double newY = loc.getY() + vel.getY();
      double newZ = loc.getZ() + vel.getZ();

      Location newLoc = new Location(loc.getWorld(), newX, newY, newZ, loc.getYaw(), loc.getPitch());

      // Ground collision
      Block below = newLoc.clone().subtract(0, 0.1, 0).getBlock();
      if (below.getType().isSolid() && vel.getY() <= 0) {
        newLoc.setY(below.getY() + 1.0);
        vel.setY(0);
        vel.setX(vel.getX() * 0.6);
        vel.setZ(vel.getZ() * 0.6);
      }

      // Horizontal collision
      Block atNew = new Location(loc.getWorld(), newX, loc.getY() + 0.5, newZ).getBlock();
      if (atNew.getType().isSolid()) {
        vel.setX(0);
        vel.setZ(0);
        newLoc.setX(loc.getX());
        newLoc.setZ(loc.getZ());
      }

      // Only move if meaningful velocity
      if (vel.lengthSquared() > STOP_THRESHOLD * STOP_THRESHOLD) {
        player.teleport(newLoc);
        velocities.put(uuid, vel);
      } else {
        velocities.remove(uuid);
      }
    }
  }
}
