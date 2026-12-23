package com.billassembly.merchant.domain.reference;

import java.util.Arrays;
import java.util.Optional;
import java.util.stream.Collectors;

public interface CodedEnum {

    String code();

    default boolean active() {
        return true;
    }

    static <E extends Enum<E> & CodedEnum> Optional<E> fromCode(Class<E> type, String code) {
        if (code == null) {
            return Optional.empty();
        }
        return Arrays.stream(type.getEnumConstants())
                .filter(e -> e.code().equals(code))
                .findFirst();
    }

    static String activeCodes(Class<? extends Enum<?>> type) {
        return Arrays.stream(type.getEnumConstants())
                .map(CodedEnum.class::cast)
                .filter(CodedEnum::active)
                .map(CodedEnum::code)
                .collect(Collectors.joining(", "));
    }
}
