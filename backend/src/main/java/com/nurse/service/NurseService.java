package com.nurse.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nurse.entity.Nurse;

import java.util.List;

public interface NurseService extends IService<Nurse> {
    List<Nurse> getActiveNurses();
}
