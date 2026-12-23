package com.github.srwaggon.mmorpg.utilities;

import org.jspecify.annotations.NonNull;

import java.util.UUID;

public class Identities {

  public static @NonNull String newUnique(String prefix, String suffix) {
    return prefix + UUID.randomUUID().toString().substring(0, 8) + suffix;
  }
}
