package com.futuredyme.Data.Generic.Interfaces;

public interface CreateFromDto<Entity, Dto> {

        Entity createInstance(Dto dto);

}
