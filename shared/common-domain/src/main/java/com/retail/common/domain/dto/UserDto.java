package com.retail.common.domain.dto;

import com.retail.common.domain.enums.UserRole;
import java.util.UUID;

public record UserDto(UUID id, String fullName, String email, String phone, UserRole role) {}
