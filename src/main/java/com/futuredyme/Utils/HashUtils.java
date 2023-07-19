package com.futuredyme.Utils;

public class HashUtils {

    public static int orderInvariantHash(java.lang.Object... keys) {
        int result = 0;
        for (java.lang.Object key : keys) {
            result += key.hashCode();
        }
        return result;
    }
}
