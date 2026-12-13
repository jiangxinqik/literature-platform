package com.literature.literature_platform.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * JWT 工具单元测试：签发 → 解析 能对上，过期/乱码能抛出来。
 *
 * <p>真实环境里 secret / expiration 来自 application.yaml（@Value 注入），
 * 单测用 ReflectionTestUtils 直接塞进去，再手动调 initKey() 生成密钥，
 * 这样不用启动 Spring 容器。
 */
class JwtUtilTest {

    /** HMAC-SHA256 要求密钥至少 32 字节，这里给 64 个字符 */
    private static final String SECRET = "unit-test-secret-key-0123456789-abcdefghijklmnopqrstuvwxyz";

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", SECRET);
        ReflectionTestUtils.setField(jwtUtil, "expiration", 3_600_000L);   // 1 小时
        jwtUtil.initKey();
    }

    @Test
    @DisplayName("签发后能解析回 userId / username / role")
    void createThenParse() {
        String token = jwtUtil.createToken(12L, "xiaolin", "AUTHOR");

        assertEquals(12L, jwtUtil.getUserId(token));
        assertEquals("xiaolin", jwtUtil.getUsername(token));
        assertEquals("AUTHOR", jwtUtil.getRole(token));
        assertTrue(jwtUtil.checkToken(token));
    }

    @Test
    @DisplayName("游客 token 能被 isGuest 认出来")
    void guestTokenRecognized() {
        String token = jwtUtil.createToken(99L, "guest_8031", "GUEST");
        assertTrue(jwtUtil.isGuest(token));
    }

    @Test
    @DisplayName("过期 token → 解析时抛异常（过滤器据此返回 401）")
    void expiredTokenFails() {
        ReflectionTestUtils.setField(jwtUtil, "expiration", -60_000L);   // 已过期 1 分钟
        String token = jwtUtil.createToken(1L, "old", "READER");

        assertThrows(Exception.class, () -> jwtUtil.getUserId(token));
    }

    @Test
    @DisplayName("乱码 / 被改过的 token → 解析时抛异常")
    void tamperedTokenFails() {
        String token = jwtUtil.createToken(1L, "someone", "READER");
        String tampered = token.substring(0, token.length() - 3) + "abc";

        assertThrows(Exception.class, () -> jwtUtil.getUsername(tampered));
    }

    @Test
    @DisplayName("随便一串字符也抛异常，不会静默返回 null")
    void garbageTokenFails() {
        assertThrows(Exception.class, () -> jwtUtil.getRole("not-a-jwt"));
    }
}
