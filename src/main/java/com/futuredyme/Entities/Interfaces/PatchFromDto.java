package com.futuredyme.Entities.Interfaces;

import java.util.function.BiFunction;

public interface PatchFromDto<Entity, Dto> extends BiFunction<Entity, Dto, Entity> {
}
