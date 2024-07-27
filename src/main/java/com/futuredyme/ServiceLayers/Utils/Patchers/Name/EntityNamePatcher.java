package com.futuredyme.ServiceLayers.Utils.Patchers.Name;

import com.futuredyme.Entities.Interfaces.HasName;
import com.futuredyme.Entities.Interfaces.Nameable;

import java.util.function.BiConsumer;

public interface EntityNamePatcher<E extends Nameable, D extends HasName> extends BiConsumer<E,D> {
}
