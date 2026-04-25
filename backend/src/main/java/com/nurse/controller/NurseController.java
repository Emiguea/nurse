package com.nurse.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.nurse.common.Result;
import com.nurse.entity.Nurse;
import com.nurse.service.NurseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/nurses")
public class NurseController {

    @Autowired
    private NurseService nurseService;

    @GetMapping
    public Result<List<Nurse>> list() {
        List<Nurse> nurses = nurseService.list(new LambdaQueryWrapper<Nurse>()
                .eq(Nurse::getDeleted, 0)
                .orderByDesc(Nurse::getCreateTime));
        return Result.success(nurses);
    }

    @GetMapping("/{id}")
    public Result<Nurse> getById(@PathVariable Long id) {
        Nurse nurse = nurseService.getById(id);
        if (nurse == null || nurse.getDeleted() == 1) {
            return Result.error("护士信息不存在");
        }
        return Result.success(nurse);
    }

    @PostMapping
    public Result<Nurse> create(@RequestBody Nurse nurse) {
        nurse.setStatus(1);
        nurse.setDeleted(0);
        nurseService.save(nurse);
        return Result.success(nurse);
    }

    @PutMapping("/{id}")
    public Result<Nurse> update(@PathVariable Long id, @RequestBody Nurse nurse) {
        nurse.setId(id);
        nurseService.updateById(nurse);
        return Result.success(nurse);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Nurse nurse = new Nurse();
        nurse.setId(id);
        nurse.setDeleted(1);
        nurseService.updateById(nurse);
        return Result.success();
    }
}
