package com.nurse.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nurse.entity.Schedule;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface ScheduleService extends IService<Schedule> {
    List<Schedule> getSchedulesByDate(LocalDate date);
    List<Schedule> getSchedulesByDateRange(LocalDate startDate, LocalDate endDate);
    Map<LocalDate, List<Schedule>> autoGenerateSchedule(LocalDate startDate, LocalDate endDate);
    Map<LocalDate, List<Schedule>> getSchedulesGroupedByDate(LocalDate startDate, LocalDate endDate);
}
