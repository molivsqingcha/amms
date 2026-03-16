package com.amms.module.system.mapper;

import com.amms.module.system.dto.UserVO;
import com.amms.module.system.entity.SysUser;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {

    IPage<UserVO> selectPageWithRole(IPage<UserVO> page, @Param("username") String username);

    /**
     * Returns active users that have OPERATOR role.
     *
     * @return operator users
     */
    List<SysUser> selectOperators();

    List<SysUser> selectUsersByRoleCodes(@Param("roleCodes") List<String> roleCodes);
}
