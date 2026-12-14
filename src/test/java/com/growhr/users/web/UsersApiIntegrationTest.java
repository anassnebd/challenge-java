package com.growhr.users.web;

import com.auth0.jwt.JWT;
import com.growhr.users.dto.AuthRequest;
import com.growhr.users.dto.AuthResponse;
import com.growhr.users.dto.UserData;
import com.growhr.users.repo.UserRepository;
import com.growhr.users.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class UsersApiIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private JsonMapper jsonMapper;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private JwtService jwtService;

	@BeforeEach
	void clean() {
		userRepository.deleteAll();
	}

	@Test
	void generateDownloadsAJsonFile() throws Exception {
		mockMvc.perform(get("/api/users/generate").param("count", "3"))
				.andExpect(status().isOk())
				.andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"users.json\""))
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
				.andExpect(jsonPath("$").isArray())
				.andExpect(jsonPath("$.length()").value(3))
				.andExpect(jsonPath("$[0].email").isNotEmpty())
				.andExpect(jsonPath("$[0].password").isNotEmpty())
				.andExpect(jsonPath("$[0].role").isNotEmpty());
	}

	@Test
	void rejectsInvalidCount() throws Exception {
		mockMvc.perform(get("/api/users/generate").param("count", "0"))
				.andExpect(status().isBadRequest());
		mockMvc.perform(get("/api/users/generate"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void fullAuthenticationAndProfileFlow() throws Exception {
		List<UserData> users = importGenerated(30);
		UserData admin = users.stream().filter(user -> "admin".equals(user.role())).findFirst().orElseThrow();
		UserData regular = users.stream().filter(user -> "user".equals(user.role())).findFirst().orElseThrow();

		String adminToken = login(admin.username(), admin.password());
		String emailToken = login(regular.email(), regular.password());

		assertThat(JWT.decode(adminToken).getClaim("email").asString()).isEqualTo(admin.email());
		assertThat(jwtService.verify(adminToken).getClaim("email").asString()).isEqualTo(admin.email());

		mockMvc.perform(post("/api/auth")
						.contentType(MediaType.APPLICATION_JSON)
						.content(jsonMapper.writeValueAsBytes(new AuthRequest(admin.username(), "mauvais-mot-de-passe"))))
				.andExpect(status().isUnauthorized());

		mockMvc.perform(get("/api/users/me"))
				.andExpect(status().isUnauthorized());

		mockMvc.perform(get("/api/users/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + emailToken))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.email").value(regular.email()))
				.andExpect(jsonPath("$.username").value(regular.username()))
				.andExpect(jsonPath("$.password").doesNotExist());

		mockMvc.perform(get("/api/users/" + admin.username()).header(HttpHeaders.AUTHORIZATION, "Bearer " + emailToken))
				.andExpect(status().isForbidden());

		mockMvc.perform(get("/api/users/" + regular.username()).header(HttpHeaders.AUTHORIZATION, "Bearer " + emailToken))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.username").value(regular.username()));

		mockMvc.perform(get("/api/users/" + regular.username()).header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.email").value(regular.email()));
	}

	@Test
	void secondUploadCountsExistingRowsAsNotImported() throws Exception {
		byte[] file = generatedFile(4);
		mockMvc.perform(multipart("/api/users/batch").file(jsonFile(file)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.total").value(4))
				.andExpect(jsonPath("$.imported").value(4))
				.andExpect(jsonPath("$.notImported").value(0));

		mockMvc.perform(multipart("/api/users/batch").file(jsonFile(file)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.imported").value(0))
				.andExpect(jsonPath("$.notImported").value(4));
	}

	@Test
	void rejectsAnInvalidUpload() throws Exception {
		MockMultipartFile file = new MockMultipartFile("file", "users.json", MediaType.APPLICATION_JSON_VALUE, "{".getBytes());
		mockMvc.perform(multipart("/api/users/batch").file(file))
				.andExpect(status().isBadRequest());
	}

	private List<UserData> importGenerated(int count) throws Exception {
		byte[] file = generatedFile(count);
		mockMvc.perform(multipart("/api/users/batch").file(jsonFile(file)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.imported").value(count));
		return jsonMapper.readValue(file, new TypeReference<List<UserData>>() {
		});
	}

	private byte[] generatedFile(int count) throws Exception {
		MvcResult result = mockMvc.perform(get("/api/users/generate").param("count", String.valueOf(count)))
				.andExpect(status().isOk())
				.andReturn();
		return result.getResponse().getContentAsByteArray();
	}

	private String login(String login, String password) throws Exception {
		MvcResult result = mockMvc.perform(post("/api/auth")
						.contentType(MediaType.APPLICATION_JSON)
						.content(jsonMapper.writeValueAsBytes(new AuthRequest(login, password))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.accessToken").isNotEmpty())
				.andReturn();
		return jsonMapper.readValue(result.getResponse().getContentAsByteArray(), AuthResponse.class).accessToken();
	}

	private static MockMultipartFile jsonFile(byte[] body) {
		return new MockMultipartFile("file", "users.json", MediaType.APPLICATION_JSON_VALUE, body);
	}
}
