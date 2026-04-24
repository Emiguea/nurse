package com.nurse.controller;

import com.nurse.common.Result;
import com.nurse.entity.Nurse;
import com.nurse.entity.SalaryRecord;
import com.nurse.service.NurseService;
import com.nurse.service.SalaryRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.*;

@RestController
@RequestMapping("/api/salary")
public class SalaryRecordController {

    @Autowired
    private SalaryRecordService salaryRecordService;

    @Autowired
    private NurseService nurseService;

    @GetMapping
    public Result<List<Map<String, Object>>> list(
            @RequestParam Integer year,
            @RequestParam Integer month) {

        List<SalaryRecord> records = salaryRecordService.getSalaryByMonth(year, month);
        List<Nurse> nurses = nurseService.getActiveNurses();
        Map<Long, Nurse> nurseMap = new HashMap<>();
        for (Nurse nurse : nurses) {
            nurseMap.put(nurse.getId(), nurse);
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (SalaryRecord record : records) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", record.getId());
            item.put("nurseId", record.getNurseId());

            Nurse nurse = nurseMap.get(record.getNurseId());
            if (nurse != null) {
                item.put("nurseNo", nurse.getNurseNo());
                item.put("nurseName", nurse.getName());
                item.put("nurseTitle", nurse.getTitle());
                item.put("workYears", nurse.getWorkYears());
            }

            item.put("baseSalary", record.getBaseSalary());
            item.put("performanceSalary", record.getPerformanceSalary());
            item.put("attendanceDays", record.getAttendanceDays());
            item.put("nightShiftCount", record.getNightShiftCount());
            item.put("totalSalary", record.getTotalSalary());
            item.put("status", record.getStatus());
            item.put("statusText", record.getStatus() == 1 ? "已发放" : "待发放");

            result.add(item);
        }

        return Result.success(result);
    }

    @PostMapping("/calculate")
    public Result<List<SalaryRecord>> calculate(
            @RequestParam Integer year,
            @RequestParam Integer month) {

        List<SalaryRecord> records = salaryRecordService.calculateMonthlySalary(year, month);
        return Result.success(records);
    }

    @PutMapping("/{id}/status")
    public Result<SalaryRecord> updateStatus(
            @PathVariable Long id,
            @RequestParam Integer status) {

        SalaryRecord record = new SalaryRecord();
        record.setId(id);
        record.setStatus(status);
        salaryRecordService.updateById(record);
        return Result.success(record);
    }

    @GetMapping("/export")
    public void export(
            @RequestParam Integer year,
            @RequestParam Integer month,
            HttpServletResponse response) {

        salaryRecordService.exportSalaryExcel(year, month, response);
    }
}
