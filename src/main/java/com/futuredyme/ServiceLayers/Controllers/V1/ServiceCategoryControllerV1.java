package com.futuredyme.ServiceLayers.Controllers.V1;

import com.futuredyme.Dto.Generic.Secondary.KnowledgeDomainDto;
import com.futuredyme.Dto.Generic.Secondary.KnowledgeLevelDto;
import com.futuredyme.Dto.Generic.Primary.ServiceCategoryDto;
import com.futuredyme.ServiceLayers.Services.Generic.ServiceCategoryServiceV1;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/serviceCategories")
public class ServiceCategoryControllerV1 {

    private final ServiceCategoryServiceV1 serviceCategoryServiceV1;

    public ServiceCategoryControllerV1(ServiceCategoryServiceV1 serviceCategoryServiceV1) {
        this.serviceCategoryServiceV1 = serviceCategoryServiceV1;
    }

    @GetMapping(value = "/knowledgeLevels")

    public ResponseEntity<List<KnowledgeLevelDto>> getAllKnowledgeLevels() {
        List<KnowledgeLevelDto> list = serviceCategoryServiceV1.getKnowledgeLevels();
        return ResponseEntity.ok(list);
    }
    @GetMapping(value = "/{identifier}/knowledgeLevels")
    public ResponseEntity<List<KnowledgeLevelDto>> getAllKnowledgeLevelsByServiceCategoryId(@PathVariable String identifier) {
        List<KnowledgeLevelDto> list = serviceCategoryServiceV1.getKnowledgeLevelsByServiceCategoryIdentifier(identifier);
        return ResponseEntity.ok(list);
    }

    @PatchMapping(value = "/{identifier}/knowledgeLevels")
    public ResponseEntity<List<KnowledgeLevelDto>> patchKnowledgeLevelByServiceCategoryId(@PathVariable String identifier, @RequestBody List<KnowledgeLevelDto> knowledgeLevelDto) {
        List<KnowledgeLevelDto> knowledgeLevelDtoResponse = serviceCategoryServiceV1.patchKnowledgeLevelsByServiceCategoryIdentifier(identifier, knowledgeLevelDto);
        return ResponseEntity.ok(knowledgeLevelDtoResponse);
    }

    @PostMapping(value = "/{identifier}/knowledgeLevels")
    public ResponseEntity<KnowledgeLevelDto> postKnowledgeLevelByServiceCategoryId(@PathVariable String identifier, @RequestBody KnowledgeLevelDto knowledgeLevelDto) {
        KnowledgeLevelDto knowledgeLevelDtoResponse = serviceCategoryServiceV1.postKnowledgeLevel(identifier, knowledgeLevelDto);
        return ResponseEntity.ok(knowledgeLevelDtoResponse);
    }

    @DeleteMapping(value = "/{identifier}/knowledgeLevels")
    public ResponseEntity<List<KnowledgeLevelDto>> deleteKnowledgeLevelsByServiceCategoryId(@PathVariable String identifier, @RequestBody List<KnowledgeLevelDto> knowledgeLevelDtoList) {
        List<KnowledgeLevelDto> list = serviceCategoryServiceV1.deleteKnowledgeLevels(identifier, knowledgeLevelDtoList);
        return ResponseEntity.ok(list);
    }

    @GetMapping(value = "/knowledgeDomains")
    public ResponseEntity<List<KnowledgeDomainDto>> getAllKnowledgeDomains() {
        List<KnowledgeDomainDto> list = serviceCategoryServiceV1.getKnowledgeDomains();
        return ResponseEntity.ok(list);
    }

    @GetMapping(value = "/{identifier}/knowledgeDomains")
    public ResponseEntity<List<KnowledgeDomainDto>> getAllKnowledgeDomainsByServiceCategoryId(@PathVariable String identifier) {
        List<KnowledgeDomainDto> list = serviceCategoryServiceV1.getKnowledgeDomainsByServiceCategoryIdentifier(identifier);
        return ResponseEntity.ok(list);
    }

    @PatchMapping(value = "/{identifier}/knowledgeDomains")
    public ResponseEntity<KnowledgeDomainDto> patchKnowledgeDomainByServiceCategoryId(@PathVariable String identifier, @RequestBody KnowledgeDomainDto knowledgeDomainDto) {
        KnowledgeDomainDto patchedEntity = serviceCategoryServiceV1.patchKnowledgeDomain(identifier, knowledgeDomainDto);
        return ResponseEntity.ok(patchedEntity);
    }

    @PostMapping(value = "/{identifier}/knowledgeDomains")
    public ResponseEntity<KnowledgeDomainDto> postKnowledgeDomainByServiceCategoryId(@PathVariable String identifier, @RequestBody KnowledgeDomainDto knowledgeDomainDto) {
        KnowledgeDomainDto patchedEntity = serviceCategoryServiceV1.postKnowledgeDomain(identifier, knowledgeDomainDto);
        return ResponseEntity.ok(patchedEntity);
    }

    @DeleteMapping(value = "/{identifier}/knowledgeDomains")
    public ResponseEntity<List<KnowledgeDomainDto>> deleteKnowledgeDomainsByServiceCategoryId(@PathVariable String identifier, @RequestBody List<KnowledgeDomainDto> knowledgeDomainDto) {
        List<KnowledgeDomainDto> undeletedKnowledgeDomainDtos = serviceCategoryServiceV1.deleteKnowledgeDomains(identifier, knowledgeDomainDto);
        return ResponseEntity.ok(undeletedKnowledgeDomainDtos);
    }

    @GetMapping("/{identifier}")
    public ResponseEntity<ServiceCategoryDto> getServiceCategoryById(@PathVariable String identifier) {
        return ResponseEntity.ok(serviceCategoryServiceV1.getByIdentifier(identifier));
    }


    @GetMapping("/names")
    public ResponseEntity<List<String>> getServiceCategoryNames() {
        return ResponseEntity.ok(serviceCategoryServiceV1.getServiceCategoryNames());
    }


}
