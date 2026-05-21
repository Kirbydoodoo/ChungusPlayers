package me.korb.chungusplayers.fakeplayers;

import static org.geysermc.mcprotocollib.protocol.data.game.ClientCommand.RESPAWN;

import java.util.UUID;
import lombok.Getter;
import org.geysermc.mcprotocollib.network.Session;
import org.geysermc.mcprotocollib.network.event.session.PacketSendingEvent;
import org.geysermc.mcprotocollib.network.event.session.SessionAdapter;
import org.geysermc.mcprotocollib.network.packet.Packet;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.entity.player.ClientboundPlayerPositionPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.entity.player.ClientboundSetHealthPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.ServerboundClientCommandPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.level.ServerboundAcceptTeleportationPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.player.ServerboundMovePlayerPosPacket;
import org.geysermc.mcprotocollib.protocol.packet.login.serverbound.ServerboundHelloPacket;

public class FakePlayerSessionAdapter extends SessionAdapter {

  @Getter
  private final FakePlayer fakePlayer;
  @Getter
  private final UUID key;

  FakePlayerSessionAdapter(FakePlayer fakePlayer, UUID key) {
    this.fakePlayer = fakePlayer;
    this.key = key;
  }

  @Override
  public void packetSending(PacketSendingEvent event) {
    var packet = event.getPacket();
    if (packet instanceof ServerboundHelloPacket helloPacket) {
      event.setPacket(helloPacket.withProfileId(key));
    }
  }

  @Override
  public void packetReceived(Session session, Packet packet) {
    if (packet instanceof ClientboundSetHealthPacket healthPacket) {
      if (healthPacket.getHealth() < 1) {
        session.send(new ServerboundClientCommandPacket(RESPAWN));
      }
    } else if (packet instanceof ClientboundPlayerPositionPacket posPacket) {
      // Accept the teleport/position update so the server knows we moved (enables knockback)
      session.send(new ServerboundAcceptTeleportationPacket(posPacket.getId()));
      var pos = posPacket.getPosition();
      session.send(new ServerboundMovePlayerPosPacket(true, false, pos.getX(), pos.getY(), pos.getZ()));
    }
  }
}
