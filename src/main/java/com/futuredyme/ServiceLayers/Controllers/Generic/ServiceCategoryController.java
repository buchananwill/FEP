package com.futuredyme.ServiceLayers.Controllers.Generic;

import com.futuredyme.ServiceLayers.Dto.Generic.KnowledgeDomainDto;
import com.futuredyme.ServiceLayers.Dto.Generic.KnowledgeLevelDto;
import com.futuredyme.ServiceLayers.Dto.Generic.ServiceCategoryDto;
import com.futuredyme.ServiceLayers.Services.Generic.ServiceCategoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/serviceCategories")
public class ServiceCategoryController {

    private final ServiceCategoryService serviceCategoryService;

    public ServiceCategoryController(ServiceCategoryService serviceCategoryService) {
        this.serviceCategoryService = serviceCategoryService;
    }

    @GetMapping(value = "/knowledgeLevels")

    public ResponseEntity<List<KnowledgeLevelDto>> getAllKnowledgeLevels() {
        List<KnowledgeLevelDto> list = serviceCategoryService.getKnowledgeLevels();
        return ResponseEntity.ok(list);
    }
    @GetMapping(value = "/{identifier}/knowledgeLevels")
    public ResponseEntity<List<KnowledgeLevelDto>> getAllKnowledgeLevelsByServiceCategoryId(@PathVariable String identifier) {
        List<KnowledgeLevelDto> list = serviceCategoryService.getKnowledgeLevelsByServiceCategoryIdentifier(identifier);
        return ResponseEntity.ok(list);
    }
    @GetMapping(value = "/knowledgeDomains")

    public ResponseEntity<List<KnowledgeDomainDto>> getAllKnowledgeDomains() {
        List<KnowledgeDomainDto> list = serviceCategoryService.getKnowledgeDomains();
        return ResponseEntity.ok(list);
    }
    @GetMapping(value = "/{identifier}/knowledgeDomains")

    public ResponseEntity<List<KnowledgeDomainDto>> getAllKnowledgeDomainsByServiceCategoryId(@PathVariable String identifier) {
        List<KnowledgeDomainDto> list = serviceCategoryService.getKnowledgeDomainsByServiceCategoryIdentifier(identifier);
        return ResponseEntity.ok(list);
    }
    @PatchMapping(value = "/{identifier}/knowledgeDomains")
    public ResponseEntity<KnowledgeDomainDto> patchKnowledgeDomainByServiceCategoryId(@PathVariable String identifier, @RequestBody KnowledgeDomainDto knowledgeDomainDto) {
        KnowledgeDomainDto patchedEntity = serviceCategoryService.patchKnowledgeDomain(identifier, knowledgeDomainDto);
        return ResponseEntity.ok(patchedEntity);
    }

    @GetMapping("/{identifier}")
    public ResponseEntity<ServiceCategoryDto> getServiceCategoryById(@PathVariable String identifier) {
        return ResponseEntity.ok(serviceCategoryService.getByIdentifier(identifier));
    }


    @GetMapping("/names")
    public ResponseEntity<List<String>> getServiceCategoryNames() {
        return ResponseEntity.ok(serviceCategoryService.getServiceCategoryNames());
    }


}
