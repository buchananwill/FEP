package com.futuredyme.Poi.Xssf.DtoAdaptors;

import org.apache.poi.ss.usermodel.Cell;

import java.util.List;
import java.util.function.BiConsumer;

public interface RowAdaptor<T> {

    List<CellMapping<T, ?>> getCellAdaptorList();
}
