package com.growhr.users.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.growhr.users.config.JwtProperties;
import com.growhr.users.domain.UserAccount;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class JwtService {

	private final Algorithm algorithm;
	private final long expirationMs;

	public JwtService(JwtProperties properties) {
		this.algorithm = Algorithm.HMAC256(properties.secret());
		this.expirationMs = properties.expirationMs();
	}

	public String generateAccessToken(UserAccount user) {
		Instant now = Instant.now();
		return JWT.create()
				.withSubject(user.getUsername())
				.withClaim("email", user.getEmail())
				.withClaim("role", user.getRole())
				.withIssuedAt(now)
				.withExpiresAt(now.plusMillis(expirationMs))
				.sign(algorithm);
	}

	public DecodedJWT verify(String token) {
		return JWT.require(algorithm).build().verify(token);
	}
}
