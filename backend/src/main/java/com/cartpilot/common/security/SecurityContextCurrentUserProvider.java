package com.cartpilot.common.security;

import java.util.UUID;

import org.springframework.context.annotation.Profile;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;


@Component
@Profile("mcp-server")
public class SecurityContextCurrentUserProvider implements CurrentUserProvider {

	@Override
	public UUID currentUserId() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication instanceof JwtAuthenticationToken jwtAuthentication)) {
			throw new UnauthenticatedUserException();
		}

		String subject = jwtAuthentication.getToken().getSubject();
		if (subject == null || subject.isBlank()) {
			throw new UnauthenticatedUserException();
		}

		try {
			return UUID.fromString(subject);
		}
		catch (IllegalArgumentException exception) {
			throw new UnauthenticatedUserException(exception);
		}
	}
}
