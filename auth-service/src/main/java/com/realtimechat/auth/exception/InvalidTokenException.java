package com.realtimechat.auth.exception;

import io.jsonwebtoken.JwtException;
import org.springframework.http.HttpStatus;

public class InvalidTokenException extends RuntimeException {

    public InvalidTokenException(String message) {
        super(message);
    }

    public InvalidTokenException(String message, JwtException cause) {
        super(message, cause);
    }

    public HttpStatus getStatus() {
        return HttpStatus.UNAUTHORIZED;
    }
}
