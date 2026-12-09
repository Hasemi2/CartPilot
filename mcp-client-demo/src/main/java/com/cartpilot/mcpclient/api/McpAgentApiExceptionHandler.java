package com.cartpilot.mcpclient.api;

import com.cartpilot.mcpclient.application.RemoteChatUnavailableException;
import com.cartpilot.mcpclient.application.RemoteFailureReason;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = McpAgentChatController.class)
public class McpAgentApiExceptionHandler {

	@ExceptionHandler(RemoteChatUnavailableException.class)
	ResponseEntity<McpAgentErrorResponse> handleRemoteUnavailable(RemoteChatUnavailableException exception) {
		McpAgentErrorResponse response = switch (exception.reason()) {
			case AI_MODEL -> new McpAgentErrorResponse(
					"AI_MODEL_UNAVAILABLE",
					"AI 모델을 호출할 수 없습니다. 잠시 후 다시 시도해주세요.");
			case MCP_SERVER -> new McpAgentErrorResponse(
					"MCP_SERVER_UNAVAILABLE",
					"CartPilot MCP Server를 호출할 수 없습니다.");
			case REMOTE_DEPENDENCY -> new McpAgentErrorResponse(
					"REMOTE_DEPENDENCY_UNAVAILABLE",
					"외부 서비스 연결이 지연되거나 실패했습니다.");
		};
		return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(response);
	}
}
