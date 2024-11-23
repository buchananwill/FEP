package com.futuredyme.ServiceLayers.V3;

import com.fasterxml.jackson.core.type.TypeReference;
import com.futuredyme.Dto.Generic.Graph.GraphDtoPutRequestBody;
import com.futuredyme.Dto.GenericNestedDto;
import com.futuredyme.Dto.Supabase.SupabaseWebhookPayload;
import com.futuredyme.Entities.Interfaces.Identifiable;
import com.futuredyme.ServiceLayers.V2.Interfaces.GraphService;
import lombok.Getter;

import java.util.List;
import java.util.function.Supplier;


public class DtoGraphProcessingContext<Dto extends Identifiable<?>, GService extends GraphService<Dto>> {

    private final Supplier<TypeReference<Dto>> typeReferenceSupplier;
    private final Supplier<TypeReference<GenericNestedDto<Dto>>> nestedDtoTypeReference;
    private final Supplier<TypeReference<List<GenericNestedDto<Dto>>>> nestedDtoListTypeReference;
    private final Supplier<TypeReference<GraphDtoPutRequestBody<Dto>>> graphPutRequestTypeReference;
    private final Supplier<TypeReference<List<Dto>>> listTypeReferenceSupplier;

    @Getter
    private final Class<GService> serviceClass;
    public DtoGraphProcessingContext(
            Supplier<TypeReference<Dto>> typeReferenceSupplier,
            Supplier<TypeReference<GenericNestedDto<Dto>>> nestedDtoTypeReference,
            Supplier<TypeReference<List<GenericNestedDto<Dto>>>> nestedDtoListTypeReference,
            Supplier<TypeReference<GraphDtoPutRequestBody<Dto>>> graphPutRequestTypeReference,
            Supplier<TypeReference<List<Dto>>> listTypeReferenceSupplier,
            Class<GService> serviceClass) {
        this.typeReferenceSupplier = typeReferenceSupplier;
        this.nestedDtoTypeReference = nestedDtoTypeReference;
        this.nestedDtoListTypeReference = nestedDtoListTypeReference;
        this.graphPutRequestTypeReference = graphPutRequestTypeReference;
        this.listTypeReferenceSupplier = listTypeReferenceSupplier;
        this.serviceClass = serviceClass;
    }

    public TypeReference<GenericNestedDto<Dto>> getNestedDtoTypeReference() {
        return nestedDtoTypeReference.get();
    }

    public TypeReference<List<GenericNestedDto<Dto>>> getNestedDtoListTypeReference() {
        return nestedDtoListTypeReference.get();
    }

    public TypeReference<GraphDtoPutRequestBody<Dto>> getGraphPutRequestTypeReference() {
        return graphPutRequestTypeReference.get();
    }

    public TypeReference<Dto> getTypeReference() {
        return typeReferenceSupplier.get();
    }
    public TypeReference<List<Dto>> getListTypeReference() {
        return listTypeReferenceSupplier.get();
    }
}
