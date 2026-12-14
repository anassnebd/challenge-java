package com.growhr.users.service;

import com.growhr.users.domain.UserAccount;
import com.growhr.users.dto.BatchImportResponse;
import com.growhr.users.dto.UserData;
import com.growhr.users.repo.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class UserImportService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	public UserImportService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Transactional
	public BatchImportResponse importUsers(List<UserData> users) {
		int imported = 0;
		int notImported = 0;
		Set<String> emails = new HashSet<>();
		Set<String> usernames = new HashSet<>();

		for (UserData user : users) {
			NormalizedUser normalized = normalize(user);
			if (normalized == null) {
				notImported++;
				continue;
			}
			boolean emailReserved = emails.add(normalized.email());
			boolean usernameReserved = usernames.add(normalized.username());
			boolean duplicate = !emailReserved
					|| !usernameReserved
					|| userRepository.existsByEmailIgnoreCase(normalized.email())
					|| userRepository.existsByUsernameIgnoreCase(normalized.username());
			if (duplicate) {
				if (emailReserved) {
					emails.remove(normalized.email());
				}
				if (usernameReserved) {
					usernames.remove(normalized.username());
				}
				notImported++;
				continue;
			}
			userRepository.save(normalized.toAccount(passwordEncoder.encode(normalized.rawPassword())));
			imported++;
		}
		return new BatchImportResponse(users.size(), imported, notImported);
	}

	private NormalizedUser normalize(UserData user) {
		if (user == null || user.birthDate() == null || user.birthDate().isAfter(LocalDate.now())) {
			return null;
		}
		String firstName = text(user.firstName(), 80);
		String lastName = text(user.lastName(), 80);
		String city = text(user.city(), 120);
		String country = user.country() == null ? "" : user.country().trim().toUpperCase(Locale.ROOT);
		String avatar = text(user.avatar(), 500);
		String company = text(user.company(), 200);
		String jobPosition = text(user.jobPosition(), 150);
		String mobile = text(user.mobile(), 60);
		String username = user.username() == null ? "" : user.username().trim().toLowerCase(Locale.ROOT);
		String email = user.email() == null ? "" : user.email().trim().toLowerCase(Locale.ROOT);
		String password = user.password() == null ? "" : user.password();
		String role = user.role() == null ? "" : user.role().trim().toLowerCase(Locale.ROOT);

		if (firstName.isBlank()
				|| lastName.isBlank()
				|| city.isBlank()
				|| !country.matches("[A-Z]{2}")
				|| avatar.isBlank()
				|| company.isBlank()
				|| jobPosition.isBlank()
				|| mobile.isBlank()
				|| !username.matches("[a-z0-9.]{3,60}")
				|| !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
				|| email.length() > 180
				|| password.isBlank()
				|| password.length() > 72
				|| (!"admin".equals(role) && !"user".equals(role))) {
			return null;
		}
		return new NormalizedUser(
				firstName,
				lastName,
				user.birthDate(),
				city,
				country,
				avatar,
				company,
				jobPosition,
				mobile,
				username,
				email,
				password,
				role);
	}

	private static String text(String value, int max) {
		if (value == null) {
			return "";
		}
		String cleaned = value.trim().replaceAll("\\s+", " ");
		if (cleaned.length() > max) {
			return "";
		}
		return cleaned;
	}

	private record NormalizedUser(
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
			String rawPassword,
			String role) {

		private UserAccount toAccount(String passwordHash) {
			return new UserAccount(
					firstName,
					lastName,
					birthDate,
					city,
					country,
					avatar,
					company,
					jobPosition,
					mobile,
					username,
					email,
					passwordHash,
					role);
		}
	}
}
