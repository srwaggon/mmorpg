package com.github.srwaggon.mmorpg.simulation.combat.net;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.simulation.combat.AttackResolver;
import com.github.srwaggon.mmorpg.net.packet.PacketHandler;
import com.github.srwaggon.mmorpg.net.packet.PacketInvocation;
import com.github.srwaggon.mmorpg.item.equipment.WeaponProfile;
import com.github.srwaggon.mmorpg.simulation.combat.MeleeResolver;
import com.github.srwaggon.mmorpg.simulation.combat.RangedAttackResolver;
import com.github.srwaggon.mmorpg.world.GameState;

public class AttackInputPacketHandler implements PacketHandler<AttackInputPacket> {

  private final MeleeResolver meleeAttackResolver;
  private final RangedAttackResolver rangedAttackResolver;

  public AttackInputPacketHandler(
      MeleeResolver meleeAttackResolver,
      RangedAttackResolver rangedAttackResolver
  ) {
    this.meleeAttackResolver = meleeAttackResolver;
    this.rangedAttackResolver = rangedAttackResolver;
  }

  @Override
  public void handle(PacketInvocation<AttackInputPacket> invocation) {
    GameState gameState = invocation.gameState();
    Actor actor = invocation.actor();
    long nowMs = invocation.nowMs();
    actor.lowerShield(nowMs, Actor.BLOCK_RECOVERY_MS);
    boolean isRangedAttack = actor.getEquipment().equippedWeapon().map(WeaponProfile::isRanged).orElse(false);
    AttackResolver attackResolver = isRangedAttack ? rangedAttackResolver : meleeAttackResolver;
    attackResolver.resolve(gameState, actor, invocation.packet().direction(), nowMs);
  }
}
