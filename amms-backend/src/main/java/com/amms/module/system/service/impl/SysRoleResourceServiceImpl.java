package com.amms.module.system.service.impl;

import com.amms.common.exception.BizException;
import com.amms.module.system.entity.SysRoleResource;
import com.amms.module.system.mapper.SysRoleResourceMapper;
import com.amms.module.system.service.SysRoleResourceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SysRoleResourceServiceImpl implements SysRoleResourceService {

    private final SysRoleResourceMapper sysRoleResourceMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignResourcesToRole(Long roleId, List<Long> resourceIds) {
        if (resourceIds == null || resourceIds.isEmpty()) {
            return;
        }

        // 去重
        List<Long> distinctResourceIds = resourceIds.stream().distinct().collect(Collectors.toList());

        // 查询已存在的关联
        List<Long> existingResourceIds = sysRoleResourceMapper.selectResourceIdsByRoleId(roleId);
        List<Long> newResourceIds = distinctResourceIds.stream()
                .filter(resourceId -> !existingResourceIds.contains(resourceId))
                .collect(Collectors.toList());

        if (newResourceIds.isEmpty()) {
            return;
        }

        // 批量插入新关联
        List<SysRoleResource> roleResources = new ArrayList<>();
        for (Long resourceId : newResourceIds) {
            SysRoleResource roleResource = new SysRoleResource();
            roleResource.setRoleId(roleId);
            roleResource.setResourceId(resourceId);
            roleResource.setCreateTime(LocalDateTime.now());
            roleResources.add(roleResource);
        }

        if (!roleResources.isEmpty()) {
            sysRoleResourceMapper.insertBatch(roleResources);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeResourcesFromRole(Long roleId, List<Long> resourceIds) {
        if (resourceIds == null || resourceIds.isEmpty()) {
            return;
        }

        sysRoleResourceMapper.deleteByRoleIdAndResourceIds(roleId, resourceIds);
    }

    @Override
    public List<Long> getResourceIdsByRoleId(Long roleId) {
        return sysRoleResourceMapper.selectResourceIdsByRoleId(roleId);
    }

    @Override
    public List<Long> getRoleIdsByResourceId(Long resourceId) {
        return sysRoleResourceMapper.selectRoleIdsByResourceId(resourceId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void clearResourcesByRoleId(Long roleId) {
        sysRoleResourceMapper.deleteByRoleId(roleId);
    }

    @Override
    public boolean hasResource(Long roleId, Long resourceId) {
        List<Long> resourceIds = getResourceIdsByRoleId(roleId);
        return resourceIds.contains(resourceId);
    }
}