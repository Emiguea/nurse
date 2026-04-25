package com.nurse.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nurse.entity.SalaryRecord;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

public interface SalaryRecordService extends IService<SalaryRecord> {
    List<SalaryRecord> calculateMonthlySalary(Integer year, Integer month);
    List<SalaryRecord> getSalaryByMonth(Integer year, Integer month);
    void exportSalaryExcel(Integer year, Integer month, HttpServletResponse response);
}
