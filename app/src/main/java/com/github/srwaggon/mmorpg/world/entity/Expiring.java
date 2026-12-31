package com.github.srwaggon.mmorpg.world.entity;

public interface Expiring {
  boolean isExpired(long nowMs);
}
