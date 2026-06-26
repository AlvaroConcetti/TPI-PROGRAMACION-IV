package com.prode.common;

import java.time.Instant;
import java.util.List;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class BaseResponse<T> {

    private final T data;

    private final String message;

    private final List<String> errors;

    private final String timestamp;

    public static <T> BaseResponse<T> ok(T data, String message) {
        return BaseResponse.<T>builder()
                .data(data)
                .message(message)
                .errors(null)
                .timestamp(Instant.now().toString())
                .build();
    }

    public static BaseResponse<Object> error(String message, List<String> errors) {
        return BaseResponse.builder()
                .data(null)
                .message(message)
                .errors(errors)
                .timestamp(Instant.now().toString())
                .build();
    }
}
