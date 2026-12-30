package org.xyc.clothes.common.auth;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.xyc.clothes.common.exception.AuthException;

/**
 * 读取当前登录用户
 *
 * @author xuyachang
 * @date 2026-12-29
 */
public final class CurrentUser {

    private CurrentUser() {
    }

    public static LoginUser get() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof LoginUser)) {
            throw new AuthException("请先登录");
        }
        return (LoginUser) authentication.getPrincipal();
    }

    public static Long id() {
        return get().getId();
    }
}
