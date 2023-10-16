package com.futuredyme.REST.AcademicScheduling.DTO;

public class StudentDTO {
    private Long id;
    private String name;
    private int yearGroup;

    public StudentDTO() {
    }

    public StudentDTO(Long id, String name, int yearGroup) {
        this.id = id;
        this.name = name;
        this.yearGroup = yearGroup;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getYearGroup() {
        return yearGroup;
    }

    public void setYearGroup(int yearGroup) {
        this.yearGroup = yearGroup;
    }
}
