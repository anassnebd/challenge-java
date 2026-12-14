package com.growhr.users.web;

import com.growhr.users.dto.AuthRequest;
import com.growhr.users.dto.AuthResponse;
import com.growhr.users.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentification")
public class AuthController {

	private final AuthService authService;

	public AuthController(AuthService authService) {
		this.authService = authService;
	}

	@PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Connexion et génération d'un JWT",
			description = "Le champ username accepte le nom d'utilisateur ou l'adresse email. Le jeton contient l'email.")
	public AuthResponse login(@Valid @RequestBody AuthRequest request) {
		return authService.authenticate(request);
	}
}
