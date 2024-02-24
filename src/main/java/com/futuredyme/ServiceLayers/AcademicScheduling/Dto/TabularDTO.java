package com.futuredyme.ServiceLayers.AcademicScheduling.Dto;



import java.util.List;


public record TabularDTO<H, D>(Integer numberOfRows, Integer numberOfColumns, List<H> headerData,
                               List<CellDataAndMetaData<D>> cellDataAndMetaData) {
}
