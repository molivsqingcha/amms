package com.amms.module.system.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserVO {

    private Long id;
    private String username;
    private String realName;
    private String phone;
    private String avatar;
    private Integer status;
    private String roleCode;
    private String roleName;
    private LocalDateTime createTime;
}
