package com.cartpilot.mcpclient.api;

import io.swagger.v3.oas.annotations.media.Schema;

public record McpAgentErrorResponse(
		@Schema(description = "오류 코드", example = "MCP_SERVER_UNAVAILABLE") String code,
		@Schema(description = "사용자에게 표시할 오류 메시지") String message) {
}
