package com.futuredyme.ServiceLayers.Experimental;

import com.futuredyme.Dto.OrganizationWorkHierarchyDto;
import com.futuredyme.Dto.mapping.OrganizationWorkHierarchyMapper;
import com.futuredyme.EntityViews.Party.OrganizationWorkHierarchyRepository;
import com.futuredyme.Poi.Xssf.DtoAdaptors.DtoListToSheetProcessor;
import com.futuredyme.Poi.Xssf.DtoAdaptors.OrganizationWorkHierarchyRow;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

@RestController()
@RequestMapping(value = "/xlsx")
public class XlsxController {

    private final OrganizationWorkHierarchyRepository organizationWorkHierarchyRepository;
    private final OrganizationWorkHierarchyMapper organizationWorkHierarchyMapper;

    public XlsxController(OrganizationWorkHierarchyRepository organizationWorkHierarchyRepository,
                          OrganizationWorkHierarchyMapper organizationWorkHierarchyMapper) {
        this.organizationWorkHierarchyRepository = organizationWorkHierarchyRepository;
        this.organizationWorkHierarchyMapper = organizationWorkHierarchyMapper;
    }

    @GetMapping("/download")
    public ResponseEntity<byte[]> downloadXlsx() {
        try (Workbook workbook = new XSSFWorkbook()) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            DtoListToSheetProcessor<OrganizationWorkHierarchyDto> toSheet
                    = new DtoListToSheetProcessor<>(new OrganizationWorkHierarchyRow());
            List<OrganizationWorkHierarchyDto> dtoList = organizationWorkHierarchyRepository.findAll().stream().map(organizationWorkHierarchyMapper::toDto).toList();
            toSheet.createSheet(dtoList, workbook);
            workbook.write(out);

            // Set response headers
            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=sample.xlsx");
            headers.add(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

            // Return the file as a byte array
            return new ResponseEntity<>(out.toByteArray(), headers, HttpStatus.OK);
        } catch (IOException e) {
            // Handle error
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(("Error creating Excel file: " + e.getMessage()).getBytes());
        }
    }

}
