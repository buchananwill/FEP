package com.futuredyme.Data.Generic.Interfaces;

import java.util.function.BiFunction;

public interface PatchFromDto<Entity, Dto> extends BiFunction<Entity, Dto, Entity> {
}
