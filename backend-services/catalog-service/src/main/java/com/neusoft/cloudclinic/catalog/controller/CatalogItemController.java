package com.neusoft.cloudclinic.catalog.controller;

import com.neusoft.cloudclinic.catalog.application.CatalogQueryService;
import com.neusoft.cloudclinic.catalog.domain.CatalogStatus;
import com.neusoft.cloudclinic.catalog.domain.MedicalItemType;
import com.neusoft.cloudclinic.catalog.domain.TemplateScope;
import com.neusoft.cloudclinic.catalog.dto.MedicalItemResponse;
import com.neusoft.cloudclinic.catalog.dto.MedicineResponse;
import com.neusoft.cloudclinic.catalog.dto.PrescriptionTemplateDetailResponse;
import com.neusoft.cloudclinic.catalog.dto.PrescriptionTemplateSummaryResponse;
import com.neusoft.cloudclinic.common.api.PageRequest;
import com.neusoft.cloudclinic.common.api.PageResult;
import com.neusoft.cloudclinic.common.api.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/catalog")
public class CatalogItemController {

    private final CatalogQueryService queryService;

    public CatalogItemController(CatalogQueryService queryService) {
        this.queryService = queryService;
    }

    @GetMapping("/medicines")
    public Result<PageResult<MedicineResponse>> listMedicines(@RequestParam(required = false) String keyword,
            @RequestParam(required = false) CatalogStatus status,
            PageRequest pageRequest) {
        return Result.success(queryService.listMedicines(keyword, status, pageRequest));
    }

    @GetMapping("/medical-items")
    public Result<PageResult<MedicalItemResponse>> listMedicalItems(@RequestParam(required = false) MedicalItemType itemType,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) CatalogStatus status,
            PageRequest pageRequest) {
        return Result.success(queryService.listMedicalItems(itemType, keyword, status, pageRequest));
    }

    @GetMapping("/prescription-templates")
    public Result<PageResult<PrescriptionTemplateSummaryResponse>> listTemplates(@RequestParam(required = false) TemplateScope scope,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Long doctorProfileId,
            @RequestParam(required = false) CatalogStatus status,
            PageRequest pageRequest) {
        return Result.success(queryService.listPrescriptionTemplates(scope, departmentId, doctorProfileId, status, pageRequest));
    }

    @GetMapping("/prescription-templates/{id}")
    public Result<PrescriptionTemplateDetailResponse> templateDetail(@PathVariable Long id) {
        return Result.success(queryService.getPrescriptionTemplate(id));
    }
}
