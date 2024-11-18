package com.futuredyme.ServiceLayers.V2.Services.SendGrid;

import com.sendgrid.Method;
import com.sendgrid.Request;
import com.sendgrid.Response;
import com.sendgrid.SendGrid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Component
public class SendGridWrapper {

    public static final String SEND_GRID_API_KEY = System.getenv("SEND_GRID_API_KEY");
    private static final Logger log = LoggerFactory.getLogger(SendGridWrapper.class);
    public static final String MAIL_SEND_ENDPOINT = "mail/send";

    public void sendEmail(EmailHelper helper) {
        try {
        SendGrid sendGrid = new SendGrid(SEND_GRID_API_KEY);
            Request request = new Request();
            request.setMethod(Method.POST);
            request.setEndpoint(MAIL_SEND_ENDPOINT);

            request.setBody(helper.build().build());
            Response response = sendGrid.api(request);
            log.info("Email sent: {}, {}, {}", response.getStatusCode(), response.getHeaders(),response.getBody());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

}
