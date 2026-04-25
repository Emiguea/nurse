package com.nurse;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.nurse.mapper")
public class NurseManagementApplication {
    public static void main(String[] args) {
        SpringApplication.run(NurseManagementApplication.class, args);
    }
}
