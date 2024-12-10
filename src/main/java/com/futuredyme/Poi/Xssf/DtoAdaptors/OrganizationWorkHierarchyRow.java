package com.futuredyme.Poi.Xssf.DtoAdaptors;

import com.futuredyme.Dto.OrganizationWorkHierarchyDto;
import org.apache.poi.ss.usermodel.Cell;

import java.util.List;

public class OrganizationWorkHierarchyRow implements RowAdaptor<OrganizationWorkHierarchyDto> {

    @Override
    public List<CellMapping<OrganizationWorkHierarchyDto, ?>> getCellAdaptorList() {
        return List.of(
                new CellMapping<>(OrganizationWorkHierarchyDto::getName, Cell::setCellValue),
                new CellMapping<>(OrganizationWorkHierarchyDto::typeName, Cell::setCellValue),
                new CellMapping<>(OrganizationWorkHierarchyDto::parentNames, Cell::setCellValue),
                new CellMapping<>(OrganizationWorkHierarchyDto::workSchemaNodeName, Cell::setCellValue)
        );
    }
}
