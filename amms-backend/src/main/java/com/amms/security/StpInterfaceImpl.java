package com.amms.security;

import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.StpInterface;
import cn.dev33.satoken.stp.StpUtil;
import com.amms.module.system.entity.SysResource;
import com.amms.module.system.entity.SysRole;
import com.amms.module.system.service.SysResourceService;
import com.amms.module.system.service.SysRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Sa-Token 自定义权限验证接口实现
 * 角色和权限信息在登录时写入 SaSession，此处直接从 Session 读取
 */
@Component
@RequiredArgsConstructor
public class StpInterfaceImpl implements StpInterface {

    private final SysRoleService sysRoleService;
    private final SysResourceService sysResourceService;

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        try {
            SaSession session = StpUtil.getSessionByLoginId(loginId);
            @SuppressWarnings("unchecked")
            List<String> permissions = (List<String>) session.get("permissions");
            return permissions != null ? permissions : Collections.emptyList();
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        try {
            SaSession session = StpUtil.getSessionByLoginId(loginId);
            @SuppressWarnings("unchecked")
            List<String> roles = (List<String>) session.get("roles");
            return roles != null ? roles : Collections.emptyList();
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    /**
     * 加载用户角色和权限到Session（供AuthService调用）
     */
    public void loadUserPermission(Long userId) {
        // 查询用户角色
        List<SysRole> roles = sysRoleService.getRolesByUserId(userId);
        List<String> roleCodes = roles.stream()
                .map(SysRole::getRoleCode)
                .collect(Collectors.toList());

        // 查询用户资源权限
        List<SysResource> resources = sysResourceService.getResourcesByUserId(userId);
        List<String> permissions = resources.stream()
                .map(SysResource::getCode)
                .collect(Collectors.toList());

        // 存入Session
        SaSession session = StpUtil.getSessionByLoginId(userId);
        session.set("roles", roleCodes);
        session.set("permissions", permissions);
        session.set("roleCodes", roleCodes); // 兼容旧代码
    }
}
