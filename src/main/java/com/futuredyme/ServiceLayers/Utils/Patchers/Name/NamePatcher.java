package com.futuredyme.ServiceLayers.Utils.Patchers.Name;

import com.futuredyme.Entities.Interfaces.HasName;
import com.futuredyme.Entities.Interfaces.Nameable;

public abstract class NamePatcher<E extends Nameable, D extends HasName> implements EntityNamePatcher<E,D> {

    private final boolean allowNull;

    private NamePatcher(boolean allowNull) {
        this.allowNull = allowNull;
    }

    @Override
    public void accept(E e, D d) {
        String name = d.getName();
        if (name == null && !allowNull) return;
        e.setName(name);
    }

    public static class Factory {

        // How to do generics with Factory or Builder pattern?

    }


}
