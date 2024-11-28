package com.futuredyme.Utils;

import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.List;

public class Maths {

    public static long correctToZeroIndexing(@Nullable Long oneIndexedNumber) {
        return oneIndexedNumber == null ? - 1 : oneIndexedNumber -1;
    }
    public static int correctToZeroIndexing(@Nullable Integer oneIndexedNumber) {
        return oneIndexedNumber == null ? - 1 : oneIndexedNumber -1;
    }

    public static @NotNull List<Long> getLongList(String longCsv) {
        return Arrays.stream(longCsv.split(",")).map(Long::parseLong).toList();
    }
}
