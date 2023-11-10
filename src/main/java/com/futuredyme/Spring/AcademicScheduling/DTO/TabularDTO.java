package com.futuredyme.Spring.AcademicScheduling.DTO;

import java.util.List;

public record TabularDTO<H, D>(Integer numberOfRows, Integer numberOfColumns, List<H> headerData,
                               List<CellDataAndMetaData<D>> cellDataAndMetaData) {
}
