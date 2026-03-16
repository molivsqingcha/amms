package com.amms.module.system.service.impl;

import com.amms.common.exception.BizException;
import com.amms.module.system.entity.SysResource;
import com.amms.module.system.mapper.SysResourceMapper;
import com.amms.module.system.service.SysResourceService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SysResourceServiceImpl implements SysResourceService {

    private final SysResourceMapper sysResourceMapper;

    @Override
    public List<SysResource> getResourceTree() {
        List<SysResource> allResources = sysResourceMapper.selectResourceTree();
        return buildResourceTree(allResources, 0L);
    }

    @Override
    public List<SysResource> getChildrenByParentId(Long parentId) {
        return sysResourceMapper.selectChildrenByParentId(parentId);
    }

    @Override
    public SysResource getResourceById(Long id) {
        SysResource resource = sysResourceMapper.selectById(id);
        if (resource == null || resource.getDeleted() == 1) {
            throw new BizException("资源不存在");
        }
        return resource;
    }

    @Override
    public void createResource(SysResource resource) {
        // 检查资源编码是否重复
        Long count = sysResourceMapper.selectCount(
                new LambdaQueryWrapper<SysResource>()
                        .eq(SysResource::getCode, resource.getCode())
                        .eq(SysResource::getDeleted, 0)
        );
        if (count > 0) {
            throw new BizException("资源编码已存在");
        }

        // 设置默认值
        resource.setStatus(1);
        resource.setDeleted(0);
        resource.setCreateTime(LocalDateTime.now());
        resource.setUpdateTime(LocalDateTime.now());

        sysResourceMapper.insert(resource);
    }

    @Override
    public void updateResource(SysResource resource) {
        SysResource existing = getResourceById(resource.getId());

        // 检查资源编码是否重复（排除自身）
        Long count = sysResourceMapper.selectCount(
                new LambdaQueryWrapper<SysResource>()
                        .eq(SysResource::getCode, resource.getCode())
                        .eq(SysResource::getDeleted, 0)
                        .ne(SysResource::getId, resource.getId())
        );
        if (count > 0) {
            throw new BizException("资源编码已存在");
        }

        // 更新部分字段
        SysResource update = new SysResource();
        update.setId(resource.getId());
        update.setParentId(resource.getParentId());
        update.setName(resource.getName());
        update.setCode(resource.getCode());
        update.setType(resource.getType());
        update.setPath(resource.getPath());
        update.setComponent(resource.getComponent());
        update.setIcon(resource.getIcon());
        update.setSort(resource.getSort());
        update.setStatus(resource.getStatus());
        update.setRemark(resource.getRemark());
        update.setUpdateTime(LocalDateTime.now());

        sysResourceMapper.updateById(update);
    }

    @Override
    public void deleteResource(Long id) {
        SysResource resource = getResourceById(id);

        // 检查是否有子资源
        Long childrenCount = sysResourceMapper.selectCount(
                new LambdaQueryWrapper<SysResource>()
                        .eq(SysResource::getParentId, id)
                        .eq(SysResource::getDeleted, 0)
        );
        if (childrenCount > 0) {
            throw new BizException("存在子资源，无法删除");
        }

        SysResource update = new SysResource();
        update.setId(id);
        update.setDeleted(1);
        update.setUpdateTime(LocalDateTime.now());

        sysResourceMapper.updateById(update);
    }

    @Override
    public List<SysResource> getResourcesByUserId(Long userId) {
        return sysResourceMapper.selectResourcesByUserId(userId);
    }

    @Override
    public List<SysResource> getResourcesByRoleId(Long roleId) {
        return sysResourceMapper.selectResourcesByRoleId(roleId);
    }

    @Override
    public SysResource getResourceByCode(String code) {
        LambdaQueryWrapper<SysResource> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysResource::getCode, code)
                .eq(SysResource::getDeleted, 0)
                .eq(SysResource::getStatus, 1);
        return sysResourceMapper.selectOne(wrapper);
    }

    @Override
    public List<SysResource> getMyMenuTree(Long userId) {
        List<SysResource> userResources = sysResourceMapper.selectResourcesByUserId(userId);
        return buildResourceTree(userResources, 0L);
    }

    /**
     * 构建资源树
     */
    private List<SysResource> buildResourceTree(List<SysResource> resources, Long parentId) {
        return resources.stream()
                .filter(resource -> parentId.equals(resource.getParentId()))
                .peek(resource -> {
                    List<SysResource> children = buildResourceTree(resources, resource.getId());
                    resource.setChildren(children);
                })
                .collect(Collectors.toList());
    }
}