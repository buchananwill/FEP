package com.futuredyme.Sandbox.GeneratorsV2.BulkRequestProcessors;

import com.futuredyme.Dto.Bespoke.InitRequests.BulkRepeatPostRequest;
import com.futuredyme.Dto.Bespoke.InitRequests.RepeatPostRequest;

import java.util.*;
import java.util.function.Function;

public class BulkPostRequestSliceAndMergeProcessor<RequestType, OutputType> {

    private final Function<List<RequestType>, List<OutputType>> requestListProcessor;

    public BulkPostRequestSliceAndMergeProcessor(Function<List<RequestType>, List<OutputType>> requestListProcessingFunction) {
        this.requestListProcessor = requestListProcessingFunction;
    }

    public List<OutputType> processBulkRequest(BulkRepeatPostRequest<RequestType> request) {
        Map<RepeatPostRequest<RequestType>, Integer> repeatRequestCountMap = new HashMap<>();
        Set<OutputType> responseList = new HashSet<>();
        boolean repeatsPending = true;
        while (repeatsPending) {
            List<RequestType> requestTypeList = new ArrayList<>();
            for (RepeatPostRequest<RequestType> tRepeatPostRequest : request.repeatPostRequestMap().values()) {
                Integer integer = repeatRequestCountMap.computeIfAbsent(tRepeatPostRequest, k -> 0);
                if (integer < tRepeatPostRequest.count()) {
                    requestTypeList.add(tRepeatPostRequest.postRequest());
                    repeatRequestCountMap.put(tRepeatPostRequest, integer+1);
                }
            }
            repeatsPending = !requestTypeList.isEmpty();
            if (repeatsPending) responseList.addAll(requestListProcessor.apply(requestTypeList));
        }
        return new ArrayList<>(responseList);
    }
}
