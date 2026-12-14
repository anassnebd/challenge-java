package com.growhr.users.security;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.growhr.users.repo.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

	private final JwtService jwtService;
	private final UserRepository userRepository;

	public JwtAuthenticationFilter(JwtService jwtService, UserRepository userRepository) {
		this.jwtService = jwtService;
		this.userRepository = userRepository;
	}

	@Override
	protected void doFilterInternal(
			HttpServletRequest request,
			HttpServletResponse response,
			FilterChain filterChain) throws ServletException, IOException {
		String header = request.getHeader(HttpHeaders.AUTHORIZATION);
		if (header != null && header.startsWith("Bearer ")) {
			String token = header.substring(7).trim();
			if (!token.isEmpty()) {
				authenticate(token);
			}
		}
		filterChain.doFilter(request, response);
	}

	private void authenticate(String token) {
		try {
			DecodedJWT jwt = jwtService.verify(token);
			String email = jwt.getClaim("email").asString();
			if (email == null || email.isBlank()) {
				return;
			}
			userRepository.findByEmailIgnoreCase(email).ifPresent(user -> {
				UserPrincipal principal = new UserPrincipal(user);
				UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
						principal,
						null,
						principal.getAuthorities());
				SecurityContextHolder.getContext().setAuthentication(authentication);
			});
		}
		catch (JWTVerificationException ex) {
			SecurityContextHolder.clearContext();
		}
	}
}
