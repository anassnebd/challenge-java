package com.growhr.users.service;

import com.growhr.users.dto.UserData;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class UserGenerationServiceTest {

	private final UserGenerationService service = new UserGenerationService();

	@Test
	void generatesRealisticUniqueUsers() {
		List<UserData> users = service.generate(40);
		assertThat(users).hasSize(40);

		Set<String> emails = new HashSet<>();
		Set<String> usernames = new HashSet<>();
		LocalDate today = LocalDate.now();

		for (UserData user : users) {
			assertThat(user.firstName()).isNotBlank();
			assertThat(user.lastName()).isNotBlank();
			assertThat(user.city()).isNotBlank();
			assertThat(user.company()).isNotBlank();
			assertThat(user.jobPosition()).isNotBlank();
			assertThat(user.mobile()).containsPattern(".*\\d.*");
			assertThat(user.country()).matches("[A-Z]{2}");
			assertThat(user.avatar()).startsWith("https://robohash.org/").endsWith(".png");
			assertThat(user.email()).matches("^[a-z0-9.]+@[a-z0-9.-]+\\.[a-z]{2,}$");
			assertThat(user.email()).doesNotContain("example");
			assertThat(user.username()).matches("[a-z0-9.]{3,60}");
			assertThat(user.password()).matches("[A-Za-z0-9]{6,10}");
			assertThat(user.role()).isIn("admin", "user");
			assertThat(user.birthDate()).isBetween(today.minusYears(76), today.minusYears(17));
			assertThat(emails.add(user.email())).isTrue();
			assertThat(usernames.add(user.username())).isTrue();
			assertThat(user.firstName().toLowerCase()).doesNotContain("example");
			assertThat(user.company().toLowerCase()).doesNotContain("example");
		}

		assertThat(users).anyMatch(user -> "admin".equals(user.role()));
		assertThat(users).anyMatch(user -> "user".equals(user.role()));
	}
}
