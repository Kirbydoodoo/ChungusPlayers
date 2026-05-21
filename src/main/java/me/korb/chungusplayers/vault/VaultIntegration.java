/*
 * Copyright 2025 korb. All rights reserved.
 */

package me.korb.chungusplayers.vault;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import java.util.concurrent.ThreadLocalRandom;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.korb.chungusplayers.config.ChungusYamlDoc;
import net.milkbowl.vault.permission.Permission;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;

/**
 * Vault integration - Vault support, permissions and groups.
 */
@RequiredArgsConstructor(onConstructor_ = {@Inject}, access = AccessLevel.PACKAGE)
@Singleton
public class VaultIntegration {

  @Named("config")
  private final ChungusYamlDoc config;

  private Object perms = null;

  /**
   * Setups Vault's permissions for this class.
   */
  public void setupPermissions() {
    if (!config.getBoolean("vault-integration.enable")
        || Bukkit.getPluginManager().getPlugin("Vault") == null) {
      return;
    }
    RegisteredServiceProvider<Permission> rsp = Bukkit.getServer()
        .getServicesManager().getRegistration(Permission.class);
    perms = rsp.getProvider();
  }

  /**
   * Checks if the vault integration is active.
   *
   * @return true if the vault integration is active, false if not.
   */
  public boolean isActive() {
    return perms != null;
  }

  /**
   * Gives fake player a random group chosen from the configuration file.
   *
   * @param player which player should receive the group
   */
  public void giveGroup(Player player) {
    var groups = config.getOptionalStringList("vault-integration.groups").orElse(null);
    if (groups == null) {
      return;
    }
    var group = groups.get(ThreadLocalRandom.current().nextInt(groups.size()));
    ((Permission) perms).playerAddGroup(null, player, group);
  }

  /**
   * Gives fake player permissions from the configuration file.
   *
   * @param player which player should receive the permissions
   */
  public void givePermissions(Player player) {
    var permissions = config.getOptionalStringList("vault-integration.permissions").orElse(null);
    if (permissions == null) {
      return;
    }
    for (String permission : permissions) {
      ((Permission) perms).playerAdd(null, player, permission);
    }
  }
}
