package com.freebyzone.core.common;

import java.util.List;
import java.util.function.Function;
import org.springframework.data.domain.Slice;

public record ListPage<T>(List<T> items, boolean more) {

    public static <S, T> ListPage<T> of(Slice<S> slice, Function<S, T> view) {
        return new ListPage<>(slice.getContent().stream().map(view).toList(), slice.hasNext());
    }

    public static <T> ListPage<T> of(List<T> oneMoreThanNeeded, int size) {
        boolean more = oneMoreThanNeeded.size() > size;
        return new ListPage<>(more ? List.copyOf(oneMoreThanNeeded.subList(0, size)) : oneMoreThanNeeded, more);
    }
}
