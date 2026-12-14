package com.growhr.users.dto;

import java.time.LocalDate;

public record UserData(
		String firstName,
		String lastName,
		LocalDate birthDate,
		String city,
		String country,
		String avatar,
		String company,
		String jobPosition,
		String mobile,
		String username,
		String email,
		String password,
		String role
) {
}
