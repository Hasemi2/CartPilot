package com.cartpilot.mcpclient.application;

import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.http.HttpConnectTimeoutException;
import java.net.http.HttpTimeoutException;

import com.google.genai.errors.GenAiIOException;
import com.google.genai.errors.ServerException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.retry.NonTransientAiException;
import org.springframework.ai.retry.TransientAiException;
import org.springframework.stereotype.Service;

@Service
public class McpAgentChatService {

	private static final Logger log = LoggerFactory.getLogger(McpAgentChatService.class);

	private final ChatClient chatClient;

	public McpAgentChatService(ChatClient chatClient) {
		this.chatClient = chatClient;
	}

	public String chat(String message) {
		try {
			return chatClient.prompt()
					.user(message.trim())
					.call()
					.content();
		}
		catch (RuntimeException exception) {
			RemoteFailureReason failureReason = classifyRemoteFailure(exception);
			if (failureReason != null) {
				log.warn("Remote chat call failed: reason={}", failureReason);
				throw new RemoteChatUnavailableException(failureReason, exception);
			}
			throw exception;
		}
	}

	private RemoteFailureReason classifyRemoteFailure(Throwable exception) {
		boolean timeoutOrConnectionFailure = false;
		Throwable current = exception;
		while (current != null) {
			if (isMcpFailure(current)) {
				return RemoteFailureReason.MCP_SERVER;
			}
			if (current instanceof ServerException
					|| current instanceof GenAiIOException
					|| current instanceof TransientAiException
					|| current instanceof NonTransientAiException) {
				return RemoteFailureReason.AI_MODEL;
			}
			if (current instanceof SocketTimeoutException
					|| current instanceof HttpTimeoutException
					|| current instanceof HttpConnectTimeoutException
					|| current instanceof ConnectException) {
				timeoutOrConnectionFailure = true;
			}
			current = current.getCause();
		}
		return timeoutOrConnectionFailure ? RemoteFailureReason.REMOTE_DEPENDENCY : null;
	}

	private boolean isMcpFailure(Throwable exception) {
		Package exceptionPackage = exception.getClass().getPackage();
		return exceptionPackage != null
				&& exceptionPackage.getName().startsWith("io.modelcontextprotocol");
	}
}
