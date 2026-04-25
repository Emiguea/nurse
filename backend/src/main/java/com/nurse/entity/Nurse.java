package com.nurse.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("nurse")
public class Nurse {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String nurseNo;
    private String name;
    private Integer gender;
    private String phone;
    private String title;
    private Integer workYears;
    private BigDecimal baseSalary;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
}
