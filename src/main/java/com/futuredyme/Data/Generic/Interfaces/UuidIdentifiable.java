package com.futuredyme.Data.Generic.Interfaces;

import java.util.UUID;

public interface UuidIdentifiable extends Identifiable<UUID>{
    UUID getId();
}
