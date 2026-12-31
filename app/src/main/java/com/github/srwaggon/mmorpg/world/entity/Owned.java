package com.github.srwaggon.mmorpg.world.entity;

import java.util.Optional;

public interface Owned {
  Optional<String> ownerId();
}
