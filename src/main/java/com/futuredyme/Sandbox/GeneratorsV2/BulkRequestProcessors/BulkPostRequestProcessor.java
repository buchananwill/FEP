package com.futuredyme.Sandbox.GeneratorsV2.BulkRequestProcessors;

import com.futuredyme.Dto.Bespoke.InitRequests.BulkRepeatPostRequest;
import com.futuredyme.Dto.Bespoke.InitRequests.RepeatPostRequest;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class BulkPostRequestProcessor<T, U> {

    private final Function<List<T>, U> requestListProcessor;

    public BulkPostRequestProcessor(Function<List<T>, U> requestListProcessor) {
        this.requestListProcessor = requestListProcessor;
    }

    public List<U> processBulkRequest(BulkRepeatPostRequest<T> request) {
        Map<RepeatPostRequest<T>, Integer> repeatRequestCountMap = new HashMap<>();
        List<U> responseList = new ArrayList<>();
        boolean repeatsPending = true;
        while (repeatsPending) {
            List<T> tList = new ArrayList<>();
            for (RepeatPostRequest<T> tRepeatPostRequest : request.repeatPostRequestMap().values()) {
                Integer integer = repeatRequestCountMap.computeIfAbsent(tRepeatPostRequest, k -> 0);
                if (integer < tRepeatPostRequest.count()) {
                    tList.add(tRepeatPostRequest.postRequest());
                    repeatRequestCountMap.put(tRepeatPostRequest, integer+1);
                }
            }
            repeatsPending = !tList.isEmpty();
            if (repeatsPending) responseList.add(requestListProcessor.apply(tList));
        }
        return responseList;
    }
}
