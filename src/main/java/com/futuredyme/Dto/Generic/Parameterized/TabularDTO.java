package com.futuredyme.Dto.Generic.Parameterized;



import java.util.List;


public record TabularDTO<H, D>(Integer numberOfRows, Integer numberOfColumns, List<H> headerData,
                               List<CellDataAndMetaData<D>> cellDataAndMetaData) {
}
