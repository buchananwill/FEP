package com.futuredyme.ServiceLayers.V2.Controllers.KnowledgeLabels;

import com.futuredyme.Dto.Generic.Primary.KnowledgeDomainDto;
import com.futuredyme.EntityViews.WorkSchemaNode.KnowledgeDomainsWithParentAndRgbDto;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeDomainService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RequestMapping(ApiV2.API_V_2 + "/knowledgeDomains")
@RestController
public class KnowledgeDomainController {

    private final KnowledgeDomainService knowledgeDomainService;

    public KnowledgeDomainController(KnowledgeDomainService knowledgeDomainService) {
        this.knowledgeDomainService = knowledgeDomainService;
    }


    @PostMapping("/withParentsAndCssRgb")
    public ResponseEntity<List<KnowledgeDomainDto>> postWithParentsAndColor(@RequestBody List<KnowledgeDomainsWithParentAndRgbDto> dtoList) {
        return ResponseEntity.ok(knowledgeDomainService.postWithKnowledgeDomainWithParentAndRgbDto(dtoList));
    }
}
