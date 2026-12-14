package com.growhr.users.service;

import com.growhr.users.domain.UserAccount;
import com.growhr.users.dto.AuthRequest;
import com.growhr.users.dto.AuthResponse;
import com.growhr.users.error.InvalidCredentialsException;
import com.growhr.users.repo.UserRepository;
import com.growhr.users.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;

	public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.jwtService = jwtService;
	}

	public AuthResponse authenticate(AuthRequest request) {
		String login = request.username().trim();
		UserAccount user = userRepository.findByUsernameIgnoreCaseOrEmailIgnoreCase(login, login)
				.orElseThrow(InvalidCredentialsException::new);
		if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
			throw new InvalidCredentialsException();
		}
		return new AuthResponse(jwtService.generateAccessToken(user));
	}
}
