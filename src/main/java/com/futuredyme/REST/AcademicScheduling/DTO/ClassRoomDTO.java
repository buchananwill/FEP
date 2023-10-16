package com.futuredyme.REST.AcademicScheduling.DTO;

import java.util.UUID;

public class ClassRoomDTO {

    String assetUUID;
    private String name;
    private String floor;
    private String building;

    public ClassRoomDTO(UUID assetUUID, String name) {
        this.name = name;
        this.assetUUID = assetUUID.toString();
    }

    public String getAssetUUID() {
        return assetUUID;
    }

    public void setAssetUUID(String assetUUID) {
        this.assetUUID = assetUUID;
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
