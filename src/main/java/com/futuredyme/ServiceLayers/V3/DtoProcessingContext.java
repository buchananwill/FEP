package com.futuredyme.ServiceLayers.V3;

import com.fasterxml.jackson.core.type.TypeReference;
import lombok.Getter;

import java.util.List;
import java.util.function.Supplier;

public class DtoProcessingContext<Dto, Service extends BaseDtoService<Dto>> {

    private final Supplier<TypeReference<Dto>> typeReferenceSupplier;
    private final Supplier<TypeReference<List<Dto>>> listTypeReferenceSupplier;

    @Getter
    private final Class<Service> serviceClass;

    public DtoProcessingContext(Supplier<TypeReference<Dto>> typeReferenceSupplier, Supplier<TypeReference<List<Dto>>> listTypeReferenceSupplier, Class<Service> serviceClass) {
        this.typeReferenceSupplier = typeReferenceSupplier;
        this.listTypeReferenceSupplier = listTypeReferenceSupplier;
        this.serviceClass = serviceClass;
    }

    public TypeReference<Dto> getTypeReference() {
        return typeReferenceSupplier.get();
    }


    public TypeReference<List<Dto>> getListTypeReference() {
        return listTypeReferenceSupplier.get();
    }
}
