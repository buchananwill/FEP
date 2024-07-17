package com.futuredyme.Sandbox.GeneratorsV2.BulkRequestProcessors;

import com.futuredyme.Dto.Bespoke.InitRequests.BulkRepeatPostRequest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface BulkRequestProcessorList<RequestType, OutputType> {


    @Transactional
    List<OutputType> handleBulkRequest(BulkRepeatPostRequest<RequestType> bulkPostRequest);
}
