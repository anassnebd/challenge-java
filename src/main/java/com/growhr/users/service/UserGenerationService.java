package com.growhr.users.service;

import com.growhr.users.dto.UserData;
import net.datafaker.Faker;
import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class UserGenerationService {

	public static final int MAX_COUNT = 10_000;

	private static final List<Locale> LOCALES = List.of(
			Locale.FRANCE,
			Locale.US,
			Locale.UK,
			Locale.GERMANY,
			Locale.ITALY,
			Locale.forLanguageTag("es-ES"),
			Locale.forLanguageTag("pt-PT"),
			Locale.forLanguageTag("pt-BR"),
			Locale.forLanguageTag("nl-NL"),
			Locale.forLanguageTag("pl-PL"),
			Locale.forLanguageTag("sv-SE"));

	public List<UserData> generate(int count) {
		if (count < 1 || count > MAX_COUNT) {
			throw new IllegalArgumentException("count doit être compris entre 1 et " + MAX_COUNT);
		}
		Map<Locale, Faker> fakers = new HashMap<>();
		Set<String> usernames = new HashSet<>();
		Set<String> emails = new HashSet<>();
		List<UserData> users = new ArrayList<>(count);
		int guard = 0;
		while (users.size() < count) {
			if (++guard > count * 40) {
				throw new IllegalStateException("Impossible de générer suffisamment d'utilisateurs uniques");
			}
			Locale locale = LOCALES.get(ThreadLocalRandom.current().nextInt(LOCALES.size()));
			Faker faker = fakers.computeIfAbsent(locale, Faker::new);
			UserData user = tryGenerate(faker, locale, usernames, emails);
			if (user != null) {
				users.add(user);
			}
		}
		return users;
	}

	private UserData tryGenerate(Faker faker, Locale locale, Set<String> usernames, Set<String> emails) {
		String firstName = clean(faker.name().firstName());
		String lastName = clean(faker.name().lastName());
		String city = clean(faker.address().city());
		String company = clean(faker.company().name());
		String jobPosition = clean(faker.job().position());
		String mobile = clean(faker.phoneNumber().cellPhone());
		String country = locale.getCountry();
		LocalDate birthDate = faker.timeAndDate().birthday(18, 75);
		String role = faker.bool().bool() ? "admin" : "user";
		String password = faker.credentials().password(6, 10, true, false, true, true);
		String avatar = faker.avatar().image();

		String base = slug(firstName + "." + lastName);
		if (base.length() < 3) {
			base = slug(faker.credentials().username());
		}
		if (base.length() < 3) {
			base = "u" + faker.numerify("######");
		}
		if (base.length() > 40) {
			base = base.substring(0, 40);
		}

		String probe = faker.internet().emailAddress(firstName + " " + lastName);
		int at = probe.lastIndexOf('@');
		String domain = at >= 0 ? probe.substring(at + 1).toLowerCase(Locale.ROOT) : "gmail.com";
		if (domain.contains("example") || domain.contains("test") || domain.contains("invalid")) {
			domain = "gmail.com";
		}

		String username = base;
		String email = username + "@" + domain;
		int suffix = 0;
		while (usernames.contains(username) || emails.contains(email)) {
			suffix++;
			username = base + suffix;
			email = username + "@" + domain;
			if (suffix > 1000) {
				return null;
			}
		}

		if (!acceptable(firstName, lastName, city, company, jobPosition, mobile, username, email, avatar)
				|| !avatar.startsWith("https://")
				|| password.length() < 6
				|| password.length() > 10
				|| mobile.chars().filter(Character::isDigit).count() < 6) {
			return null;
		}

		usernames.add(username);
		emails.add(email);
		return new UserData(
				limit(firstName, 80),
				limit(lastName, 80),
				birthDate,
				limit(city, 120),
				country,
				limit(avatar, 500),
				limit(company, 200),
				limit(jobPosition, 150),
				limit(mobile, 60),
				limit(username, 60),
				limit(email, 180),
				password,
				role);
	}

	private static boolean acceptable(String... values) {
		for (String value : values) {
			if (value == null || value.isBlank()) {
				return false;
			}
			String normalized = value.toLowerCase(Locale.ROOT);
			if (normalized.contains("example")
					|| normalized.contains("placeholder")
					|| normalized.contains("lorem")
					|| normalized.matches(".*\\btest\\b.*")) {
				return false;
			}
		}
		return true;
	}

	private static String clean(String value) {
		if (value == null) {
			return "";
		}
		return value.trim().replaceAll("\\s+", " ");
	}

	private static String limit(String value, int max) {
		return value.length() <= max ? value : value.substring(0, max);
	}

	private static String slug(String value) {
		String normalized = Normalizer.normalize(value, Normalizer.Form.NFD)
				.replaceAll("\\p{M}+", "");
		return normalized.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9.]", "");
	}
}
