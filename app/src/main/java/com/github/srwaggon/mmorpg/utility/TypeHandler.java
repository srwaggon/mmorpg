package com.github.srwaggon.mmorpg.utility;

public interface TypeHandler<T, R> {

  Class<T> handledType();

  R handle(T value);

  static <T, R> TypeHandler<T, R> of(
      Class<T> handledType,
      java.util.function.Function<T, R> fn
  ) {
    return new TypeHandler<>() {
      @Override
      public Class<T> handledType() {
        return handledType;
      }

      @Override
      public R handle(T value) {
        return fn.apply(value);
      }
    };
  }
}
