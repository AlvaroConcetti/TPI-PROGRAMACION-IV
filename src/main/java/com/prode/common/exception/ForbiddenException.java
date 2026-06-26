package com.prode.common.exception;

import java.util.List;

import org.springframework.http.HttpStatus;

public class ForbiddenException extends CustomException {

    public ForbiddenException(String message) {
        super(message, HttpStatus.FORBIDDEN, List.of(message));
    }
}
