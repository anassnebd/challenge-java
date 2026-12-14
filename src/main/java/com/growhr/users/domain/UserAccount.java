package com.growhr.users.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDate;

@Entity
@Table(name = "app_users", uniqueConstraints = {
		@UniqueConstraint(name = "uk_users_email", columnNames = "email"),
		@UniqueConstraint(name = "uk_users_username", columnNames = "username")
})
public class UserAccount {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 80)
	private String firstName;

	@Column(nullable = false, length = 80)
	private String lastName;

	@Column(nullable = false)
	private LocalDate birthDate;

	@Column(nullable = false, length = 120)
	private String city;

	@Column(nullable = false, length = 2)
	private String country;

	@Column(nullable = false, length = 500)
	private String avatar;

	@Column(nullable = false, length = 200)
	private String company;

	@Column(nullable = false, length = 150)
	private String jobPosition;

	@Column(nullable = false, length = 60)
	private String mobile;

	@Column(nullable = false, length = 60)
	private String username;

	@Column(nullable = false, length = 180)
	private String email;

	@Column(name = "password_hash", nullable = false, length = 100)
	private String passwordHash;

	@Column(nullable = false, length = 20)
	private String role;

	protected UserAccount() {
	}

	public UserAccount(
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
			String passwordHash,
			String role) {
		this.firstName = firstName;
		this.lastName = lastName;
		this.birthDate = birthDate;
		this.city = city;
		this.country = country;
		this.avatar = avatar;
		this.company = company;
		this.jobPosition = jobPosition;
		this.mobile = mobile;
		this.username = username;
		this.email = email;
		this.passwordHash = passwordHash;
		this.role = role;
	}

	public Long getId() {
		return id;
	}

	public String getFirstName() {
		return firstName;
	}

	public String getLastName() {
		return lastName;
	}

	public LocalDate getBirthDate() {
		return birthDate;
	}

	public String getCity() {
		return city;
	}

	public String getCountry() {
		return country;
	}

	public String getAvatar() {
		return avatar;
	}

	public String getCompany() {
		return company;
	}

	public String getJobPosition() {
		return jobPosition;
	}

	public String getMobile() {
		return mobile;
	}

	public String getUsername() {
		return username;
	}

	public String getEmail() {
		return email;
	}

	public String getPasswordHash() {
		return passwordHash;
	}

	public String getRole() {
		return role;
	}
}
