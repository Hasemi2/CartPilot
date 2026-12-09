package com.cartpilot.agent.tool;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.cartpilot.cart.application.CartService;
import com.cartpilot.cart.infrastructure.CartItemRepository;
import com.cartpilot.cart.infrastructure.ShoppingCartRepository;

import io.modelcontextprotocol.server.McpServerFeatures.SyncToolSpecification;
import io.modelcontextprotocol.spec.McpSchema.CallToolRequest;
import io.modelcontextprotocol.spec.McpSchema.CallToolResult;
import io.modelcontextprotocol.spec.McpSchema.TextContent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.mcp.annotation.provider.tool.SyncMcpToolProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@ActiveProfiles("local-lite")
@SpringBootTest(
		webEnvironment = SpringBootTest.WebEnvironment.NONE,
		properties = "spring.datasource.url=jdbc:h2:mem:cartpilot-mcp-tools-test;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE")
class CartPilotMcpToolsIntegrationTest {

	private static final String KEYBOARD_ID = "10000000-0000-0000-0000-000000000001";

	@Autowired
	private CartPilotMcpTools cartPilotMcpTools;

	@Autowired
	private CartService cartService;

	@Autowired
	private CartItemRepository cartItemRepository;

	@Autowired
	private ShoppingCartRepository shoppingCartRepository;

	private List<SyncToolSpecification> toolSpecifications;

	@BeforeEach
	void setUp() {
		cartItemRepository.deleteAll();
		shoppingCartRepository.deleteAll();
		toolSpecifications = new SyncMcpToolProvider(List.of(cartPilotMcpTools))
				.getToolSpecifications();
	}

	@Test
	void exposesOnlyTheFiveReadOnlyMcpTools() {
		assertThat(toolSpecifications)
				.extracting(specification -> specification.tool().name())
				.containsExactlyInAnyOrder(
						"searchProducts",
						"getProductDetails",
						"checkStock",
						"getCart",
						"getOrderQuote");

		assertThat(toolSpecifications)
				.allSatisfy(specification -> {
					assertThat(specification.tool().annotations().readOnlyHint()).isTrue();
					assertThat(specification.tool().annotations().destructiveHint()).isFalse();
					assertThat(specification.tool().annotations().idempotentHint()).isTrue();
					assertThat(specification.tool().annotations().openWorldHint()).isFalse();
				});
	}

	@Test
	void executesReadOnlyMcpToolsThroughApplicationServicesAndH2() {
		String searchResult = call("searchProducts", Map.of("query", "무선 키보드"));
		assertThat(searchResult)
				.contains(KEYBOARD_ID)
				.contains("무선 키보드");

		String detailResult = call("getProductDetails", Map.of("productId", KEYBOARD_ID));
		assertThat(detailResult)
				.contains(KEYBOARD_ID)
				.contains("79000.00")
				.contains("KRW");

		String stockResult = call("checkStock", Map.of(
				"productId", KEYBOARD_ID,
				"quantity", 2));
		assertThat(stockResult)
				.contains(KEYBOARD_ID)
				.contains("\"available\":true");

		cartService.setItemQuantity(UUID.fromString(KEYBOARD_ID), 2);

		String currentCart = call("getCart", Map.of());
		assertThat(currentCart)
				.contains(KEYBOARD_ID)
				.contains("\"totalQuantity\":2")
				.contains("\"quantity\":2");

		String orderQuote = call("getOrderQuote", Map.of());
		assertThat(orderQuote)
				.contains(KEYBOARD_ID)
				.contains("\"totalAmount\":158000.00")
				.contains("\"currency\":\"KRW\"")
				.contains("\"orderable\":true");
	}

	private String call(String name, Map<String, Object> arguments) {
		SyncToolSpecification specification = tool(name);
		CallToolResult result = specification.callHandler()
				.apply(null, CallToolRequest.builder(name)
						.arguments(arguments)
						.build());

		assertThat(result.isError()).isNotEqualTo(true);
		return result.content().stream()
				.filter(TextContent.class::isInstance)
				.map(TextContent.class::cast)
				.map(TextContent::text)
				.reduce("", String::concat);
	}

	private SyncToolSpecification tool(String name) {
		return toolSpecifications.stream()
				.filter(specification -> specification.tool().name().equals(name))
				.findFirst()
				.orElseThrow();
	}
}
