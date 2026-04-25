package com.nurse.controller;

import com.nurse.common.Result;
import com.nurse.entity.Attendance;
import com.nurse.entity.Nurse;
import com.nurse.service.AttendanceService;
import com.nurse.service.NurseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    @Autowired
    private AttendanceService attendanceService;

    @Autowired
    private NurseService nurseService;

    @GetMapping
    public Result<List<Attendance>> list(
            @RequestParam(required = false) Long nurseId,
            @RequestParam Integer year,
            @RequestParam Integer month) {

        List<Attendance> records = attendanceService.getAttendanceByMonth(nurseId, year, month);
        return Result.success(records);
    }

    @PostMapping
    public Result<Attendance> create(@RequestBody Attendance attendance) {
        attendanceService.save(attendance);
        return Result.success(attendance);
    }

    @PutMapping("/{id}")
    public Result<Attendance> update(@PathVariable Long id, @RequestBody Attendance attendance) {
        attendance.setId(id);
        attendanceService.updateById(attendance);
        return Result.success(attendance);
    }

    @GetMapping("/summary")
    public Result<Map<String, Object>> getSummary(
            @RequestParam Long nurseId,
            @RequestParam Integer year,
            @RequestParam Integer month) {

        Map<String, Object> summary = attendanceService.getAttendanceSummary(nurseId, year, month);
        return Result.success(summary);
    }

    @GetMapping("/types")
    public Result<List<Map<String, String>>> getAttendanceTypes() {
        List<Map<String, String>> types = new ArrayList<>();
        types.add(createType("present", "正常出勤"));
        types.add(createType("vacation", "休假"));
        types.add(createType("sick", "病假"));
        types.add(createType("other", "其他"));
        return Result.success(types);
    }

    private Map<String, String> createType(String value, String label) {
        Map<String, String> map = new HashMap<>();
        map.put("value", value);
        map.put("label", label);
        return map;
    }
}
