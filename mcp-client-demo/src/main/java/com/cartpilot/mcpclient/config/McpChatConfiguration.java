package com.cartpilot.mcpclient.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.ToolCallingAdvisor;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration(proxyBeanMethods = false)
@Profile({"local-ai", "local-ai-openai"})
public class McpChatConfiguration {

	@Bean
	ChatClient mcpChatClient(
			ChatClient.Builder chatClientBuilder,
			ToolCallingAdvisor.Builder<?> toolCallingAdvisorBuilder,
			SyncMcpToolCallbackProvider mcpTools) {
		return chatClientBuilder
				.defaultSystem("""
						CartPilot MCP 커머스 에이전트입니다.
						상품, 재고, 장바구니와 주문 견적 정보는 등록된 MCP Tool로 확인하십시오.
						Tool 결과에 없는 상품 ID, 가격, 재고 또는 주문 정보를 만들지 마십시오.
						상품 ID를 모르면 먼저 상품을 검색하십시오.
						주문 확정이나 결제를 수행하지 마십시오.
						최종 답변은 한국어로 간결하게 작성하십시오.
						""")
				.defaultAdvisors(toolCallingAdvisorBuilder.build())
				.defaultTools(mcpTools)
				.build();
	}
}
