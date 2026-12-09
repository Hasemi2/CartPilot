package com.cartpilot.mcpclient.api;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cartpilot.mcpclient.application.McpAgentChatService;
import com.cartpilot.mcpclient.application.RemoteChatUnavailableException;
import com.cartpilot.mcpclient.application.RemoteFailureReason;

import io.modelcontextprotocol.spec.McpTransportException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(McpAgentChatController.class)
class McpAgentChatApiTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private McpAgentChatService chatService;

	@Test
	void returnsMcpAgentAnswer() throws Exception {
		when(chatService.chat("무선 키보드를 검색해줘"))
				.thenReturn("무선 키보드 상품을 찾았습니다.");

		mockMvc.perform(post("/api/chat")
					.contentType(MediaType.APPLICATION_JSON)
					.content("""
							{"message":"무선 키보드를 검색해줘"}
							"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.answer").value("무선 키보드 상품을 찾았습니다."));
	}

	@Test
	void rejectsBlankMessage() throws Exception {
		mockMvc.perform(post("/api/chat")
					.contentType(MediaType.APPLICATION_JSON)
					.content("""
							{"message":"  "}
							"""))
				.andExpect(status().isBadRequest());
	}

	@Test
	void mapsMcpServerFailureToServiceUnavailable() throws Exception {
		when(chatService.chat("상품을 검색해줘"))
				.thenThrow(new RemoteChatUnavailableException(
						RemoteFailureReason.MCP_SERVER,
						new McpTransportException("connection failed")));

		mockMvc.perform(post("/api/chat")
					.contentType(MediaType.APPLICATION_JSON)
					.content("""
							{"message":"상품을 검색해줘"}
							"""))
				.andExpect(status().isServiceUnavailable())
				.andExpect(jsonPath("$.code").value("MCP_SERVER_UNAVAILABLE"));
	}
}
