package com.amms.security;

import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.StpInterface;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * Sa-Token 自定义权限验证接口实现
 * 角色信息在登录时写入 SaSession，此处直接从 Session 读取
 */
@Component
public class StpInterfaceImpl implements StpInterface {

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        return Collections.emptyList();
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        try {
            SaSession session = StpUtil.getSessionByLoginId(loginId);
            String roleCode = (String) session.get("roleCode");
            return roleCode != null ? Collections.singletonList(roleCode) : Collections.emptyList();
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }
}
