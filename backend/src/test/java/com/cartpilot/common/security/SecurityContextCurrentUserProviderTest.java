package com.cartpilot.common.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;

class SecurityContextCurrentUserProviderTest {

	private final SecurityContextCurrentUserProvider provider = new SecurityContextCurrentUserProvider();

	@AfterEach
	void clearSecurityContext() {
		SecurityContextHolder.clearContext();
	}

	@Test
	void returnsUserIdFromJwtSubject() {
		UUID userId = UUID.fromString("20000000-0000-0000-0000-000000000002");
		Jwt jwt = Jwt.withTokenValue("test-token")
				.header("alg", "HS256")
				.subject(userId.toString())
				.build();
		SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt, List.of()));

		assertThat(provider.currentUserId()).isEqualTo(userId);
	}

	@Test
	void rejectsMissingAuthentication() {
		assertThatThrownBy(provider::currentUserId)
				.isInstanceOf(UnauthenticatedUserException.class);
	}

	@Test
	void rejectsNonUuidJwtSubject() {
		Jwt jwt = Jwt.withTokenValue("test-token")
				.header("alg", "HS256")
				.subject("external-subject")
				.build();
		SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt, List.of()));

		assertThatThrownBy(provider::currentUserId)
				.isInstanceOf(UnauthenticatedUserException.class);
	}
}
