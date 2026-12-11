package com.cartpilot.common.security;

import java.util.UUID;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!mcp-server")
public class FixedCurrentUserProvider implements CurrentUserProvider {

	private static final UUID FIXED_USER_ID = UUID.fromString("20000000-0000-0000-0000-000000000001");

	@Override
	public UUID currentUserId() {
		return FIXED_USER_ID;
	}
}
