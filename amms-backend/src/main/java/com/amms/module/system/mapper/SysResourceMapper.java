package com.amms.module.system.mapper;

import com.amms.module.system.entity.SysResource;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统资源Mapper
 */
@Mapper
public interface SysResourceMapper extends BaseMapper<SysResource> {

    /**
     * 查询资源树
     */
    List<SysResource> selectResourceTree();

    /**
     * 根据父级ID查询子资源列表
     */
    List<SysResource> selectChildrenByParentId(@Param("parentId") Long parentId);

    /**
     * 根据用户ID查询用户拥有的资源列表
     */
    List<SysResource> selectResourcesByUserId(@Param("userId") Long userId);

    /**
     * 根据角色ID查询角色拥有的资源列表
     */
    List<SysResource> selectResourcesByRoleId(@Param("roleId") Long roleId);
}