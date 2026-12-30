package org.xyc.clothes.config;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.xyc.clothes.common.exception.AuthException;

import java.util.HashMap;
import java.util.Map;

/**
 * 把登录注册错误转成前端可读的提示
 *
 * @author xuyachang
 * @date 2026-12-29
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(AuthException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleAuth(AuthException ex) {
        Map<String, String> body = new HashMap<String, String>();
        body.put("message", ex.getMessage());
        return body;
    }
}
