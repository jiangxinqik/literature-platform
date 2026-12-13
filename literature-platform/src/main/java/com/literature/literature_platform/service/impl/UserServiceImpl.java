package com.literature.literature_platform.service.impl;

import com.literature.literature_platform.exception.BusinessException;
import com.literature.literature_platform.dto.AdminCreateUserDTO;
import com.literature.literature_platform.dto.RegisterDTO;
import com.literature.literature_platform.entity.User;
import com.literature.literature_platform.enums.RoleEnum;
import com.literature.literature_platform.mapper.ArticleMapper; // 🆕 引入
import com.literature.literature_platform.mapper.UserMapper;
import com.literature.literature_platform.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ArticleMapper articleMapper; // 🆕 注入

    @Override
    public User getUserByUsername(String username) {
        return userMapper.selectByUsername(username);
    }

    @Override
    public boolean register(RegisterDTO registerDTO) {
        // 0. 基础字段校验
        if (registerDTO.getUsername() == null || registerDTO.getUsername().trim().isEmpty()) {
            throw new BusinessException(400, "用户名不能为空");
        }
        if (registerDTO.getPassword() == null || registerDTO.getPassword().isEmpty()) {
            throw new BusinessException(400, "密码不能为空");
        }

        // 1. 检查用户名是否已存在
        if (userMapper.countByUsername(registerDTO.getUsername()) > 0) {
            throw new BusinessException(409, "用户名已存在");
        }

        // 2. 检查邮箱是否已存在 + 格式校验
        if (registerDTO.getEmail() != null && !registerDTO.getEmail().isEmpty()) {
            // 🆕 邮箱格式校验
            if (!registerDTO.getEmail().matches("^[\\w.%+-]+@[\\w.-]+\\.[A-Za-z]{2,}$")) {
                throw new BusinessException(400, "邮箱格式不正确");
            }
            if (userMapper.countByEmail(registerDTO.getEmail()) > 0) {
                throw new BusinessException(409, "邮箱已被注册");
            }
        }

        // 3. 创建新用户
        User user = new User();
        user.setUsername(registerDTO.getUsername());
        // 密码加密存储
        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
        user.setNickname(registerDTO.getNickname() != null ? registerDTO.getNickname() : registerDTO.getUsername());
        user.setEmail(registerDTO.getEmail());
        user.setRole(RoleEnum.READER.name());  // 默认角色：普通读者
        user.setStatus(1);                     // 默认状态：启用

        // 4. 插入数据库
        return userMapper.insert(user) > 0;
    }

    @Override
    public User getUserById(Long id) {
        return userMapper.selectById(id);
    }

    @Override
    public User updateUserInfo(Long userId, String nickname, String email) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return null;
        }
        if (nickname != null && !nickname.isEmpty()) {
            user.setNickname(nickname);
        }
        if (email != null && !email.isEmpty()) {
            user.setEmail(email);
        }

        log.debug("更新用户: id={}, nickname={}, email={}", userId, user.getNickname(), user.getEmail());

        // 调用 Mapper 时传三个独立参数
        int rows = userMapper.updateById(userId, user.getNickname(), user.getEmail());
        log.debug("更新用户影响行数: {}", rows);

        // 🆕 同步更新该用户所有作品的作者名
        if (user.getNickname() != null && !user.getNickname().isEmpty()) {
            int articleRows = articleMapper.updateAuthorNameByAuthorId(userId, user.getNickname());
            log.debug("同步更新作品作者名影响行数: {}", articleRows);
        }

        return user;
    }

    @Override
    public boolean updatePassword(Long userId, String oldPassword, String newPassword) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return false;
        }
        // 验证原密码
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            return false;
        }
        // 加密新密码
        String encodedNewPassword = passwordEncoder.encode(newPassword);
        user.setPassword(encodedNewPassword);

        log.debug("更新密码: id={}", userId);

        // 直接用 userId 和 password 更新
        int rows = userMapper.updatePassword(userId, encodedNewPassword);
        log.debug("更新密码影响行数: {}", rows);

        return rows > 0;
    }

    @Override
    public User updateAvatar(Long userId, String avatar) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return null;
        }
        user.setAvatar(avatar);
        int rows = userMapper.updateAvatar(userId, avatar);
        log.debug("更新头像影响行数: {}", rows);
        return user;
    }

    // ========== 2026.10.30 新增 ==========

    @Override
    public User createUserByAdmin(AdminCreateUserDTO dto) {
        if (dto == null) {
            throw new BusinessException(400, "参数不能为空");
        }
        String username = dto.getUsername() == null ? "" : dto.getUsername().trim();
        String password = dto.getPassword() == null ? "" : dto.getPassword();

        if (username.isEmpty()) {
            throw new BusinessException(400, "用户名不能为空");
        }
        if (username.length() < 3 || username.length() > 20) {
            throw new BusinessException(400, "用户名长度需为 3-20 个字符");
        }
        if (!username.matches("^[a-zA-Z0-9_]+$")) {
            throw new BusinessException(400, "用户名只能包含字母、数字和下划线");
        }
        if (password.length() < 6) {
            throw new BusinessException(400, "密码长度不能少于 6 位");
        }
        if (userMapper.countByUsername(username) > 0) {
            throw new BusinessException(409, "用户名已存在");
        }

        String email = dto.getEmail() == null ? "" : dto.getEmail().trim();
        if (!email.isEmpty()) {
            if (!email.matches("^[\\w.%+-]+@[\\w.-]+\\.[A-Za-z]{2,}$")) {
                throw new BusinessException(400, "邮箱格式不正确");
            }
            if (userMapper.countByEmail(email) > 0) {
                throw new BusinessException(409, "邮箱已被注册");
            }
        }

        // 角色白名单：不允许通过后台创建游客
        String role = dto.getRole() == null ? "" : dto.getRole().trim().toUpperCase();
        if (role.isEmpty()) {
            role = RoleEnum.READER.name();
        }
        if (!"ADMIN".equals(role) && !"AUTHOR".equals(role)
                && !"AUDITOR".equals(role) && !"READER".equals(role)) {
            throw new BusinessException(400, "角色不合法，只能是 ADMIN / AUTHOR / AUDITOR / READER");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setNickname(dto.getNickname() != null && !dto.getNickname().trim().isEmpty()
                ? dto.getNickname().trim() : username);
        user.setEmail(email.isEmpty() ? null : email);
        user.setRole(role);
        user.setStatus(1);

        if (userMapper.insert(user) <= 0) {
            throw new BusinessException(500, "创建用户失败");
        }
        user.setPassword(null);
        return user;
    }

    @Override
    public User applyAsAuthor(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        String role = user.getRole();
        if ("GUEST".equals(role)) {
            throw new BusinessException(400, "游客账号不能申请成为作者，请先注册正式账号");
        }
        // 已经是作者（或更高权限）直接返回，保证幂等
        if ("AUTHOR".equals(role) || "ADMIN".equals(role) || "AUDITOR".equals(role)) {
            user.setPassword(null);
            return user;
        }
        if (userMapper.updateRole(userId, RoleEnum.AUTHOR.name()) <= 0) {
            throw new BusinessException(500, "升级失败，请稍后重试");
        }
        user.setRole(RoleEnum.AUTHOR.name());
        user.setPassword(null);
        return user;
    }
}