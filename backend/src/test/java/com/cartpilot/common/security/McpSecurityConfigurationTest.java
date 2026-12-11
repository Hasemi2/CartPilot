package com.cartpilot.common.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.UUID;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@ActiveProfiles({"local-lite", "mcp-server"})
@AutoConfigureMockMvc
@SpringBootTest(
		properties = {
			"spring.datasource.url=jdbc:h2:mem:cartpilot-mcp-security-test;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
			"CARTPILOT_JWT_SECRET=test-secret-that-is-at-least-32-bytes-long"
		})
class McpSecurityConfigurationTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void rejectsUnauthenticatedMcpRequest() throws Exception {
		var result = mockMvc.perform(post("/mcp").contentType("application/json").content("{}"))
				.andExpect(status().isUnauthorized())
				.andReturn();

		assertThat(result.getResponse().getHeader("WWW-Authenticate"))
				.startsWith("Bearer");
	}

	@Test
	void acceptsValidBearerTokenAtMcpBoundary() throws Exception {
		SecretKey signingKey = new SecretKeySpec(
				"test-secret-that-is-at-least-32-bytes-long".getBytes(StandardCharsets.UTF_8), "HmacSHA256");
		String token = NimbusJwtEncoder.withSecretKey(signingKey).build().encode(JwtEncoderParameters.from(
				JwsHeader.with(MacAlgorithm.HS256).build(),
				JwtClaimsSet.builder()
						.subject("20000000-0000-0000-0000-000000000002")
						.expiresAt(Instant.now().plusSeconds(300))
						.build()))
				.getTokenValue();

		var result = mockMvc.perform(post("/mcp")
					.header("Authorization", "Bearer " + token)
					.contentType("application/json")
					.content("{}"))
				.andReturn();

		assertThat(result.getResponse().getStatus()).isNotEqualTo(401);
	}
}
