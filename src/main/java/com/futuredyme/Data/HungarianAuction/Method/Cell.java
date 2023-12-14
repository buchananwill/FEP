package com.futuredyme.Data.HungarianAuction.Method;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

public class Cell<T> {

    private static final AtomicInteger cellIdCounter = new AtomicInteger();
    private final int id;
    private final int row;
    private final int column;
    private T value;

    public Cell(int rowIndex, int columnIndex, T initialValue) {
        row = rowIndex;
        column = columnIndex;
        this.value = initialValue;
        id = getNextId();
    }




    private static int getNextId() {
        return cellIdCounter.getAndIncrement();
    }


    public Cell(int row, int column) {
        this.row = row;
        this.column = column;
        id = getNextId();
    }

    public Cell<T> copyCell() {
        return new Cell<>(row, column, value);
    }

    public int getRow() {
        return row;
    }

    public int getColumn() {
        return column;
    }

    public T getValue() {
        return value;
    }

    public void setValue(T value) {
        this.value = value;
    }

    @Override
    public int hashCode() {
        return Objects.hash(row, column);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Cell<?> cell)) return false;
        return getRow() == cell.getRow() && getColumn() == cell.getColumn();
    }

    public int getId() {
        return id;
    }
}
