package com.literature.literature_platform.exception;

/**
 * 业务异常。
 * <p>业务代码里"能预料到的不成立"（参数错、没权限、资源不存在、重复操作）
 * 一律抛这个异常，由 {@link GlobalExceptionHandler} 统一转成 {@code Result}。
 * <p>这样 Controller 不用再写 {@code try/catch}，更不用比对异常信息里的中文来猜错误码。
 * <p>继承 {@link RuntimeException}（非受检异常），调用方不强制捕获，签名改动最小。
 */
public class BusinessException extends RuntimeException {

    /** 业务状态码：400 参数错 / 401 未登录 / 403 无权限 / 404 不存在 / 409 重复操作 / 500 服务端错 */
    private final Integer code;

    /**
     * 默认按 400（参数/业务规则不成立）处理。
     */
    public BusinessException(String msg) {
        super(msg);
        this.code = 400;
    }

    public BusinessException(Integer code, String msg) {
        super(msg);
        this.code = code;
    }

    public Integer getCode() {
        return code;
    }
}
