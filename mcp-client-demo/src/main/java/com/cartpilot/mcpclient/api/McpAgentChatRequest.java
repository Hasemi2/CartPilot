package com.cartpilot.mcpclient.api;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record McpAgentChatRequest(
		@NotBlank
		@Size(max = 1000)
		@Schema(description = "MCP Tool을 사용할 수 있는 자연어 요청", example = "무선 키보드를 검색하고 2개 구매 가능한지 알려줘")
		String message) {
}
