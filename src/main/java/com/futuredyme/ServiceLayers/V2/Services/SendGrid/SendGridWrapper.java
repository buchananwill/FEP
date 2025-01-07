package com.futuredyme.ServiceLayers.V2.Services.SendGrid;

import com.futuredyme.Utils.EnvironmentVariables;
import com.sendgrid.Method;
import com.sendgrid.Request;
import com.sendgrid.Response;
import com.sendgrid.SendGrid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class SendGridWrapper {

    private static final Logger log = LoggerFactory.getLogger(SendGridWrapper.class);
    public static final String MAIL_SEND_ENDPOINT = "mail/send";

    public void sendEmail(EmailHelper helper) {
        try {
        SendGrid sendGrid = new SendGrid(EnvironmentVariables.getSendGridKey());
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
