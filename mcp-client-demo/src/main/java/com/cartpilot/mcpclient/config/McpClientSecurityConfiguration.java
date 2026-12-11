package com.cartpilot.mcpclient.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.modelcontextprotocol.client.transport.customizer.McpSyncHttpClientRequestCustomizer;

@Configuration
public class McpClientSecurityConfiguration {

	@Bean
	McpSyncHttpClientRequestCustomizer mcpBearerTokenRequestCustomizer(
			@Value("${cartpilot.mcp.access-token:}") String accessToken) {
		return (request, method, uri, body, context) -> {
			if (accessToken != null && !accessToken.isBlank()) {
				request.header("Authorization", "Bearer " + accessToken);
			}
		};
	}
}
