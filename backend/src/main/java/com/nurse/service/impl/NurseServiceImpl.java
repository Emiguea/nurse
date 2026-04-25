package com.nurse.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nurse.entity.Nurse;
import com.nurse.mapper.NurseMapper;
import com.nurse.service.NurseService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NurseServiceImpl extends ServiceImpl<NurseMapper, Nurse> implements NurseService {

    @Override
    public List<Nurse> getActiveNurses() {
        return list(new LambdaQueryWrapper<Nurse>()
                .eq(Nurse::getStatus, 1)
                .eq(Nurse::getDeleted, 0));
    }
}
