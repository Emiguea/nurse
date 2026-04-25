package com.nurse.controller;

import cn.hutool.core.date.DateUtil;
import com.nurse.common.Result;
import com.nurse.entity.Nurse;
import com.nurse.entity.Schedule;
import com.nurse.service.NurseService;
import com.nurse.service.ScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/schedules")
public class ScheduleController {

    @Autowired
    private ScheduleService scheduleService;

    @Autowired
    private NurseService nurseService;

    @GetMapping
    public Result<Map<String, Object>> list(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        Map<LocalDate, List<Schedule>> schedulesByDate = scheduleService.getSchedulesGroupedByDate(startDate, endDate);
        List<Nurse> nurses = nurseService.getActiveNurses();

        Map<Long, Nurse> nurseMap = new HashMap<>();
        for (Nurse nurse : nurses) {
            nurseMap.put(nurse.getId(), nurse);
        }

        List<Map<String, Object>> resultList = new ArrayList<>();
        for (Map.Entry<LocalDate, List<Schedule>> entry : schedulesByDate.entrySet()) {
            Map<String, Object> dayResult = new LinkedHashMap<>();
            dayResult.put("date", entry.getKey());
            dayResult.put("dateStr", DateUtil.format(entry.getKey(), "yyyy-MM-dd"));

            Map<String, List<Map<String, Object>>> shifts = new LinkedHashMap<>();
            shifts.put("morning", new ArrayList<>());
            shifts.put("afternoon", new ArrayList<>());
            shifts.put("night", new ArrayList<>());
            shifts.put("rest", new ArrayList<>());

            for (Schedule schedule : entry.getValue()) {
                Nurse nurse = nurseMap.get(schedule.getNurseId());
                Map<String, Object> scheduleInfo = new HashMap<>();
                scheduleInfo.put("id", schedule.getId());
                scheduleInfo.put("nurseId", schedule.getNurseId());
                scheduleInfo.put("nurseName", nurse != null ? nurse.getName() : "");
                scheduleInfo.put("nurseTitle", nurse != null ? nurse.getTitle() : "");
                scheduleInfo.put("shiftType", schedule.getShiftType());
                scheduleInfo.put("status", schedule.getStatus());

                String shiftType = schedule.getShiftType();
                if (shifts.containsKey(shiftType)) {
                    shifts.get(shiftType).add(scheduleInfo);
                }
            }

            dayResult.put("shifts", shifts);
            resultList.add(dayResult);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("dates", resultList);
        result.put("nurses", nurses);

        return Result.success(result);
    }

    @PostMapping("/auto-generate")
    public Result<Map<String, Object>> autoGenerate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        Map<LocalDate, List<Schedule>> schedules = scheduleService.autoGenerateSchedule(startDate, endDate);

        Map<String, Object> result = new HashMap<>();
        result.put("startDate", startDate);
        result.put("endDate", endDate);
        result.put("totalDays", schedules.size());
        result.put("totalSchedules", schedules.values().stream().mapToInt(List::size).sum());

        return Result.success(result);
    }

    @PutMapping("/{id}")
    public Result<Schedule> update(@PathVariable Long id, @RequestBody Schedule schedule) {
        schedule.setId(id);
        scheduleService.updateById(schedule);
        return Result.success(schedule);
    }

    @GetMapping("/shift-types")
    public Result<List<Map<String, String>>> getShiftTypes() {
        List<Map<String, String>> types = new ArrayList<>();
        types.add(createShiftType("morning", "早班"));
        types.add(createShiftType("afternoon", "午班"));
        types.add(createShiftType("night", "夜班"));
        types.add(createShiftType("rest", "休息"));
        return Result.success(types);
    }

    private Map<String, String> createShiftType(String value, String label) {
        Map<String, String> map = new HashMap<>();
        map.put("value", value);
        map.put("label", label);
        return map;
    }
}
