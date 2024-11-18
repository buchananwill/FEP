package com.futuredyme.ServiceLayers.V2.Services.Resend;

import com.futuredyme.Dto.TenancyDto;
import com.futuredyme.ServiceLayers.Repositories.InitJsonTemplateRepository;
import com.resend.Resend;
import com.resend.core.exception.ResendException;
import com.resend.services.emails.model.CreateEmailOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class ResendService {

    private final InitJsonTemplateRepository initJsonTemplateRepository;
    @Value("${RESEND_API_KEY}")
    private String RESEND_API_KEY;

    public ResendService(InitJsonTemplateRepository initJsonTemplateRepository) {
        this.initJsonTemplateRepository = initJsonTemplateRepository;

    }

    public void sendInitializationProgress(TenancyDto tenancyDto) throws ResendException {
        String templateNameById = initJsonTemplateRepository.findInitJsonTemplateNameById(tenancyDto.initJsonTemplateBaseline());
        Resend resend = new Resend(RESEND_API_KEY);

        CreateEmailOptions createEmailOptions = CreateEmailOptions.builder()
                .addTo(tenancyDto.email())
                .from("FEP <fep@shipbornsoftwaresolutions.co.uk>")
                .subject("Initialization Progress Update")
                .html(String.format("Database initialization successfully reached: %s", templateNameById)).build();


        resend.emails().send(createEmailOptions);

    }

}
