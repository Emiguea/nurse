package com.nurse.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nurse.entity.Attendance;
import com.nurse.mapper.AttendanceMapper;
import com.nurse.service.AttendanceService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AttendanceServiceImpl extends ServiceImpl<AttendanceMapper, Attendance> implements AttendanceService {

    @Override
    public List<Attendance> getAttendanceByMonth(Long nurseId, Integer year, Integer month) {
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();

        return list(new LambdaQueryWrapper<Attendance>()
                .eq(nurseId != null, Attendance::getNurseId, nurseId)
                .between(Attendance::getAttendanceDate, startDate, endDate)
                .eq(Attendance::getDeleted, 0)
                .orderByAsc(Attendance::getAttendanceDate));
    }

    @Override
    public Map<String, Object> getAttendanceSummary(Long nurseId, Integer year, Integer month) {
        List<Attendance> records = getAttendanceByMonth(nurseId, year, month);

        long presentCount = records.stream()
                .filter(r -> "present".equals(r.getAttendanceType()))
                .count();
        long nightShiftCount = records.stream()
                .filter(r -> "night".equals(r.getShiftType()) && "present".equals(r.getAttendanceType()))
                .count();

        Map<String, Object> summary = new HashMap<>();
        summary.put("totalDays", records.size());
        summary.put("presentDays", (int) presentCount);
        summary.put("nightShiftCount", (int) nightShiftCount);

        return summary;
    }
}
