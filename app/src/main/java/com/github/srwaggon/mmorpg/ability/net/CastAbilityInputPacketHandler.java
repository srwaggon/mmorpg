package com.github.srwaggon.mmorpg.ability.net;

import com.github.srwaggon.mmorpg.ability.AbilityCastService;
import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.net.packet.PacketHandler;
import com.github.srwaggon.mmorpg.net.packet.PacketInvocation;

import java.util.Objects;

public class CastAbilityInputPacketHandler implements PacketHandler<CastAbilityInputPacket> {

  private final AbilityCastService abilityCastService;

  public CastAbilityInputPacketHandler(AbilityCastService abilityCastService) {
    this.abilityCastService = Objects.requireNonNull(abilityCastService);
  }

  @Override
  public void handle(PacketInvocation<CastAbilityInputPacket> invocation) {
    Actor actor = invocation.actor();
    long nowMs = invocation.nowMs();
    CastAbilityInputPacket packet = invocation.packet();

    actor.lowerShield(nowMs, Actor.BLOCK_RECOVERY_MS);
    abilityCastService.tryCast(
        invocation.gameState(),
        actor,
        packet.abilityId(),
        packet.direction(),
        packet.targetX(),
        packet.targetY(),
        nowMs
    );
  }
}
