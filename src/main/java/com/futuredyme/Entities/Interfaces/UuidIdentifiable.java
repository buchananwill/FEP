package com.futuredyme.Entities.Interfaces;

import java.util.UUID;

public interface UuidIdentifiable extends Identifiable<UUID>{
    UUID getId();
}
