package com.nurse.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nurse.entity.Nurse;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface NurseMapper extends BaseMapper<Nurse> {
}
