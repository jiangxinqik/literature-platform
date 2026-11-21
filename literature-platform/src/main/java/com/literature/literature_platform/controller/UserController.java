package com.literature.literature_platform.controller;

import com.literature.literature_platform.dto.LoginDTO;
import com.literature.literature_platform.dto.RegisterDTO;
import com.literature.literature_platform.dto.UpdateUserDTO;
import com.literature.literature_platform.dto.UpdatePasswordDTO;
import com.literature.literature_platform.entity.User;
import com.literature.literature_platform.service.UserService;
import com.literature.literature_platform.util.JwtUtil;
import com.literature.literature_platform.util.Result;
import com.literature.literature_platform.util.LogAnnotation;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Resource
    private UserService userService;

    @Resource
    private JwtUtil jwtUtil;

    @Resource
    private PasswordEncoder passwordEncoder;

    /**
     * 用户登录
     */
    @LogAnnotation(value = "用户登录", operation = "LOGIN")
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody LoginDTO loginDTO) {
        User user = userService.getUserByUsername(loginDTO.getUsername());
        if (user == null) {
            return Result.fail(400, "用户名不存在");
        }
        if (user.getStatus() == 0) {
            return Result.fail(400, "账号已被禁用");
        }

        boolean matches = passwordEncoder.matches(loginDTO.getPassword(), user.getPassword());
        if (!matches) {
            return Result.fail(400, "密码错误");
        }

        String token = jwtUtil.createToken(user.getId(), loginDTO.getUsername(), user.getRole());

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);

        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("nickname", user.getNickname());
        userInfo.put("email", user.getEmail());
        userInfo.put("role", user.getRole());
        userInfo.put("avatar", user.getAvatar());
        userInfo.put("status", user.getStatus());
        data.put("user", userInfo);

        return Result.success(data);
    }

    /**
     * 🆕 游客登录
     */
    @PostMapping("/guest")
    public Result<Map<String, Object>> guestLogin() {
        // 直接通过用户名 "guest" 查出数据库里的游客用户
        User user = userService.getUserByUsername("guest");
        if (user == null) {
            return Result.fail(400, "游客账号不存在，请检查数据库");
        }

        // 生成真实的合法 Token
        String token = jwtUtil.createToken(user.getId(), user.getUsername(), user.getRole());

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);

        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("nickname", user.getNickname());
        userInfo.put("email", user.getEmail());
        userInfo.put("role", user.getRole());
        userInfo.put("avatar", user.getAvatar());
        userInfo.put("status", user.getStatus());
        data.put("user", userInfo);

        return Result.success(data);
    }

    /**
     * 用户注册
     */
    @LogAnnotation(value = "用户注册", operation = "CREATE")
    @PostMapping("/register")
    public Result<String> register(@RequestBody RegisterDTO registerDTO) {
        try {
            boolean success = userService.register(registerDTO);
            return success ? Result.success("注册成功") : Result.fail("注册失败");
        } catch (RuntimeException e) {
            return Result.fail(400, e.getMessage());
        }
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/info")
    public Result<Map<String, Object>> getUserInfo(HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录");
        }
        User user = userService.getUserById(userId);
        if (user == null) {
            return Result.fail(404, "用户不存在");
        }

        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("nickname", user.getNickname());
        userInfo.put("email", user.getEmail());
        userInfo.put("role", user.getRole());
        userInfo.put("avatar", user.getAvatar());
        userInfo.put("status", user.getStatus());
        return Result.success(userInfo);
    }

    /**
     * 更新用户信息（昵称、邮箱）
     */
    @LogAnnotation(value = "修改用户资料", operation = "UPDATE")
    @PutMapping("/update")
    public Result<Map<String, Object>> updateUserInfo(@RequestBody UpdateUserDTO dto, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录");
        }
        // 🆕 游客账号是多人共用的体验账号，不允许修改资料
        if ("GUEST".equals(getCurrentUserRole(request))) {
            return Result.fail(403, "游客账号不支持修改资料，请注册后再修改");
        }

        User user = userService.updateUserInfo(userId, dto.getNickname(), dto.getEmail());
        if (user == null) {
            return Result.fail(400, "更新失败");
        }

        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("nickname", user.getNickname());
        userInfo.put("email", user.getEmail());
        userInfo.put("role", user.getRole());
        userInfo.put("avatar", user.getAvatar());
        userInfo.put("status", user.getStatus());
        return Result.success(userInfo);
    }

    /**
     * 修改密码
     */
    @LogAnnotation(value = "修改密码", operation = "UPDATE")
    @PutMapping("/password")
    public Result<String> updatePassword(@RequestBody UpdatePasswordDTO dto, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录");
        }

        // 🆕 游客账号共用，禁止修改密码（否则会锁死所有人的游客体验入口）
        if ("GUEST".equals(getCurrentUserRole(request))) {
            return Result.fail(403, "游客账号不支持修改密码，请注册后再修改");
        }

        // 🆕 校验新密码不能为空
        if (dto.getNewPassword() == null || dto.getNewPassword().isEmpty()) {
            return Result.fail(400, "新密码不能为空");
        }

        boolean success = userService.updatePassword(userId, dto.getOldPassword(), dto.getNewPassword());
        return success ? Result.success("密码修改成功") : Result.fail(400, "原密码错误");
    }

    /**
     * 更新用户头像
     */
    @LogAnnotation(value = "修改头像", operation = "UPDATE")
    @PutMapping("/avatar")
    public Result<Map<String, Object>> updateAvatar(@RequestBody Map<String, String> body, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录");
        }

        // 🆕 游客账号共用，不允许修改头像
        if ("GUEST".equals(getCurrentUserRole(request))) {
            return Result.fail(403, "游客账号不支持修改头像，请注册后再修改");
        }

        String avatar = body.get("avatar");
        if (avatar == null || avatar.isEmpty()) {
            return Result.fail(400, "头像URL不能为空");
        }

        User user = userService.updateAvatar(userId, avatar);
        if (user == null) {
            return Result.fail(400, "更新失败");
        }

        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("nickname", user.getNickname());
        userInfo.put("email", user.getEmail());
        userInfo.put("role", user.getRole());
        userInfo.put("avatar", user.getAvatar());
        userInfo.put("status", user.getStatus());
        return Result.success(userInfo);
    }

    // ==================== 辅助方法 ====================

    /**
     * 读者申请成为作者（2026.10.30 新增）
     * 说明：角色写在 JWT 里，升级后必须换发新 token，否则旧 token 仍是 READER，
     *      会被后端 hasAuthority('article:create') 拦下。前端拿到新 token 直接替换即可，无需重新登录。
     */
    @LogAnnotation(value = "申请成为作者", operation = "UPDATE")
    @PostMapping("/apply-author")
    public Result<Map<String, Object>> applyAsAuthor(HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "请先登录");
        }
        String currentRole = getCurrentUserRole(request);
        if ("GUEST".equals(currentRole)) {
            return Result.fail(403, "游客账号不能申请成为作者，请先注册正式账号");
        }
        try {
            User user = userService.applyAsAuthor(userId);
            String newToken = jwtUtil.createToken(user.getId(), user.getUsername(), user.getRole());

            Map<String, Object> data = new HashMap<>();
            data.put("token", newToken);
            data.put("id", user.getId());
            data.put("username", user.getUsername());
            data.put("nickname", user.getNickname());
            data.put("email", user.getEmail());
            data.put("avatar", user.getAvatar());
            data.put("role", user.getRole());
            return Result.success(data);
        } catch (RuntimeException e) {
            return Result.fail(400, e.getMessage());
        }
    }

    private Long getCurrentUserId(HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                return jwtUtil.getUserId(token);
            }
        } catch (Exception e) {
            System.out.println("获取用户ID失败: " + e.getMessage());
        }
        return null;
    }

    /**
     * 🆕 获取当前用户角色
     */
    private String getCurrentUserRole(HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                return jwtUtil.getRole(token);
            }
        } catch (Exception e) {
            System.out.println("获取用户角色失败: " + e.getMessage());
        }
        return null;
    }
}