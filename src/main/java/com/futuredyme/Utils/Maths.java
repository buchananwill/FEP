package com.futuredyme.Utils;

import javax.annotation.Nullable;

public class Maths {

    public static long correctToZeroIndexing(@Nullable Long oneIndexedNumber) {
        return oneIndexedNumber == null ? - 1 : oneIndexedNumber -1;
    }
    public static int correctToZeroIndexing(@Nullable Integer oneIndexedNumber) {
        return oneIndexedNumber == null ? - 1 : oneIndexedNumber -1;
    }
}
