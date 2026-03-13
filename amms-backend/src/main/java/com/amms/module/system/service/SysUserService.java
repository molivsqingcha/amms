package com.amms.module.system.service;

import com.amms.module.system.entity.SysUser;
import com.baomidou.mybatisplus.core.metadata.IPage;

public interface SysUserService {

    IPage<SysUser> getUserList(Integer page, Integer size, String username);

    void updateUserStatus(Long id, Integer status);

    SysUser getUserInfo(Long id);
}
