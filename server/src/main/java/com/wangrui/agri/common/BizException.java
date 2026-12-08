package com.wangrui.agri.common;

import lombok.Getter;

/**
 * 业务异常，统一由全局异常处理器转换为响应体
 */
@Getter
public class BizException extends RuntimeException {

    private final int code;

    public BizException(String message) {
        this(message, 500);
    }

    public BizException(String message, int code) {
        super(message);
        this.code = code;
    }
}
