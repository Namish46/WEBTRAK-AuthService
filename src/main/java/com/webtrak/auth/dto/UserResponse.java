package com.webtrak.auth.dto;

import com.webtrak.auth.entity.UserStatus;
import com.webtrak.auth.entity.UserType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {

    private Long id;
    private String email;
    private String firstName;
    private String lastName;
    private String employeeId;
    private UserStatus status;
    private UserType userType;
    private Set<String> roles;
    private Instant createdAt;
}
