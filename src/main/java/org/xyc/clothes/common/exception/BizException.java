package org.xyc.clothes.common.exception;

/**
 * 业务参数或操作校验失败
 *
 * @author xuyachang
 * @date 2026-12-31
 */
public class BizException extends RuntimeException {

    public BizException(String message) {
        super(message);
    }
}
