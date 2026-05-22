package com.bangjek.DTO.response;

import com.bangjek.entity.Role;
import java.time.LocalDateTime;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "UserResponse", description = "Response model for a user")
public class UserResponse {
    @Schema(description = "Unique user identifier", defaultValue = "1")
    public Long id;

    @Schema(description = "User full name", defaultValue = "John Doe")
    public String name;

    @Schema(description = "User email address", defaultValue = "john.doe@example.com")
    public String email;

    @Schema(description = "User phone number", defaultValue = "+628123456789")
    public String phone;

    @Schema(description = "User role", defaultValue = "CUSTOMER")
    public Role role;

    @Schema(description = "Account creation timestamp", defaultValue = "2026-05-22T10:30:00")
    public LocalDateTime createdAt;
}
