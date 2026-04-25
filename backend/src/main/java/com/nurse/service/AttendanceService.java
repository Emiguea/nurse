package com.nurse.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nurse.entity.Attendance;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface AttendanceService extends IService<Attendance> {
    List<Attendance> getAttendanceByMonth(Long nurseId, Integer year, Integer month);
    Map<String, Object> getAttendanceSummary(Long nurseId, Integer year, Integer month);
}
