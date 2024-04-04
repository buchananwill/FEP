package com.futuredyme.ServiceLayers.Services.Utils;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Interfaces.Nameable;

public class IdentifierParser<T extends LongIdentifiable & Nameable> {
    public boolean isId(String idOrName) {
        try {
            Long.parseLong(idOrName);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public Long parseId(String idAsString) {
        try {
            return Long.parseLong(idAsString);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Please check the id before parsing.");
        }

    }
}
