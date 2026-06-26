package com.prode.common.exception;

import java.util.List;

import org.springframework.http.HttpStatus;

public class BadRequestException extends CustomException {

    public BadRequestException(String message) {
        super(message, HttpStatus.BAD_REQUEST, List.of(message));
    }
}
