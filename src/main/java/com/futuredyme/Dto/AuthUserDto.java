package com.futuredyme.Dto;

import com.futuredyme.Entities.Auth.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

import java.io.Serializable;
import java.util.UUID;

/**
 * DTO for {@link User}
 */
public record AuthUserDto(UUID id, @Size(max = 255) @Email String email) implements Serializable {
}