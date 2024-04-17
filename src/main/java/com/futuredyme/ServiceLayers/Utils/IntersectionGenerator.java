package com.futuredyme.ServiceLayers.Utils;

import com.futuredyme.Dto.Bespoke.IntersectionGeneratorMatrix;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class IntersectionGenerator<Row, Column, Cell> {

    private final Function<Row, Function<Column, Function<Integer, Cell>>> rowColumnCounterCellMapper;

    public IntersectionGenerator(Function<Row, Function<Column, Function<Integer, Cell>>> rowColumnCounterCellMapper) {
        this.rowColumnCounterCellMapper = rowColumnCounterCellMapper;
    }

    public List<Cell> generateFromMatrix(IntersectionGeneratorMatrix<Row, Column> generatorMatrix) {
        List<Cell> responseList = new ArrayList<>();
        List<Row> rowReferenceList = generatorMatrix.getRowReferenceList();
        List<Column> columnReferenceList = generatorMatrix.getColumnReferenceList();
        List<List<Integer>> matrix = generatorMatrix.getGeneratorMatrix();
        if (matrix.size() != rowReferenceList.size()) throw new IllegalArgumentException("Rows references not matching matrix size.");
        for (int j = 0; j < matrix.size(); j++) {
            List<Integer> rowGenerator = matrix.get(j);
            Row row = rowReferenceList.get(j);
            if (rowGenerator.size() != columnReferenceList.size())
                throw new IllegalArgumentException("Incomplete matrix supplied. Please provide 0 for null locations");
            for (int i = 0; i < rowGenerator.size(); i++) {
                Integer generationCount = rowGenerator.get(i);
                Column column = columnReferenceList.get(i);
                for (int k = 0; k < generationCount; k++) {
                    Cell nextCell = rowColumnCounterCellMapper
                            .apply(row)
                            .apply(column)
                            .apply(k);
                    responseList.add(nextCell);
                }
            }
        }
        return responseList;
    }
}
