package com.literature.literature_platform.exception;

import com.literature.literature_platform.util.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.BindException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.stream.Collectors;

/**
 * 全局异常处理器：把各类异常统一翻译成 {@link Result} 的 JSON 结构，
 * 保证前端任何情况下拿到的都是 {@code {code, msg, data}}，而不是 Whitelabel HTML 错误页。
 *
 * <p>处理顺序（Spring 按异常类型就近匹配，不是按方法书写顺序）：
 * <ol>
 *   <li>{@link BusinessException}：业务错误，用异常自带的 code</li>
 *   <li>{@link DuplicateKeyException}：唯一索引冲突，固定 409</li>
 *   <li>{@link BindException}：参数校验失败（@Valid / @Validated），固定 400</li>
 *   <li>{@link AccessDeniedException}：@PreAuthorize 拒绝，403</li>
 *   <li>{@link AuthenticationException}：认证无效，401</li>
 *   <li>{@link Exception}：兜底，500 并打印堆栈</li>
 * </ol>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 业务异常：HTTP 200 + 业务 code。
     * 前端拦截器是按响应体里的 code 分支处理的（409 用 warning、404 用 error），
     * 所以这里不设 @ResponseStatus，保持与原先 Result.fail 的返回形态完全一致。
     */
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusiness(BusinessException e) {
        return Result.fail(e.getCode(), e.getMessage());
    }

    /**
     * 参数校验失败。
     * MethodArgumentNotValidException 是 BindException 的子类（JSON 体校验），
     * 这里统一按父类接住，URL 参数绑定失败也能覆盖。
     */
    @ExceptionHandler(BindException.class)
    public Result<Void> handleValidation(BindException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getDefaultMessage() != null ? f.getDefaultMessage() : f.getField() + " 参数不合法")
                .distinct()
                .collect(Collectors.joining("；"));
        return Result.fail(400, msg.isEmpty() ? "请求参数不合法" : msg);
    }

    /**
     * 权限不足（403）：@PreAuthorize 校验失败、方法级安全拒绝访问。
     */
    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public Result<Void> handleAccessDenied(AccessDeniedException e) {
        return Result.fail(403, "无权限执行该操作");
    }

    /**
     * 未认证（401）：认证信息缺失或无效。
     */
    @ExceptionHandler(AuthenticationException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Result<Void> handleAuthentication(AuthenticationException e) {
        return Result.fail(401, "登录状态无效，请重新登录");
    }

    /**
     * 参数格式不对（比如数值参数传成字母、缺少必填的 query 参数）。
     * <p>不加这几个 handler 的话会落到兜底分支变成 500——明明调用方传错了，
     * 却报"服务器内部错误"，排查时会白跑一趟。
     */
    @ExceptionHandler({
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class
    })
    public Result<Void> handleBadParam(Exception e) {
        String msg = e instanceof MethodArgumentTypeMismatchException m
                ? "参数格式不正确：" + m.getName()
                : "缺少必要参数";
        return Result.fail(400, msg);
    }

    /**
     * 请求方法不支持（用 GET 调了只接受 POST 的接口）。
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    public Result<Void> handleMethodNotSupported(HttpRequestMethodNotSupportedException e) {
        return Result.fail(405, "请求方法不支持：" + e.getMethod());
    }

    /**
     * 路径/静态资源不存在：返回 404 而不是被兜底成 500。
     * <p>Spring 6.1 起，访问不存在的接口抛 {@code NoHandlerFoundException}、
     * 访问不存在的静态文件抛 {@code NoResourceFoundException}。这两个虽然"是异常"，
     * 但语义明确是"你要的东西不存在"，归入 500 会误导排查方向。
     */
    @ExceptionHandler({NoHandlerFoundException.class, NoResourceFoundException.class})
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Result<Void> handleNoHandler(Exception e) {
        log.warn("请求的资源不存在: {}", e.getMessage());
        return Result.fail(404, "请求的接口或资源不存在");
    }

    /**
     * 唯一索引冲突（F1）：两个管理员同时新增同名分类，「先查后插」的并发窗口漏过去，
     * 第二条 INSERT 会被 {@code uk_category_name} 拦下，Spring 把它翻译成 DuplicateKeyException。
     *
     * <p>不接这个异常，前端看到的是 500「服务器内部错误」；接住之后统一成 409「名称已存在」，
     * 与 Service 里手工查重给的提示语保持一致。
     */
    @ExceptionHandler(DuplicateKeyException.class)
    public Result<Void> handleDuplicateKey(DuplicateKeyException e) {
        log.warn("唯一索引冲突: {}", e.getMessage());
        return Result.fail(409, "名称已存在，请换一个");
    }

    /**
     * 兜底：任何没被上面接住的异常。
     * <p><b>必须 log.error 打印堆栈</b>，否则线上出问题只能看到"服务器内部错误"，无从排查。
     * <p>注意：路径不存在（NoHandlerFoundException / NoResourceFoundException）已在上面的
     * {@link #handleNoHandler} 单独处理成 404，不会落到这里——否则"接口写错地址"
     * 会被误报成 500，前端提示也不对。
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<Void> handleOther(Exception e) {
        log.error("未处理异常: {}", e.getMessage(), e);
        return Result.fail(500, "服务器内部错误");
    }
}
