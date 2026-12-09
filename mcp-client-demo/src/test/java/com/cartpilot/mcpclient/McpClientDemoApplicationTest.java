package com.cartpilot.mcpclient;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@ActiveProfiles("test")
@SpringBootTest
class McpClientDemoApplicationTest {

	@MockitoBean
	private ChatClient chatClient;

	@Test
	void contextLoads() {
	}
}
