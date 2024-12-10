package com.futuredyme.Poi.Xssf.DtoAdaptors;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;

import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Function;

public final class CellMapping<Dto, Field> {
    private final Function<Dto, Field> dtoReference;
    private final BiConsumer<Cell, Field> cellFieldReference;

    public CellMapping(Function<Dto, Field> dtoReference, BiConsumer<Cell, Field> cellFieldReference) {
        this.dtoReference = dtoReference;
        this.cellFieldReference = cellFieldReference;
    }

    public Cell addToRow(Dto dto, int i, Row row) {
        Cell cell = row.createCell(i);
        Field value = dtoReference.apply(dto);
        cellFieldReference.accept(cell, value);
        return cell;
    }


    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (CellMapping) obj;
        return Objects.equals(this.dtoReference, that.dtoReference) &&
                Objects.equals(this.cellFieldReference, that.cellFieldReference);
    }

    @Override
    public int hashCode() {
        return Objects.hash(dtoReference, cellFieldReference);
    }

    @Override
    public String toString() {
        return "CellMapping[" +
                "dtoReference=" + dtoReference + ", " +
                "cellFieldReference=" + cellFieldReference + ']';
    }


}
