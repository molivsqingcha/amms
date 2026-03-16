package com.amms.module.system.service;

import com.amms.module.system.dto.UpdateUserRequest;
import com.amms.module.system.dto.UserVO;
import com.amms.module.system.entity.SysRole;
import com.amms.module.system.entity.SysUser;
import com.baomidou.mybatisplus.core.metadata.IPage;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface SysUserService {

    IPage<UserVO> getUserList(Integer page, Integer size, String username);

    void createUser(com.amms.module.system.dto.RegisterRequest request);

    void updateUser(Long id, UpdateUserRequest request);

    void updateUserStatus(Long id, Integer status);

    void deleteUser(Long id);

    SysUser getUserInfo(Long id);

    List<SysRole> getRoleList();
    /**
     * Returns active users with OPERATOR role.
     *
     * @return operator users
     */
    List<SysUser> getOperators();

    String updateAvatar(Long userId, MultipartFile file);

    String uploadAvatarImage(MultipartFile file);
}
