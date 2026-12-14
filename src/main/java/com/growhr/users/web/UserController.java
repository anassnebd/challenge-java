package com.growhr.users.web;

import com.growhr.users.dto.BatchImportResponse;
import com.growhr.users.dto.UserData;
import com.growhr.users.dto.UserProfileResponse;
import com.growhr.users.error.InvalidImportFileException;
import com.growhr.users.security.UserPrincipal;
import com.growhr.users.service.UserGenerationService;
import com.growhr.users.service.UserImportService;
import com.growhr.users.service.UserProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Utilisateurs")
@Validated
public class UserController {

	private static final MediaType JSON_UTF8 = new MediaType("application", "json", StandardCharsets.UTF_8);

	private final UserGenerationService userGenerationService;
	private final UserImportService userImportService;
	private final UserProfileService userProfileService;
	private final JsonMapper jsonMapper;

	public UserController(
			UserGenerationService userGenerationService,
			UserImportService userImportService,
			UserProfileService userProfileService,
			JsonMapper jsonMapper) {
		this.userGenerationService = userGenerationService;
		this.userImportService = userImportService;
		this.userProfileService = userProfileService;
		this.jsonMapper = jsonMapper;
	}

	@GetMapping("/generate")
	@Operation(summary = "Génère un fichier JSON d'utilisateurs",
			description = "Déclenche le téléchargement d'un fichier users.json. Le contenu n'est pas affiché dans le navigateur.")
	public ResponseEntity<byte[]> generate(
			@RequestParam @Min(value = 1, message = "count doit être au moins 1")
			@Max(value = UserGenerationService.MAX_COUNT, message = "count ne peut pas dépasser 10000") int count) {
		List<UserData> users = userGenerationService.generate(count);
		byte[] body = jsonMapper.writerWithDefaultPrettyPrinter().writeValueAsBytes(users);
		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"users.json\"")
				.contentType(JSON_UTF8)
				.contentLength(body.length)
				.body(body);
	}

	@PostMapping(value = "/batch", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Importe un fichier JSON d'utilisateurs",
			description = "Les doublons d'email ou de username sont ignorés. Le mot de passe est encodé avant l'enregistrement.")
	public BatchImportResponse batch(@RequestParam("file") MultipartFile file) {
		if (file == null || file.isEmpty()) {
			throw new InvalidImportFileException("Le fichier est vide");
		}
		try {
			List<UserData> users = jsonMapper.readValue(file.getInputStream(), new TypeReference<List<UserData>>() {
			});
			if (users == null) {
				throw new InvalidImportFileException("Le fichier JSON est invalide");
			}
			return userImportService.importUsers(users);
		}
		catch (JacksonException | IOException ex) {
			throw new InvalidImportFileException("Le fichier JSON est invalide");
		}
	}

	@GetMapping(value = "/me", produces = MediaType.APPLICATION_JSON_VALUE)
	@SecurityRequirement(name = "bearerAuth")
	@Operation(summary = "Consulte le profil de l'utilisateur connecté")
	public UserProfileResponse me(@AuthenticationPrincipal UserPrincipal principal) {
		return userProfileService.currentProfile(principal);
	}

	@GetMapping(value = "/{username}", produces = MediaType.APPLICATION_JSON_VALUE)
	@SecurityRequirement(name = "bearerAuth")
	@Operation(summary = "Consulte un profil par username",
			description = "Un administrateur peut consulter n'importe quel profil. Un utilisateur simple ne peut consulter que le sien.")
	public UserProfileResponse byUsername(
			@AuthenticationPrincipal UserPrincipal principal,
			@PathVariable String username) {
		return userProfileService.profileByUsername(principal, username);
	}
}
