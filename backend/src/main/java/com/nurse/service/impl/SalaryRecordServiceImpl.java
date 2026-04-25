package com.nurse.service.impl;

import cn.hutool.core.date.DateUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.HeadStyle;
import com.alibaba.excel.enums.poi.FillPatternTypeEnum;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nurse.entity.Attendance;
import com.nurse.entity.Nurse;
import com.nurse.entity.SalaryRecord;
import com.nurse.entity.Schedule;
import com.nurse.mapper.SalaryRecordMapper;
import com.nurse.service.AttendanceService;
import com.nurse.service.NurseService;
import com.nurse.service.ScheduleService;
import com.nurse.service.SalaryRecordService;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class SalaryRecordServiceImpl extends ServiceImpl<SalaryRecordMapper, SalaryRecord> implements SalaryRecordService {

    @Autowired
    private NurseService nurseService;

    @Autowired
    private ScheduleService scheduleService;

    @Autowired
    private AttendanceService attendanceService;

    private static final Map<String, Double> TITLE_PERFORMANCE_RATIO = new HashMap<>();
    static {
        TITLE_PERFORMANCE_RATIO.put("护士", 1.0);
        TITLE_PERFORMANCE_RATIO.put("护师", 1.2);
        TITLE_PERFORMANCE_RATIO.put("主管护师", 1.5);
        TITLE_PERFORMANCE_RATIO.put("副主任护师", 1.8);
        TITLE_PERFORMANCE_RATIO.put("主任护师", 2.0);
    }

    private static final int WORK_YEARS_THRESHOLD_1 = 5;
    private static final int WORK_YEARS_THRESHOLD_2 = 10;
    private static final int WORK_YEARS_THRESHOLD_3 = 15;
    private static final double WORK_YEARS_BONUS_1 = 0.05;
    private static final double WORK_YEARS_BONUS_2 = 0.10;
    private static final double WORK_YEARS_BONUS_3 = 0.15;
    private static final double NIGHT_SHIFT_BONUS = 100.0;

    @Override
    @Transactional
    public List<SalaryRecord> calculateMonthlySalary(Integer year, Integer month) {
        log.info("开始计算 {} 年 {} 月薪资", year, month);

        remove(new LambdaQueryWrapper<SalaryRecord>()
                .eq(SalaryRecord::getYear, year)
                .eq(SalaryRecord::getMonth, month)
                .eq(SalaryRecord::getDeleted, 0));

        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();
        int totalWorkDays = (int) ChronoUnit.DAYS.between(startDate, endDate) + 1;

        Map<Long, MonthlyWorkSummary> workSummaryMap = buildWorkSummary(year, month, startDate, endDate);

        List<Nurse> activeNurses = nurseService.getActiveNurses();
        List<SalaryRecord> salaryRecords = new ArrayList<>();

        for (Nurse nurse : activeNurses) {
            MonthlyWorkSummary summary = workSummaryMap.getOrDefault(nurse.getId(), new MonthlyWorkSummary(0, 0));

            double attendanceRatio = calculateAttendanceRatio(summary.getAttendanceDays(), totalWorkDays);
            BigDecimal performanceSalary = calculatePerformanceSalary(nurse, attendanceRatio);
            BigDecimal nightShiftBonus = calculateNightShiftBonus(summary.getNightShiftCount());
            BigDecimal totalSalary = nurse.getBaseSalary()
                    .add(performanceSalary)
                    .add(nightShiftBonus);

            SalaryRecord record = new SalaryRecord();
            record.setNurseId(nurse.getId());
            record.setYear(year);
            record.setMonth(month);
            record.setBaseSalary(nurse.getBaseSalary());
            record.setPerformanceSalary(performanceSalary);
            record.setNightShiftBonus(nightShiftBonus);
            record.setAttendanceDays(summary.getAttendanceDays());
            record.setNightShiftCount(summary.getNightShiftCount());
            record.setTotalSalary(totalSalary);
            record.setStatus(0);

            salaryRecords.add(record);
        }

        saveBatch(salaryRecords);
        log.info("薪资计算完成，共 {} 条记录", salaryRecords.size());
        return salaryRecords;
    }

    private Map<Long, MonthlyWorkSummary> buildWorkSummary(Integer year, Integer month,
                                                              LocalDate startDate, LocalDate endDate) {
        Map<Long, MonthlyWorkSummary> summaryMap = new HashMap<>();

        List<Schedule> schedules = scheduleService.getSchedulesByDateRange(startDate, endDate);
        Map<Long, List<Schedule>> nurseSchedules = schedules.stream()
                .collect(Collectors.groupingBy(Schedule::getNurseId));

        for (Map.Entry<Long, List<Schedule>> entry : nurseSchedules.entrySet()) {
            Long nurseId = entry.getKey();
            List<Schedule> nurseScheduleList = entry.getValue();

            int attendanceDays = (int) nurseScheduleList.stream()
                    .filter(s -> !"rest".equals(s.getShiftType()))
                    .count();

            int nightShiftCount = (int) nurseScheduleList.stream()
                    .filter(s -> "night".equals(s.getShiftType()))
                    .count();

            summaryMap.put(nurseId, new MonthlyWorkSummary(attendanceDays, nightShiftCount));
        }

        List<Attendance> attendances = attendanceService.getAttendanceByMonth(null, year, month);
        if (!attendances.isEmpty()) {
            Map<Long, List<Attendance>> nurseAttendances = attendances.stream()
                    .collect(Collectors.groupingBy(Attendance::getNurseId));

            for (Map.Entry<Long, List<Attendance>> entry : nurseAttendances.entrySet()) {
                Long nurseId = entry.getKey();
                List<Attendance> attendanceList = entry.getValue();

                int actualAttendance = (int) attendanceList.stream()
                        .filter(a -> "present".equals(a.getAttendanceType()))
                        .count();

                int actualNightShifts = (int) attendanceList.stream()
                        .filter(a -> "present".equals(a.getAttendanceType()) && "night".equals(a.getShiftType()))
                        .count();

                if (actualAttendance > 0) {
                    summaryMap.put(nurseId, new MonthlyWorkSummary(actualAttendance, actualNightShifts));
                }
            }
        }

        return summaryMap;
    }

    private double calculateAttendanceRatio(int attendanceDays, int totalDays) {
        if (totalDays <= 0) return 0.0;
        return Math.min(1.0, (double) attendanceDays / totalDays);
    }

    private BigDecimal calculatePerformanceSalary(Nurse nurse, double attendanceRatio) {
        double basePerformanceRatio = TITLE_PERFORMANCE_RATIO.getOrDefault(nurse.getTitle(), 1.0);
        double workYearsBonus = calculateWorkYearsBonus(nurse.getWorkYears());
        double totalPerformanceRatio = basePerformanceRatio * (1 + workYearsBonus) * attendanceRatio;
        return nurse.getBaseSalary().multiply(BigDecimal.valueOf(totalPerformanceRatio * 0.3));
    }

    private double calculateWorkYearsBonus(Integer workYears) {
        if (workYears == null) return 0.0;
        if (workYears >= WORK_YEARS_THRESHOLD_3) {
            return WORK_YEARS_BONUS_3;
        } else if (workYears >= WORK_YEARS_THRESHOLD_2) {
            return WORK_YEARS_BONUS_2;
        } else if (workYears >= WORK_YEARS_THRESHOLD_1) {
            return WORK_YEARS_BONUS_1;
        }
        return 0.0;
    }

    private BigDecimal calculateNightShiftBonus(int nightShiftCount) {
        return BigDecimal.valueOf(nightShiftCount * NIGHT_SHIFT_BONUS);
    }

    @Override
    public List<SalaryRecord> getSalaryByMonth(Integer year, Integer month) {
        return list(new LambdaQueryWrapper<SalaryRecord>()
                .eq(SalaryRecord::getYear, year)
                .eq(SalaryRecord::getMonth, month)
                .eq(SalaryRecord::getDeleted, 0)
                .orderByAsc(SalaryRecord::getId));
    }

    @Override
    public void exportSalaryExcel(Integer year, Integer month, HttpServletResponse response) {
        List<SalaryRecord> salaryRecords = getSalaryByMonth(year, month);
        if (salaryRecords == null || salaryRecords.isEmpty()) {
            throw new RuntimeException("该月份暂无薪资数据，请先进行薪资计算");
        }

        List<Nurse> activeNurses = nurseService.getActiveNurses();
        Map<Long, Nurse> nurseMap = activeNurses.stream()
                .collect(Collectors.toMap(Nurse::getId, n -> n));

        List<SalaryExcelExportVO> exportData = salaryRecords.stream()
                .map(record -> {
                    Nurse nurse = nurseMap.get(record.getNurseId());
                    SalaryExcelExportVO vo = new SalaryExcelExportVO();
                    vo.setNurseNo(nurse != null ? nurse.getNurseNo() : "");
                    vo.setName(nurse != null ? nurse.getName() : "");
                    vo.setTitle(nurse != null ? nurse.getTitle() : "");
                    vo.setWorkYears(nurse != null ? nurse.getWorkYears() : 0);
                    vo.setBaseSalary(record.getBaseSalary());
                    vo.setPerformanceSalary(record.getPerformanceSalary());
                    vo.setNightShiftBonus(record.getNightShiftBonus());
                    vo.setAttendanceDays(record.getAttendanceDays());
                    vo.setNightShiftCount(record.getNightShiftCount());
                    vo.setTotalSalary(record.getTotalSalary());
                    vo.setStatus(record.getStatus() == 1 ? "已发放" : "待发放");
                    return vo;
                })
                .collect(Collectors.toList());

        try {
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            String fileName = URLEncoder.encode(
                    String.format("护士薪资表_%d年%d月_%s", year, month, DateUtil.format(new Date(), "yyyyMMddHHmmss")),
                    StandardCharsets.UTF_8
            ).replaceAll("\\+", "%20");
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

            EasyExcel.write(response.getOutputStream(), SalaryExcelExportVO.class)
                    .sheet("薪资表")
                    .doWrite(exportData);

        } catch (IOException e) {
            log.error("导出Excel失败", e);
            throw new RuntimeException("导出Excel失败: " + e.getMessage());
        }
    }

    @Data
    @HeadStyle(fillPatternType = FillPatternTypeEnum.SOLID_FOREGROUND, fillForegroundColor = 9)
    public static class SalaryExcelExportVO {

        @ExcelProperty("工号")
        @ColumnWidth(12)
        private String nurseNo;

        @ExcelProperty("姓名")
        @ColumnWidth(10)
        private String name;

        @ExcelProperty("职称")
        @ColumnWidth(12)
        private String title;

        @ExcelProperty("工龄(年)")
        @ColumnWidth(10)
        private Integer workYears;

        @ExcelProperty("基本工资(元)")
        @ColumnWidth(15)
        private BigDecimal baseSalary;

        @ExcelProperty("绩效工资(元)")
        @ColumnWidth(15)
        private BigDecimal performanceSalary;

        @ExcelProperty("夜班补贴(元)")
        @ColumnWidth(15)
        private BigDecimal nightShiftBonus;

        @ExcelProperty("实际出勤天数")
        @ColumnWidth(14)
        private Integer attendanceDays;

        @ExcelProperty("夜班次数")
        @ColumnWidth(12)
        private Integer nightShiftCount;

        @ExcelProperty("实发工资(元)")
        @ColumnWidth(15)
        private BigDecimal totalSalary;

        @ExcelProperty("发放状态")
        @ColumnWidth(12)
        private String status;
    }

    @Data
    @AllArgsConstructor
    private static class MonthlyWorkSummary {
        private int attendanceDays;
        private int nightShiftCount;
    }
}
