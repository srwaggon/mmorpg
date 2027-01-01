package com.github.srwaggon.mmorpg.world.entity;

import com.github.srwaggon.mmorpg.effect.ActiveEffectContainer;

public interface EffectReceiver extends WorldEntity {

  boolean canReceiveEffects();

  ActiveEffectContainer activeEffects();

}
