package com.nurse.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nurse.entity.Attendance;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AttendanceMapper extends BaseMapper<Attendance> {
}
