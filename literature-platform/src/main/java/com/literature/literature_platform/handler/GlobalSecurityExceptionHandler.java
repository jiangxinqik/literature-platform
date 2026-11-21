package com.literature.literature_platform.handler;

import com.literature.literature_platform.util.Result;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局安全异常处理器
 * 用于将 Spring Security 抛出的权限异常转换为统一的 JSON 返回，
 * 避免返回默认的空白错误页或跳转。
 */
@RestControllerAdvice
public class GlobalSecurityExceptionHandler {

    /**
     * 权限不足（403）
     * 触发场景：@PreAuthorize 校验失败、方法级安全拒绝访问
     */
    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public Result<?> handleAccessDenied(AccessDeniedException e) {
        return Result.fail(403, "无权限执行该操作");
    }

    /**
     * 未认证（401）
     * 触发场景：认证信息缺失或无效
     */
    @ExceptionHandler(AuthenticationException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Result<?> handleAuthentication(AuthenticationException e) {
        return Result.fail(401, "登录状态无效，请重新登录");
    }
}
