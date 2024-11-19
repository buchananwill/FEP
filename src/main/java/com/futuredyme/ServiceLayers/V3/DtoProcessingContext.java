package com.futuredyme.ServiceLayers.V3;

import com.fasterxml.jackson.core.type.TypeReference;
import lombok.Getter;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Supplier;

public class DtoProcessingContext<Dto, Service extends BaseDtoService<Dto>, BatchService extends BaseDtoBatchService<Dto>> {

    private final Supplier<TypeReference<Dto>> typeReferenceSupplier;
    private final Supplier<TypeReference<List<Dto>>> listTypeReferenceSupplier;

    @Getter
    private final Class<Service> serviceClass;
    @Nullable
    @Getter
    private final Class<BatchService> batchServiceClass;

    public DtoProcessingContext(Supplier<TypeReference<Dto>> typeReferenceSupplier, Supplier<TypeReference<List<Dto>>> listTypeReferenceSupplier, Class<Service> serviceClass, @Nullable Class<BatchService> batchServiceClass) {
        this.typeReferenceSupplier = typeReferenceSupplier;
        this.listTypeReferenceSupplier = listTypeReferenceSupplier;
        this.serviceClass = serviceClass;
        this.batchServiceClass = batchServiceClass;
    }

    public TypeReference<Dto> getTypeReference() {
        return typeReferenceSupplier.get();
    }


    public TypeReference<List<Dto>> getListTypeReference() {
        return listTypeReferenceSupplier.get();
    }
}
