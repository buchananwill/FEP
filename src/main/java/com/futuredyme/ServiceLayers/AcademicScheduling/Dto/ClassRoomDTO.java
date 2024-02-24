package com.futuredyme.ServiceLayers.AcademicScheduling.Dto;

import org.javatozod.GenerateZodSchema;

@GenerateZodSchema
public class ClassRoomDTO {

    String uuid;
    private String name;
    private String floor;
    private String building;

    public ClassRoomDTO(Long uuid, String name) {
        this.name = name;
        this.uuid = uuid.toString();
    }

    public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getFloor() {
        return floor;
    }

    public void setFloor(String floor) {
        this.floor = floor;
    }

    public String getBuilding() {
        return building;
    }

    public void setBuilding(String building) {
        this.building = building;
    }
}
