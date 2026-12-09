package com.cartpilot.mcpclient.application;

public class RemoteChatUnavailableException extends RuntimeException {

	private final RemoteFailureReason reason;

	public RemoteChatUnavailableException(RemoteFailureReason reason, Throwable cause) {
		super(cause);
		this.reason = reason;
	}

	public RemoteFailureReason reason() {
		return reason;
	}
}
