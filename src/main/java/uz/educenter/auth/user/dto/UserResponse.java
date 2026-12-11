package uz.educenter.auth.user.dto;

import uz.educenter.common.security.Role;

import java.time.Instant;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String fullName,
        String phone,
        String email,
        Role role,
        boolean active,
        Instant createdAt
) {
}
