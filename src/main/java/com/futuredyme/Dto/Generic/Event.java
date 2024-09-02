package com.futuredyme.Dto.Generic;

import java.time.LocalDateTime;

public record Event<T>(
        LocalDateTime start,
        LocalDateTime end,
        Long id,
        T data,
        String title
) {

}
