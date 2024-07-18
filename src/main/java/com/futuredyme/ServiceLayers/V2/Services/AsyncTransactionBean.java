package com.futuredyme.ServiceLayers.V2.Services;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
@Async
public class AsyncTransactionBean {

    @Async
    public void launchTransaction(Runnable runnableTransaction) {
        runnableTransaction.run();
    }

}
