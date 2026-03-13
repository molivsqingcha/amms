package com.amms.common.exception;

import lombok.Getter;

@Getter
public class BizException extends RuntimeException {

    private final Integer code;
    private final String message;

    public BizException(String message) {
        super(message);
        this.code = 500;
        this.message = message;
    }

    public BizException(Integer code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }
}
