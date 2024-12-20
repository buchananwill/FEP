package com.futuredyme.Utils;

import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

public class Maths {

    public static long correctToZeroIndexing(@Nullable Long oneIndexedNumber) {
        return oneIndexedNumber == null ? - 1 : oneIndexedNumber -1;
    }
    public static int correctToZeroIndexing(@Nullable Integer oneIndexedNumber) {
        return oneIndexedNumber == null ? - 1 : oneIndexedNumber -1;
    }

    public static long offsetToOneIndexing(@Nullable Long oneIndexedNumber) {
        return oneIndexedNumber == null ? - 1 : oneIndexedNumber +1;
    }
    public static int offsetToOneIndexing(@Nullable Integer oneIndexedNumber) {
        return oneIndexedNumber == null ? - 1 : oneIndexedNumber +1;
    }

    public static @NotNull List<Long> getLongList(String longCsv) {
        return Arrays.stream(longCsv.split(",")).map(Long::parseLong).toList();
    }
    public static <T, C extends Collection<T>> @NotNull C parseToNumberCollection(String longCsv, Function<String, T> parser, C collection) {
        if (longCsv == null) return collection;
        Arrays.stream(longCsv.split(",")).map(String::trim).map(parser).forEach(collection::add);
        return collection;
    }
}
