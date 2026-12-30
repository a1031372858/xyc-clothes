package org.xyc.clothes.common.exception;

/**
 * 登录、注册参数或账号校验失败
 *
 * @author xuyachang
 * @date 2026-12-29
 */
public class AuthException extends RuntimeException {

    public AuthException(String message) {
        super(message);
    }
}
