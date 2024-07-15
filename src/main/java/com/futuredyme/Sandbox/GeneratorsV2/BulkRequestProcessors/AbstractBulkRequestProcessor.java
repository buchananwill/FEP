package com.futuredyme.Sandbox.GeneratorsV2.BulkRequestProcessors;

import com.futuredyme.Dto.Bespoke.InitRequests.BulkRepeatPostRequest;
import org.jetbrains.annotations.NotNull;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public abstract class AbstractBulkRequestProcessor<S, T, U> {
    @Transactional
    public List<T> handleBulkRequest(BulkRepeatPostRequest<U> bulkPostRequest) {
        Consumer<List<T>> postCreationConsumer = getPostCreationConsumer();
        List<T> list = getBulkPostRequestProcessor().processBulkRequest(bulkPostRequest).stream()
                .flatMap(List::stream)
                .distinct().toList();
        postCreationConsumer.accept(list);
        return list;
    }

    protected List<T> handleRequest(List<U> postRequestList) {
        Supplier<S> baseEntitySupplier = getBaseEntitySupplier();
        S person = baseEntitySupplier.get();
        Function<U, T> providerRoleFactory = getSecondaryEntityFactory(person);
        return postRequestList.stream()
                .map(providerRoleFactory)
                .toList();

    }

    protected abstract Supplier<S> getBaseEntitySupplier();

    protected abstract Function<U, T> getSecondaryEntityFactory(S person);

    protected abstract BulkPostRequestProcessor<U,List<T>> getBulkPostRequestProcessor();

    @NotNull
    protected abstract Consumer<List<T>> getPostCreationConsumer();
}
