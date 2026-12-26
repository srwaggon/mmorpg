package com.github.srwaggon.mmorpg.item;

public record WeaponProfile(
    DamageType damageType,
    int baseDamage,
    double range,
    long cooldownMilliseconds,
    String broadSkillId,
    String specificSkillId,
    int defaultDurability
) {}
