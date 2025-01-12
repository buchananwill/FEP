package com.futuredyme.Entities.Metrics;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

public class IntegerListSerializer {

    // Serialize List<Integer> to byte[]
    public static byte[] serializeList(List<Integer> numbers) {
        ByteBuffer buffer = ByteBuffer.allocate(numbers.size() * Integer.BYTES);
        for (Integer number : numbers) {
            buffer.putInt(number);
        }
        return buffer.array();
    }

    // Deserialize byte[] to List<Integer>
    public static List<Integer> deserializeList(byte[] data) {
        ByteBuffer buffer = ByteBuffer.wrap(data);
        List<Integer> numbers = new ArrayList<>();
        while (buffer.hasRemaining()) {
            numbers.add(buffer.getInt());
        }
        return numbers;
    }
}
