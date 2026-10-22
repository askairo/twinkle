package com.twinkle.common.exception.client;

import com.twinkle.common.exception.base.BaseException;

public class ClientException extends BaseException {
    private static final long serialVersionUID = 1L;

    public ClientException(String code, String message) {
        super("client", code, new Object[]{}, String.format("Exception raised Client Call:%s", message));
    }

    public ClientException(String message) {
        super("client", String.format("Exception raised Client Call:%s", message));
    }

}
