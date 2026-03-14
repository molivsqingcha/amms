package com.amms.module.machine.mapper;

import com.amms.module.machine.entity.Machine;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface MachineMapper extends BaseMapper<Machine> {
    
    @Select("SELECT MAX(id) FROM amms_machine")
    Long selectMaxId();
}
