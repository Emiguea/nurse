package com.nurse.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("salary_record")
public class SalaryRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long nurseId;
    private Integer year;
    private Integer month;
    private BigDecimal baseSalary;
    private BigDecimal performanceSalary;
    private BigDecimal nightShiftBonus;
    private Integer attendanceDays;
    private Integer nightShiftCount;
    private BigDecimal totalSalary;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
}
