package com.futuredyme.Utils;

public class HashUtils {

    public static int murmurHash3(long value) {
        int seed = 0x9747b28c; // You can use any arbitrary seed value here
        int hash = seed;

        hash ^= (int) (value & 0xFFFFFFFFL);
        hash *= 0x5bd1e995;
        hash ^= hash >>> 24;

        hash ^= (int) ((value >>> 32) & 0xFFFFFFFFL);
        hash *= 0x5bd1e995;
        hash ^= hash >>> 24;

        return hash;
    }
}
