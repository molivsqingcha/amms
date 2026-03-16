package com.amms.module.system.mapper;

import com.amms.module.system.entity.SysRole;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysRoleMapper extends BaseMapper<SysRole> {

    /**
     * 查询非系统角色列表（可编辑的角色）
     */
    List<SysRole> selectNonSystemRoles();

    /**
     * 根据用户ID查询用户拥有的角色列表
     */
    List<SysRole> selectRolesByUserId(@Param("userId") Long userId);
}
