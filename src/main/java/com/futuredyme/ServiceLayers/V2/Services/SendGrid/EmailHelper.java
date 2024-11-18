package com.futuredyme.ServiceLayers.V2.Services.SendGrid;

import com.sendgrid.helpers.mail.Mail;
import com.sendgrid.helpers.mail.objects.Content;
import com.sendgrid.helpers.mail.objects.Email;
import com.sendgrid.helpers.mail.objects.Personalization;

public class EmailHelper {

    private final Mail mail = new Mail();

    public EmailHelper from(String from) {
        mail.setFrom(new Email(from));
        return this;
    }

    public EmailHelper addRecipient(String to) {
        Personalization personalization = new Personalization();
        personalization.addTo(new Email(to));
        mail.addPersonalization(personalization);
        return this;
    }

    public EmailHelper setSubject(String subject) {
        mail.setSubject(subject);
        return this;
    }

    public EmailHelper addContent(String type, String content) {
        mail.addContent(new Content(type, content));
        return this;
    }

    public Mail build() {
        return mail;
    }

}
