package com.cartpilot.mcpclient.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.modelcontextprotocol.spec.McpTransportException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.retry.NonTransientAiException;

class McpAgentChatServiceTest {

	private ChatClient.ChatClientRequestSpec requestSpec;
	private ChatClient.CallResponseSpec responseSpec;
	private McpAgentChatService chatService;

	@BeforeEach
	void setUp() {
		ChatClient chatClient = mock(ChatClient.class);
		requestSpec = mock(ChatClient.ChatClientRequestSpec.class);
		responseSpec = mock(ChatClient.CallResponseSpec.class);

		when(chatClient.prompt()).thenReturn(requestSpec);
		when(requestSpec.user(org.mockito.ArgumentMatchers.anyString())).thenReturn(requestSpec);
		when(requestSpec.call()).thenReturn(responseSpec);

		chatService = new McpAgentChatService(chatClient);
	}

	@Test
	void returnsFinalAnswerFromChatClient() {
		when(responseSpec.content()).thenReturn("무선 키보드 재고는 10개입니다.");

		String answer = chatService.chat("  무선 키보드 재고를 알려줘  ");

		assertThat(answer).isEqualTo("무선 키보드 재고는 10개입니다.");
	}

	@Test
	void classifiesMcpTransportFailure() {
		when(responseSpec.content()).thenThrow(new McpTransportException("connection failed"));

		assertThatThrownBy(() -> chatService.chat("상품을 검색해줘"))
				.isInstanceOfSatisfying(RemoteChatUnavailableException.class,
						exception -> assertThat(exception.reason()).isEqualTo(RemoteFailureReason.MCP_SERVER));
	}

	@Test
	void classifiesAiProviderFailure() {
		when(responseSpec.content()).thenThrow(new NonTransientAiException("invalid API key"));

		assertThatThrownBy(() -> chatService.chat("상품을 검색해줘"))
				.isInstanceOfSatisfying(RemoteChatUnavailableException.class,
						exception -> assertThat(exception.reason()).isEqualTo(RemoteFailureReason.AI_MODEL));
	}

	@Test
	void propagatesUnknownProgrammingFailure() {
		IllegalStateException failure = new IllegalStateException("unexpected");
		when(responseSpec.content()).thenThrow(failure);

		assertThatThrownBy(() -> chatService.chat("상품을 검색해줘"))
				.isSameAs(failure);
	}
}
