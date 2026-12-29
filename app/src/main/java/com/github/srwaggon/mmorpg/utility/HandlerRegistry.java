package com.github.srwaggon.mmorpg.utility;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class HandlerRegistry<B, R> {

  private final Map<Class<? extends B>, TypeHandler<? extends B, R>> handlersByType;

  private HandlerRegistry(Map<Class<? extends B>, TypeHandler<? extends B, R>> handlersByType) {
    this.handlersByType = Map.copyOf(handlersByType);
  }

  public Optional<R> dispatch(B value) {
    if (value == null) {
      return Optional.empty();
    }
    TypeHandler<? extends B, R> handler = handlersByType.get(value.getClass());
    if (handler == null) {
      return Optional.empty();
    }
    return Optional.ofNullable(invokeUnchecked(handler, value));
  }

  @SuppressWarnings("unchecked")
  private <T extends B> R invokeUnchecked(TypeHandler<T, R> handler, B value) {
    return handler.handle((T) value);
  }

  public static <B, R> Builder<B, R> builder() {
    return new Builder<>();
  }

  public static class Builder<B, R> {
    private final Map<Class<? extends B>, TypeHandler<? extends B, R>> handlers = new HashMap<>();

    public <T extends B> Builder<B, R> register(TypeHandler<T, R> handler) {
      Objects.requireNonNull(handler, "handler must not be null");
      Class<T> type = Objects.requireNonNull(handler.handledType(), "handledType must not be null");
      if (handlers.putIfAbsent(type, handler) != null) {
        throw new IllegalStateException("Duplicate handler registered for type: " + type.getName());
      }
      return this;
    }

    public Builder<B, R> registerAll(Collection<? extends TypeHandler<? extends B, R>> items) {
      if (items != null) {
        items.forEach(this::register);
      }
      return this;
    }

    public HandlerRegistry<B, R> build() {
      return new HandlerRegistry<>(handlers);
    }
  }
}
