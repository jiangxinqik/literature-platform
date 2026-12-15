package com.literature.literature_platform.util;

import lombok.Data;

/**
 * 统一响应体。
 *
 * <p>只有 {@code success} / {@code fail} 两族静态方法，<b>没有 error</b>
 * （早期那套 {@code error(code,msg)} 已合并进 {@code fail}，全项目 0 处调用）。
 *
 * <p>{@code @Data} 只生成 getter/setter/toString/equals/hashCode，
 * <b>不会动静态方法</b>，所以下面五个工厂方法原样保留，所有调用方一行都不用改（F9）。
 *
 * <p><b>成功提示语约定（G4）</b>：单参 {@code success(data)} 只放真数据；
 * 只想返回一句提示语时一律写双参 {@code Result.success("提示语", null)}
 * （G1 已把全项目 33 处统一成双参，配套测试 {@code ResultUsageTest} 防止再写回单参字符串）。
 */
@Data
public class Result<T> {

    private Integer code;

    private String msg;

    private T data;

    // ========== 静态方法 ==========

    /**
     * 成功返回，{@code data} 是真正的业务数据（对象 / 列表 / URL 字符串……）。
     *
     * <p><b>单参只放数据</b>：只想返回一句提示语时用双参版
     * {@code Result.success("添加成功", null)}；不要写成 {@code Result.success("添加成功")}
     * ——单参会把字符串塞进 data 字段、msg 仍是"操作成功"（G1 已全项目统一为双参）。
     */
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
