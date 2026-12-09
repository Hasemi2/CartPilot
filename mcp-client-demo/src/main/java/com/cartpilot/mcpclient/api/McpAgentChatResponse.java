package com.cartpilot.mcpclient.api;

import io.swagger.v3.oas.annotations.media.Schema;

public record McpAgentChatResponse(
		@Schema(description = "외부 LLM이 MCP Tool 결과를 바탕으로 생성한 최종 답변")
		String answer) {
}
