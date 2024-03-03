package com.futuredyme.ServiceLayers.Dto.Generic;

import org.javatozod.GenerateZodSchema;

@GenerateZodSchema
public class UserDTO {
    String name;
    String email;

    public UserDTO() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
