package com.github.srwaggon.mmorpg.persistence;

import java.util.List;
import java.util.Optional;

public interface Repository<T extends Identifiable<ID>, ID> {

  List<T> findAll();

  T save(T entity);

  Optional<T> findById(ID id);

  void delete(T entity);

  void deleteAll();
}
