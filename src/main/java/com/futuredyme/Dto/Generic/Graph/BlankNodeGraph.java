package com.futuredyme.Dto.Generic.Graph;

import org.javatozod.GenerateZodSchema;

import java.util.List;

@GenerateZodSchema
public record BlankNodeGraph(List<NodeDto> nodes, List<ClosureDto> closureDtos) {
}
