package com.amms.utils;

import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.StpUtil;

/**
 * 当前登录用户工具类（基于 Sa-Token）
 */
public class SecurityUtil {

    private SecurityUtil() {}

    public static Long getCurrentUserId() {
        try {
            Object loginId = StpUtil.getLoginId();
            return loginId != null ? Long.parseLong(loginId.toString()) : null;
        } catch (Exception e) {
            return null;
        }
    }

    public static String getCurrentRoleCode() {
        try {
            SaSession session = StpUtil.getSession();
            return (String) session.get("roleCode");
        } catch (Exception e) {
            return null;
        }
    }

    public static String getCurrentUsername() {
        try {
            SaSession session = StpUtil.getSession();
            return (String) session.get("username");
        } catch (Exception e) {
            return null;
        }
    }

    public static boolean isAdmin() {
        return "ADMIN".equals(getCurrentRoleCode());
    }

    public static boolean isOperator() {
        return "OPERATOR".equals(getCurrentRoleCode());
    }

    public static boolean isFarmer() {
        return "FARMER".equals(getCurrentRoleCode());
    }
}
