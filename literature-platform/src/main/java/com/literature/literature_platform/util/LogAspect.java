package com.literature.literature_platform.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.literature.literature_platform.entity.Log;
import com.literature.literature_platform.service.LogService;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.time.LocalDateTime;

@Aspect
@Component
public class LogAspect {

    private static final Logger log = LoggerFactory.getLogger(LogAspect.class);

    @Autowired
    private LogService logService;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JwtUtil jwtUtil;   // 🆕 新增

    @Pointcut("@annotation(com.literature.literature_platform.util.LogAnnotation)")
    public void logPointcut() {
    }

    @Around("logPointcut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();

        // 🆕 先拿 request（下面取 token 要用）
        HttpServletRequest request = null;
        String ip = null;
        String userAgent = null;
        String method = null;
        String params = null;
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                request = attributes.getRequest();
                ip = getIpAddress(request);
                userAgent = request.getHeader("User-Agent");
                method = request.getMethod() + " " + request.getRequestURI();
                params = request.getQueryString();
            }
        } catch (Exception e) {}

        // 🆕 取 userId 和 username（先 SecurityContext，失败则从 token）
        Long userId = null;
        String username = null;

        // 方式 1：从 SecurityContext 取
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.isAuthenticated()) {
                Object principal = authentication.getPrincipal();
                if (principal instanceof org.springframework.security.core.userdetails.UserDetails) {
                    username = ((org.springframework.security.core.userdetails.UserDetails) principal).getUsername();
                }
            }
        } catch (Exception e) {}

        // 🆕 方式 2：如果 SecurityContext 没拿到，从 token 解析
        if (username == null && request != null) {
            try {
                String authHeader = request.getHeader("Authorization");
                if (authHeader != null && authHeader.startsWith("Bearer ")) {
                    String token = authHeader.substring(7);
                    username = jwtUtil.getUsername(token);
                    userId = jwtUtil.getUserId(token);
                    log.debug("从 token 解析到用户: userId={}, username={}", userId, username);
                }
            } catch (Exception e) {
                log.debug("解析 token 失败（公开接口未带 token 时属正常）: {}", e.getMessage());
            }
        }

        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method methodObj = signature.getMethod();
        LogAnnotation logAnnotation = methodObj.getAnnotation(LogAnnotation.class);
        String operationDesc = logAnnotation != null ? logAnnotation.value() : "";
        String operationType = logAnnotation != null ? logAnnotation.operation() : "";

        Object result = null;
        Integer status = 1;
        String errorMsg = null;
        try {
            result = joinPoint.proceed();
            if (result != null && result instanceof com.literature.literature_platform.util.Result) {
                com.literature.literature_platform.util.Result<?> res = (com.literature.literature_platform.util.Result<?>) result;
                if (res.getCode() != 200) {
                    status = 0;
                    errorMsg = res.getMsg();
                }
            }
        } catch (Exception e) {
            status = 0;
            errorMsg = e.getMessage();
            throw e;
        } finally {
            long costTime = System.currentTimeMillis() - startTime;

            Log log = new Log();
            log.setUserId(userId);
            log.setUsername(username != null ? username : "未登录");
            log.setOperation(operationType);
            log.setMethod(method);
            log.setParams(params);
            log.setIp(ip);
            log.setUserAgent(userAgent);
            log.setStatus(status);
            log.setErrorMsg(errorMsg);
            log.setCostTime(costTime);
            log.setCreateTime(LocalDateTime.now());

            try {
                logService.saveLog(log);
            } catch (Exception e) {
                System.err.println("日志记录失败: " + e.getMessage());
            }
        }

        return result;
    }

    private String getIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0];
        }
        return ip;
    }
}