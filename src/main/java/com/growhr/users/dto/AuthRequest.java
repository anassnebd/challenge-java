package com.growhr.users.dto;

import jakarta.validation.constraints.NotBlank;

public record AuthRequest(
		@NotBlank(message = "username est obligatoire") String username,
		@NotBlank(message = "password est obligatoire") String password
) {
}
