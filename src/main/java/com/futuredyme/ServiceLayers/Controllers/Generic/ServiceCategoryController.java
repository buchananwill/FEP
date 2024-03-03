package com.futuredyme.ServiceLayers.Controllers.Generic;

import com.futuredyme.ServiceLayers.Dto.Generic.KnowledgeLevelDto;
import com.futuredyme.ServiceLayers.Dto.Generic.ServiceCategoryDto;
import com.futuredyme.ServiceLayers.Services.Generic.ServiceCategoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
    @GetMapping(value = "/{id}/knowledgeLevels")

    public ResponseEntity<List<KnowledgeLevelDto>> getAllKnowledgeLevelsByServiceCategoryId(@PathVariable Long id) {
        List<KnowledgeLevelDto> list = serviceCategoryService.getKnowledgeLevelsByServiceCategoryId(id);
        return ResponseEntity.ok(list);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ServiceCategoryDto> getServiceCategoryById(@PathVariable Long id) {
        return ResponseEntity.ok(serviceCategoryService.getById(id));
    }


}
