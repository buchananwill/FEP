package com.futuredyme.ServiceLayers.V2.Controllers.SendGrid;

import com.futuredyme.Dto.Supabase.PayloadType;
import com.futuredyme.Dto.Supabase.SupabaseWebhookPayload;
import com.futuredyme.Dto.TenancyDto;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Services.SendGrid.SendGridService;
import jakarta.servlet.http.HttpServletRequest;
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
public class SendGridController {

    private static final Logger log = LoggerFactory.getLogger(SendGridController.class);
    private final SendGridService sendGridService;

    public SendGridController(SendGridService sendGridService) {
        this.sendGridService = sendGridService;
    }

    @PostMapping("/tenancy-update")
    public ResponseEntity<?> sendTenancyUpdate(HttpServletRequest request, @RequestBody SupabaseWebhookPayload<TenancyDto> payload) {
        if (payload.type().equals(PayloadType.UPDATE)) {
            if (!payload.oldRecord().initJsonTemplateBaseline().equals(payload.record().initJsonTemplateBaseline())) {
                sendGridService.sendInitializationProgress(payload.record());
                return ResponseEntity.ok(HttpEntity.EMPTY);
            }
        } else {
            log.warn("Not yet supported payload type: {}", payload.type());
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
    }

}
