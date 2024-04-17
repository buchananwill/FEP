package com.futuredyme.Dto.Bespoke;

import java.util.List;

public class IntersectionGeneratorMatrix<Row, Column> {

    private final List<Row> rowReferenceList;
    private final List<Column> columnReferenceList;
    private final List<List<Integer>> generatorMatrix;

    public List<Row> getRowReferenceList() {
        return rowReferenceList;
    }

    public List<Column> getColumnReferenceList() {
        return columnReferenceList;
    }

    public List<List<Integer>> getGeneratorMatrix() {
        return generatorMatrix;
    }

    public IntersectionGeneratorMatrix(List<Row> rowReferenceList, List<Column> columnReferenceList, List<List<Integer>> generatorMatrix) {
        this.rowReferenceList = rowReferenceList;
        this.columnReferenceList = columnReferenceList;
        this.generatorMatrix = generatorMatrix;
    }
}
