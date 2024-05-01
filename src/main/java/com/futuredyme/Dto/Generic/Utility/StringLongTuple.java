package com.futuredyme.Dto.Generic.Utility;

import org.javatozod.GenerateZodSchema;

@GenerateZodSchema
public record StringLongTuple(String string, Long aLong) {
}
