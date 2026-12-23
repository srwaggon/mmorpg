package com.github.srwaggon.mmorpg.persistence;

public interface Identifiable<ID> {

  ID getId();

  void setId(ID id);
}
