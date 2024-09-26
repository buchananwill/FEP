package com.futuredyme.Dto;

import jakarta.validation.constraints.Size;

import java.lang.annotation.Annotation;
import java.lang.reflect.Constructor;
import java.lang.reflect.Parameter;
import java.util.List;

public record TestDto(
        String isString,
        @Size(min = 1, max = 10)
        List<String> stringList
) {


        public static void main(String[] args) {
            Constructor<?>[] constructors = TestDto.class.getDeclaredConstructors();
            for (Constructor<?> constructor : constructors) {
                Parameter[] parameters = constructor.getParameters();
                for (Parameter parameter : parameters) {
                    System.out.println("Parameter: " + parameter.getName());
                    Annotation[] annotations = parameter.getAnnotations();
                    if (annotations.length == 0) System.out.println("No annotations");
                    for (Annotation annotation : annotations) {
                        System.out.println("Annotation: " + annotation);
                    }
                }
            }
        }


    @Override
    public List<String> stringList() {
        return stringList;
    }

    @Override
    public String toString() {
        return "TestDto[" +
                "isString=" + isString + ", " +
                "stringList=" + stringList + ']';
    }

}
