package com.github.srwaggon.mmorpg.item.equipment;

import com.github.srwaggon.mmorpg.simulation.combat.DamageType;

public record WeaponProfile(
    DamageType damageType,
    int baseDamage,
    double range,
    long cooldownMilliseconds,
    String broadSkillId,
    String specificSkillId,
    int defaultDurability
) {}
