package com.futuredyme.ServiceLayers.V2.Controllers.SendGrid;

import com.futuredyme.Dto.Supabase.PayloadType;
import com.futuredyme.Dto.Supabase.SupabaseWebhookPayload;
import com.futuredyme.Dto.TenancyDto;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Services.Resend.ResendService;
import com.futuredyme.ServiceLayers.V2.Services.SendGrid.SendGridService;
import com.resend.core.exception.ResendException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiV2.API_V_2 +"/send")
public class EmailHookController {

    private static final Logger log = LoggerFactory.getLogger(EmailHookController.class);
    private final SendGridService sendGridService;
    private final ResendService resendService;

    public EmailHookController(SendGridService sendGridService, ResendService resendService) {
        this.sendGridService = sendGridService;
        this.resendService = resendService;
    }

    @PostMapping("/tenancy-update")
    public ResponseEntity<?> sendTenancyUpdate(@RequestBody SupabaseWebhookPayload<TenancyDto> payload) throws ResendException {
        if (payload.type().equals(PayloadType.UPDATE)) {
            TenancyDto record = payload.record();
            Long jsonTemplateBaseline = record.initJsonTemplateBaseline();
            Long oldJsonTemplateBaseline1 = payload.oldRecord().initJsonTemplateBaseline();
            if (jsonTemplateBaseline != null && (oldJsonTemplateBaseline1 == null || !oldJsonTemplateBaseline1.equals(jsonTemplateBaseline))) {
//                sendGridService.sendInitializationProgress(record);
                resendService.sendInitializationProgress(record);
                return ResponseEntity.ok(HttpEntity.EMPTY);
            }
        } else {
            log.warn("Not yet supported payload type: {}", payload.type());
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
    }

}

