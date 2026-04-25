CREATE DATABASE IF NOT EXISTS nurse_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE nurse_management;

CREATE TABLE IF NOT EXISTS nurse (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    nurse_no VARCHAR(32) NOT NULL UNIQUE COMMENT '护士工号',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    gender TINYINT DEFAULT 0 COMMENT '性别：0-男，1-女',
    phone VARCHAR(20) COMMENT '联系电话',
    title VARCHAR(32) NOT NULL COMMENT '职称：护士、护师、主管护师、副主任护师、主任护师',
    work_years INT DEFAULT 0 COMMENT '工作年限',
    base_salary DECIMAL(10,2) DEFAULT 0 COMMENT '基本工资',
    status TINYINT DEFAULT 1 COMMENT '状态：0-离职，1-在职',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    INDEX idx_nurse_no (nurse_no),
    INDEX idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='护士信息表';

CREATE TABLE IF NOT EXISTS schedule (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    nurse_id BIGINT NOT NULL COMMENT '护士ID',
    schedule_date DATE NOT NULL COMMENT '排班日期',
    shift_type VARCHAR(20) NOT NULL COMMENT '班次类型：morning-早班，afternoon-午班，night-夜班，rest-休息',
    status TINYINT DEFAULT 1 COMMENT '状态：0-取消，1-生效',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    UNIQUE KEY uk_nurse_date (nurse_id, schedule_date),
    INDEX idx_schedule_date (schedule_date),
    INDEX idx_nurse_id (nurse_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='排班表';

CREATE TABLE IF NOT EXISTS attendance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    nurse_id BIGINT NOT NULL COMMENT '护士ID',
    attendance_date DATE NOT NULL COMMENT '考勤日期',
    attendance_type VARCHAR(20) NOT NULL COMMENT '考勤类型：present-正常出勤，vacation-休假，sick-病假，other-其他',
    shift_type VARCHAR(20) COMMENT '班次类型',
    remark VARCHAR(255) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_attendance_date (attendance_date),
    INDEX idx_nurse_id (nurse_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考勤记录表';

CREATE TABLE IF NOT EXISTS salary_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    nurse_id BIGINT NOT NULL COMMENT '护士ID',
    year INT NOT NULL COMMENT '年份',
    month INT NOT NULL COMMENT '月份',
    base_salary DECIMAL(10,2) DEFAULT 0 COMMENT '基本工资',
    performance_salary DECIMAL(10,2) DEFAULT 0 COMMENT '绩效工资',
    night_shift_bonus DECIMAL(10,2) DEFAULT 0 COMMENT '夜班补贴',
    attendance_days INT DEFAULT 0 COMMENT '实际出勤天数',
    night_shift_count INT DEFAULT 0 COMMENT '夜班次数',
    total_salary DECIMAL(10,2) DEFAULT 0 COMMENT '实发工资',
    status TINYINT DEFAULT 0 COMMENT '状态：0-待发放，1-已发放',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    UNIQUE KEY uk_nurse_year_month (nurse_id, year, month),
    INDEX idx_year_month (year, month),
    INDEX idx_nurse_id (nurse_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='薪资记录表';

ALTER TABLE salary_record ADD COLUMN IF NOT EXISTS night_shift_bonus DECIMAL(10,2) DEFAULT 0 COMMENT '夜班补贴' AFTER performance_salary;

INSERT INTO nurse (nurse_no, name, gender, phone, title, work_years, base_salary, status) VALUES
('N001', '张三', 0, '13800138001', '护士', 3, 5000.00, 1),
('N002', '李四', 1, '13800138002', '护师', 5, 6000.00, 1),
('N003', '王五', 1, '13800138003', '主管护师', 8, 8000.00, 1),
('N004', '赵六', 0, '13800138004', '护士', 2, 4800.00, 1),
('N005', '钱七', 1, '13800138005', '护师', 6, 6500.00, 1);
