package com.github.srwaggon.mmorpg.actor.controller.packet;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.net.Packet;
import com.github.srwaggon.mmorpg.net.Packet.BlockInputPacket;
import com.github.srwaggon.mmorpg.simulation.combat.DamageType;
import com.github.srwaggon.mmorpg.simulation.combat.MeleeResolver;
import com.github.srwaggon.mmorpg.simulation.combat.Projectile;
import com.github.srwaggon.mmorpg.simulation.combat.RangedAttackResolver;
import com.github.srwaggon.mmorpg.utility.Identities;
import com.github.srwaggon.mmorpg.world.CardinalDirection;

import static com.github.srwaggon.mmorpg.net.Packet.AttackInputPacket;
import static com.github.srwaggon.mmorpg.net.Packet.RangedAttackInputPacket;

public class CombatPacketHandlers {

  private CombatPacketHandlers() {}

  public static void registerAll(
      PacketDispatcher.Builder builder,
      MeleeResolver meleeResolver,
      RangedAttackResolver rangedAttackResolver
  ) {
    builder
        .register(AttackInputPacket.class, new AttackInputPacketHandler(meleeResolver, rangedAttackResolver))
        .register(BlockInputPacket.class, new BlockInputPacketHandler())
        .register(RangedAttackInputPacket.class, invocation -> {
          Actor actor = invocation.actor();
          if (!actor.isAlive()) {
            return;
          }
          CardinalDirection direction = invocation.packet().direction();
          String projectileId = Identities.newUnique("projectile-", "");
          long lifetime = 1500;
          Projectile projectile = new Projectile(
              projectileId,
              actor.id,
              actor.factions,
              actor.mapId,
              "arrow",
              direction,
              32,
              32,
              actor.centerX(),
              actor.centerY(),
              direction.isHorizontal() ? 1f : 4f,
              direction.isHorizontal() ? 4f : 1f,
              direction.stepX * 420f,
              direction.stepY * 420f,
              100,
              DamageType.PHYSICAL, invocation.nowMs() + lifetime
          );
          invocation.gameState().addProjectile(projectile);
        })
        .register(Packet.SelectTargetInputPacket.class, invocation -> {
          invocation.actor().targetActorId = invocation.packet().targetActorId();
        })
    ;
  }
}
