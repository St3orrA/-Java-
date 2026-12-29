package com.example.wms.exception;

/**
 * 业务校验异常：例如库存不足、货物编号重复、货物已被引用等。
 * 这类异常的信息可以直接展示给用户。
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
