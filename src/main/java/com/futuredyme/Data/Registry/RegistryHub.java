package com.futuredyme.Data.Registry;


public interface RegistryHub {

    <T> RegistryReadQueries<T> getRegistryRead(Class<T> registryType);

}
