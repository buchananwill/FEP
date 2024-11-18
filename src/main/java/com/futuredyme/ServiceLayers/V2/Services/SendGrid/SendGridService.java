package com.futuredyme.ServiceLayers.V2.Services.SendGrid;

import com.futuredyme.Dto.TenancyDto;
import com.futuredyme.ServiceLayers.Repositories.InitJsonTemplateRepository;
import org.springframework.stereotype.Service;

@Service
public class SendGridService {

    private final InitJsonTemplateRepository initJsonTemplateRepository;
    private final SendGridWrapper sendGridWrapper;

    public SendGridService(InitJsonTemplateRepository initJsonTemplateRepository, SendGridWrapper sendGridWrapper) {
        this.initJsonTemplateRepository = initJsonTemplateRepository;
        this.sendGridWrapper = sendGridWrapper;
    }

    public void sendInitializationProgress(TenancyDto tenancyDto) {
        String templateNameById = initJsonTemplateRepository.findInitJsonTemplateNameById(tenancyDto.initJsonTemplateBaseline());
        EmailHelper progressUpdate = new EmailHelper().addContent("text/plain", String.format("Database initialization successfully reached: %s", templateNameById))
                .addRecipient(tenancyDto.email())
                .setSubject("Initialization Progress Update")
                .from("fep@shipbornsoftwaresolutions.co.uk");
        sendGridWrapper.sendEmail(progressUpdate);
    }

}
