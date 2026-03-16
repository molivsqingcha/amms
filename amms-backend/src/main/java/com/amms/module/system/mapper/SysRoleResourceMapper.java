package com.amms.module.system.mapper;

import com.amms.module.system.entity.SysRoleResource;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 角色资源关联Mapper
 */
@Mapper
public interface SysRoleResourceMapper extends BaseMapper<SysRoleResource> {

    /**
     * 批量插入角色资源关系
     */
    int insertBatch(@Param("list") List<SysRoleResource> list);

    /**
     * 根据角色ID删除资源关联
     */
    int deleteByRoleId(@Param("roleId") Long roleId);

    /**
     * 根据资源ID删除角色关联
     */
    int deleteByResourceId(@Param("resourceId") Long resourceId);

    /**
     * 根据角色ID和资源ID列表删除关联
     */
    int deleteByRoleIdAndResourceIds(@Param("roleId") Long roleId, @Param("resourceIds") List<Long> resourceIds);

    /**
     * 查询角色拥有的资源ID列表
     */
    List<Long> selectResourceIdsByRoleId(@Param("roleId") Long roleId);

    /**
     * 查询资源被哪些角色拥有
     */
    List<Long> selectRoleIdsByResourceId(@Param("resourceId") Long resourceId);
}