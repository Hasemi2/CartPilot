package com.cartpilot.mcpclient.api;

import com.cartpilot.mcpclient.application.McpAgentChatService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat")
@Tag(name = "MCP Agent", description = "외부 LLM이 원격 CartPilot MCP Tool을 사용하는 대화 API")
public class McpAgentChatController {

	private final McpAgentChatService chatService;

	public McpAgentChatController(McpAgentChatService chatService) {
		this.chatService = chatService;
	}

	@PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "MCP 커머스 에이전트 대화")
	@ApiResponse(responseCode = "200", description = "MCP Tool 결과를 반영한 답변",
			content = @Content(schema = @Schema(implementation = McpAgentChatResponse.class)))
	@ApiResponse(responseCode = "503", description = "외부 LLM 또는 MCP Server 호출 실패",
			content = @Content(schema = @Schema(implementation = McpAgentErrorResponse.class)))
	public McpAgentChatResponse chat(@Valid @RequestBody McpAgentChatRequest request) {
		return new McpAgentChatResponse(chatService.chat(request.message()));
	}
}
