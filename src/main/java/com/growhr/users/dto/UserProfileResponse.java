package com.growhr.users.dto;

import com.growhr.users.domain.UserAccount;

import java.time.LocalDate;

public record UserProfileResponse(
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
		String role
) {

	public static UserProfileResponse from(UserAccount user) {
		return new UserProfileResponse(
				user.getFirstName(),
				user.getLastName(),
				user.getBirthDate(),
				user.getCity(),
				user.getCountry(),
				user.getAvatar(),
				user.getCompany(),
				user.getJobPosition(),
				user.getMobile(),
				user.getUsername(),
				user.getEmail(),
				user.getRole());
	}
}
