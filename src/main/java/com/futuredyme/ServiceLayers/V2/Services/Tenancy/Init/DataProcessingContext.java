package com.futuredyme.ServiceLayers.V2.Services.Tenancy.Init;

import com.fasterxml.jackson.core.type.TypeReference;
import lombok.Getter;

import java.util.function.BiConsumer;
import java.util.function.Supplier;

public class DataProcessingContext<D, S> {

    private final Supplier<TypeReference<D>> typeReferenceSupplier;
    @Getter
    private final Class<S> serviceClass;
    @Getter
    private final BiConsumer<S, D> serviceMethod;

    public DataProcessingContext(Supplier<TypeReference<D>> typeReferenceSupplier, Class<S> serviceClass, BiConsumer<S, D> serviceMethod) {
        this.typeReferenceSupplier = typeReferenceSupplier;
        this.serviceClass = serviceClass;
        this.serviceMethod = serviceMethod;
    }

    public TypeReference<D> getTypeReference() {
        return typeReferenceSupplier.get();
    }

}
