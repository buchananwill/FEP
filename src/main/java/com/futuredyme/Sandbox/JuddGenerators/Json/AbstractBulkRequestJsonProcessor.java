package com.futuredyme.Sandbox.JuddGenerators.Json;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.futuredyme.Dto.InitRequests.BulkRepeatPostRequest;
import com.futuredyme.Sandbox.GeneratorsV2.BulkRequestProcessors.BulkRequestProcessorList;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Component
public abstract class AbstractBulkRequestJsonProcessor<RequestType, OutputType> extends AbstractInitFromJson<RequestType, OutputType> {

    private final ObjectMapper objectMapper;

    protected abstract BulkRequestProcessorList<RequestType, OutputType> getProcessor();

    protected abstract TypeReference<List<BulkRepeatPostRequest<RequestType>>> getTypeReference();

    @Override
    protected void processJsonFile(InputStream jsonStream) throws IOException {
        // Parse JSON file to an object of MyClass
        List<BulkRepeatPostRequest<RequestType>> requestList = objectMapper.readValue(jsonStream, getTypeReference());


        List<List<OutputType>> list = requestList.stream().map(getProcessor()::handleBulkRequest).toList();

    }

    public AbstractBulkRequestJsonProcessor(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }
}
