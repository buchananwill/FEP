package com.futuredyme.ServiceLayers.V2.Controllers.KnowledgeLabels;

import com.futuredyme.Dto.Generic.Primary.KnowledgeDomainDto;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.EntityViews.WorkSchemaNode.KnowledgeDomainsWithParentAndRgbDto;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudBatchController;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseBatchService;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseService;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeDomainBatchService;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeDomainService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RequestMapping(ApiV2.API_V_2 + "/serviceCategories/knowledgeDomains")
@RestController
public class KnowledgeDomainController extends AbstractCrudBatchController<KnowledgeDomain, KnowledgeDomainDto, Long> {

    private final KnowledgeDomainService knowledgeDomainService;

    private final KnowledgeDomainBatchService knowledgeDomainBatchService;

    private static final Logger logger = LoggerFactory.getLogger(KnowledgeDomainController.class);

    public KnowledgeDomainController(KnowledgeDomainService knowledgeDomainService, KnowledgeDomainBatchService knowledgeDomainBatchService) {
        this.knowledgeDomainService = knowledgeDomainService;
        this.knowledgeDomainBatchService = knowledgeDomainBatchService;
    }

    @Override
    protected BaseBatchService<KnowledgeDomain, KnowledgeDomainDto, Long> getBatchingService() {
        return knowledgeDomainBatchService;
    }

    @Override
    protected BaseService<KnowledgeDomain, KnowledgeDomainDto, Long> getBaseService() {
        return knowledgeDomainService;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @PostMapping("/withParentsAndCssRgb")
    public ResponseEntity<List<KnowledgeDomainDto>> postWithParentsAndColor(@RequestBody List<KnowledgeDomainsWithParentAndRgbDto> dtoList) {
        return ResponseEntity.ok(knowledgeDomainService.postWithKnowledgeDomainWithParentAndRgbDto(dtoList));
    }
}
