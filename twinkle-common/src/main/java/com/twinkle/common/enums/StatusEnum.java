package com.twinkle.common.enums;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/** 通用的状态枚举接口 */
public interface StatusEnum<T> {
  T getCode();

  String getDesc();

  static <T> List<T> getAllCode(Class<? extends StatusEnum<T>> enumClass) {
    return Arrays.stream(enumClass.getEnumConstants())
        .map(StatusEnum::getCode)
        .collect(Collectors.toList());
  }

  static <T, E extends Enum<E> & StatusEnum<T>> T getLastEnumCode(Class<E> enumClass) {
    return Optional.ofNullable(enumClass.getEnumConstants())
        .filter(e -> e.length > 0)
        .map(e -> e[e.length - 1].getCode())
        .orElse(null);
  }

  static <T, E extends Enum<E> & StatusEnum<String>> boolean containsCode(
      Class<E> enumClass, String code) {
    return Arrays.stream(enumClass.getEnumConstants()).anyMatch(e -> e.getCode().contains(code));
  }
}

