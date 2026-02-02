package com.webtrak.auth.dto;

import com.webtrak.auth.entity.UserStatus;
import com.webtrak.auth.entity.UserType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateUserRequest {

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
    private String password;

    private String firstName;
    private String lastName;

    @Size(max = 50)
    private String employeeId;

    @NotNull(message = "User type is required")
    private UserType userType;

    @NotNull(message = "Status is required")
    private UserStatus status;

    @NotNull(message = "At least one role is required")
    private Set<String> roles;
}
