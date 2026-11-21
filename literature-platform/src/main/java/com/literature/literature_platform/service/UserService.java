package com.literature.literature_platform.service;

import com.literature.literature_platform.dto.RegisterDTO;
import com.literature.literature_platform.entity.User;

public interface UserService {

    User getUserByUsername(String username);

    boolean register(RegisterDTO registerDTO);

    // ========== 新增 ==========
    User getUserById(Long id);

    User updateUserInfo(Long userId, String nickname, String email);

    boolean updatePassword(Long userId, String oldPassword, String newPassword);

    /**
     * 更新用户头像
     */
    User updateAvatar(Long userId, String avatar);

    // ========== 2026.10.30 新增 ==========

    /**
     * 管理员新建用户（角色由管理员指定）
     *
     * @return 新建成功的用户（password 已置空）
     */
    User createUserByAdmin(com.literature.literature_platform.dto.AdminCreateUserDTO dto);

    /**
     * 读者申请成为作者：READER -> AUTHOR
     *
     * @return 更新后的用户；已是作者/管理员/审核员时原样返回（幂等）
     */
    User applyAsAuthor(Long userId);
}