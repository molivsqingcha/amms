package com.amms.utils;

import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.StpUtil;

/**
 * 当前登录用户工具类（基于 Sa-Token）
 * 角色体系：ADMIN / ASSET_MANAGER / DISPATCHER / OPERATOR / VIEWER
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

    /** 系统管理员：用户/角色管理、全局配置 */
    public static boolean isAdmin() {
        return "ADMIN".equals(getCurrentRoleCode());
    }

    /** 农机管理员：农机档案、维护计划、维修记录、配件库存 */
    public static boolean isAssetManager() {
        return "ASSET_MANAGER".equals(getCurrentRoleCode());
    }

    /** 调度员：预约受理、排程、调度看板、通知发送 */
    public static boolean isDispatcher() {
        return "DISPATCHER".equals(getCurrentRoleCode());
    }

    /** 机手/操作员：查看任务、填报作业记录 */
    public static boolean isOperator() {
        return "OPERATOR".equals(getCurrentRoleCode());
    }

    /** 访客/只读：只读查询 */
    public static boolean isViewer() {
        return "VIEWER".equals(getCurrentRoleCode());
    }

    /** 判断当前用户是否拥有指定角色之一 */
    public static boolean hasAnyRole(String... roles) {
        String current = getCurrentRoleCode();
        if (current == null) return false;
        for (String role : roles) {
            if (current.equals(role)) return true;
        }
        return false;
    }
}
