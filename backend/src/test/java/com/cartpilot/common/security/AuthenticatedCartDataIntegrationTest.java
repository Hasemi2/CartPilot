package com.cartpilot.common.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.UUID;

import com.cartpilot.agent.tool.CartPilotMcpTools;
import com.cartpilot.cart.application.CartService;
import com.cartpilot.cart.infrastructure.CartItemRepository;
import com.cartpilot.cart.infrastructure.ShoppingCartRepository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.test.context.ActiveProfiles;

@ActiveProfiles({"local-lite", "mcp-server"})
@SpringBootTest(
		properties = {
			"spring.datasource.url=jdbc:h2:mem:cartpilot-authenticated-cart-test;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
			"CARTPILOT_JWT_SECRET=test-secret-that-is-at-least-32-bytes-long"
		})
class AuthenticatedCartDataIntegrationTest {

	private static final UUID USER_A = UUID.fromString("20000000-0000-0000-0000-000000000002");
	private static final UUID USER_B = UUID.fromString("20000000-0000-0000-0000-000000000003");
	private static final UUID KEYBOARD_ID = UUID.fromString("10000000-0000-0000-0000-000000000001");

	@Autowired
	private CartService cartService;

	@Autowired
	private CartPilotMcpTools mcpTools;

	@Autowired
	private CartItemRepository cartItemRepository;

	@Autowired
	private ShoppingCartRepository shoppingCartRepository;

	@BeforeEach
	void clearCartsAndAuthenticateUserA() {
		cartItemRepository.deleteAll();
		shoppingCartRepository.deleteAll();
		authenticateAs(USER_A);
	}

	@AfterEach
	void clearSecurityContext() {
		SecurityContextHolder.clearContext();
	}

	@Test
	void mcpCartLookupUsesAuthenticatedUserInsteadOfToolInput() {
		cartService.setItemQuantity(KEYBOARD_ID, 2);

		authenticateAs(USER_B);
		assertThat(mcpTools.getCart().totalQuantity()).isZero();

		authenticateAs(USER_A);
		assertThat(mcpTools.getCart().totalQuantity()).isEqualTo(2);
		assertThat(mcpTools.getCart().items())
				.extracting(item -> item.productId())
				.containsExactly(KEYBOARD_ID);
	}

	private void authenticateAs(UUID userId) {
		Jwt jwt = Jwt.withTokenValue("test-token-" + userId)
				.header("alg", "HS256")
				.subject(userId.toString())
				.build();
		SecurityContextHolder.getContext()
				.setAuthentication(new JwtAuthenticationToken(jwt, List.of()));
	}
}
