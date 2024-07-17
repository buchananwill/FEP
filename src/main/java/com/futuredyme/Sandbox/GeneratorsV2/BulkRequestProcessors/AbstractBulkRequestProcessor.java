package com.futuredyme.Sandbox.GeneratorsV2.BulkRequestProcessors;

import com.futuredyme.Dto.Bespoke.InitRequests.BulkRepeatPostRequest;
import org.jetbrains.annotations.NotNull;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public abstract class AbstractBulkRequestProcessor<RequestType, OutputType, EntityDependency> implements BulkRequestProcessorList<RequestType, OutputType> {
    @Override
    @Transactional
    public List<OutputType> handleBulkRequest(BulkRepeatPostRequest<RequestType> bulkPostRequest) {
        Consumer<List<OutputType>> postCreationConsumer = getPostCreationConsumer();
        List<OutputType> list = getBulkPostRequestProcessor().processBulkRequest(bulkPostRequest)
                .stream()
                .distinct().toList();
        postCreationConsumer.accept(list);
        return list;
    }

    protected List<OutputType> handleRequest(List<RequestType> postRequestList) {
        Supplier<EntityDependency> baseEntitySupplier = getBaseEntitySupplier();
        EntityDependency person = baseEntitySupplier.get();
        Function<RequestType, OutputType> providerRoleFactory = getSecondaryEntityFactory(person);
        return postRequestList.stream()
                .map(providerRoleFactory)
                .toList();

    }

    protected abstract Supplier<EntityDependency> getBaseEntitySupplier();

    protected abstract Function<RequestType, OutputType> getSecondaryEntityFactory(EntityDependency person);

    protected abstract BulkPostRequestSliceAndMergeProcessor<RequestType,OutputType> getBulkPostRequestProcessor();

    @NotNull
    protected abstract Consumer<List<OutputType>> getPostCreationConsumer();
}
