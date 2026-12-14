package com.growhr.users.service;

import com.growhr.users.domain.UserAccount;
import com.growhr.users.dto.BatchImportResponse;
import com.growhr.users.dto.UserData;
import com.growhr.users.repo.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class UserImportServiceTest {

	@Autowired
	private UserImportService userImportService;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@BeforeEach
	void clean() {
		userRepository.deleteAll();
	}

	@Test
	void encodesPasswordAndSkipsDuplicates() {
		UserData camille = user("camille.bernard", "camille.bernard@orange.fr", "user");
		UserData sameEmail = user("camille.autre", "camille.bernard@orange.fr", "user");
		UserData sameUsername = user("camille.bernard", "camille.autre@orange.fr", "admin");
		UserData invalid = user("ok.user", "pas-un-email", "user");
		UserData nadir = user("nadir.elamrani", "nadir.elamrani@gmail.com", "admin");

		BatchImportResponse first = userImportService.importUsers(List.of(camille, sameEmail, sameUsername, invalid, nadir));

		assertThat(first.total()).isEqualTo(5);
		assertThat(first.imported()).isEqualTo(2);
		assertThat(first.notImported()).isEqualTo(3);
		assertThat(userRepository.count()).isEqualTo(2);

		UserAccount stored = userRepository.findByEmailIgnoreCase(camille.email()).orElseThrow();
		assertThat(stored.getPasswordHash()).isNotEqualTo(camille.password());
		assertThat(stored.getPasswordHash()).startsWith("$2");
		assertThat(passwordEncoder.matches(camille.password(), stored.getPasswordHash())).isTrue();

		BatchImportResponse second = userImportService.importUsers(List.of(camille, nadir));
		assertThat(second.total()).isEqualTo(2);
		assertThat(second.imported()).isZero();
		assertThat(second.notImported()).isEqualTo(2);
		assertThat(userRepository.count()).isEqualTo(2);
	}

	private static UserData user(String username, String email, String role) {
		return new UserData(
				"Camille",
				"Bernard",
				LocalDate.of(1992, 4, 18),
				"Lyon",
				"FR",
				"https://robohash.org/camille.png",
				"Atelier Nord",
				"Architecte logiciel",
				"+33 6 18 42 77 09",
				username,
				email,
				"aB3kP9qx",
				role);
	}
}
