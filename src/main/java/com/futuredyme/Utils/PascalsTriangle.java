package com.futuredyme.Utils;

import java.util.ArrayList;
import java.util.List;

public class PascalsTriangle {
    private final List<List<Double>> triangle = new ArrayList<>();

    public PascalsTriangle(int maxRow) {
        generatePascalTriangle(maxRow);
    }

    private void generatePascalTriangle(int maxRow) {
        for (int n = 0; n <= maxRow; n++) {
            List<Double> row = new ArrayList<>();
            for (int r = 0; r <= n; r++) {
                if (r == 0 || r == n) {
                    row.add(1D);
                } else {
                    Double value = triangle.get(n - 1).get(r - 1) + (triangle.get(n - 1).get(r));
                    row.add(value);
                }
            }
            triangle.add(row);
        }
    }

    public List<Double> getRow(int n) {
        if (n >= triangle.size()) {
            throw new IllegalArgumentException("Row number is out of the pre-computed range.");
        }
        return triangle.get(n);
    }

    public List<Double> getRowFractions(int n) {
        if (n >= triangle.size()) {
            throw new IllegalArgumentException("Row number is out of the pre-computed range.");
        }

        List<Double> rowN = triangle.get(n);
        Double denominator = Math.pow(2, n);

        return rowN.stream().map(numerator ->
            numerator / denominator).toList();
    }

}
