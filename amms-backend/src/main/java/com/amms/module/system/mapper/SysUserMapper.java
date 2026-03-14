package com.amms.module.system.mapper;

import com.amms.module.system.dto.UserVO;
import com.amms.module.system.entity.SysUser;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {

    IPage<UserVO> selectPageWithRole(IPage<UserVO> page, @Param("username") String username);
}
