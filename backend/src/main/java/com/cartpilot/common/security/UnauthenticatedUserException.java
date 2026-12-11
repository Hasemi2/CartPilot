package com.cartpilot.common.security;

public class UnauthenticatedUserException extends IllegalStateException {

    public UnauthenticatedUserException() {
        super("인증된 CartPilot 사용자를 확인할 수 없습니다.");
    }

    public UnauthenticatedUserException(Throwable cause) {
        super("인증된 CartPilot 사용자를 확인할 수 없습니다.", cause);
    }
}
