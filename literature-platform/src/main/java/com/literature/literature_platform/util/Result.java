package com.literature.literature_platform.util;

public class Result<T> {
    private Integer code;
    private String msg;
    private T data;

    // ========== getter/setter ==========
    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    // ========== 静态方法 ==========
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMsg("操作成功");
        result.setData(data);
        return result;
    }

    public static <T> Result<T> success() {
        return success(null);
    }

    public static <T> Result<T> success(String msg, T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMsg(msg);
        result.setData(data);
        return result;
    }

    /**
     * 业务失败返回（自定义状态码）。
     * <p>约定：4xx 表示"请求本身有问题"（参数错、无权限、资源不存在），
     * 5xx 只在服务端真的抛异常时由全局异常处理器使用，业务代码一律用 4xx。
     */
    public static <T> Result<T> fail(Integer code, String msg) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMsg(msg);
        result.setData(null);
        return result;
    }

    /**
     * 业务失败返回（默认 400）
     */
    public static <T> Result<T> fail(String msg) {
        return fail(400, msg);
    }
}