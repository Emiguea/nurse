package com.nurse.service.impl;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nurse.entity.Nurse;
import com.nurse.entity.Schedule;
import com.nurse.mapper.ScheduleMapper;
import com.nurse.service.NurseService;
import com.nurse.service.ScheduleService;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ScheduleServiceImpl extends ServiceImpl<ScheduleMapper, Schedule> implements ScheduleService {

    @Autowired
    private NurseService nurseService;

    private static final int MIN_STAFF_PER_SHIFT = 2;

    private static final Map<String, Double> TITLE_WEIGHT = new HashMap<>();
    static {
        TITLE_WEIGHT.put("护士", 1.0);
        TITLE_WEIGHT.put("护师", 1.2);
        TITLE_WEIGHT.put("主管护师", 1.5);
        TITLE_WEIGHT.put("副主任护师", 1.8);
        TITLE_WEIGHT.put("主任护师", 2.0);
    }

    @Override
    public List<Schedule> getSchedulesByDate(LocalDate date) {
        return list(new LambdaQueryWrapper<Schedule>()
                .eq(Schedule::getScheduleDate, date)
                .eq(Schedule::getStatus, 1)
                .eq(Schedule::getDeleted, 0));
    }

    @Override
    public List<Schedule> getSchedulesByDateRange(LocalDate startDate, LocalDate endDate) {
        return list(new LambdaQueryWrapper<Schedule>()
                .between(Schedule::getScheduleDate, startDate, endDate)
                .eq(Schedule::getStatus, 1)
                .eq(Schedule::getDeleted, 0)
                .orderByAsc(Schedule::getScheduleDate, Schedule::getNurseId));
    }

    @Override
    public Map<LocalDate, List<Schedule>> getSchedulesGroupedByDate(LocalDate startDate, LocalDate endDate) {
        List<Schedule> schedules = getSchedulesByDateRange(startDate, endDate);
        return schedules.stream()
                .collect(Collectors.groupingBy(Schedule::getScheduleDate,
                        LinkedHashMap::new, Collectors.toList()));
    }

    @Override
    @Transactional
    public Map<LocalDate, List<Schedule>> autoGenerateSchedule(LocalDate startDate, LocalDate endDate) {
        log.info("开始自动排班: {} - {}", startDate, endDate);

        remove(new LambdaQueryWrapper<Schedule>()
                .between(Schedule::getScheduleDate, startDate, endDate)
                .eq(Schedule::getDeleted, 0));

        List<Nurse> activeNurses = nurseService.getActiveNurses();
        if (activeNurses.size() < MIN_STAFF_PER_SHIFT) {
            throw new RuntimeException("在职护士人数不足，无法满足每班次至少" + MIN_STAFF_PER_SHIFT + "人的要求");
        }

        Map<Long, NurseScheduleContext> nurseContextMap = initializeNurseContext(activeNurses);

        Map<LocalDate, List<Schedule>> result = new LinkedHashMap<>();

        LocalDate currentDate = startDate;
        while (!currentDate.isAfter(endDate)) {
            List<Schedule> daySchedules = generateDaySchedule(currentDate, nurseContextMap);
            result.put(currentDate, daySchedules);
            currentDate = currentDate.plusDays(1);
        }

        List<Schedule> allSchedules = result.values().stream()
                .flatMap(List::stream)
                .collect(Collectors.toList());
        saveBatch(allSchedules);

        log.info("自动排班完成，共生成 {} 条排班记录", allSchedules.size());
        return result;
    }

    private Map<Long, NurseScheduleContext> initializeNurseContext(List<Nurse> nurses) {
        Map<Long, NurseScheduleContext> contextMap = new HashMap<>();
        for (Nurse nurse : nurses) {
            NurseScheduleContext context = new NurseScheduleContext();
            context.setNurse(nurse);
            context.setWorkCount(0);
            context.setNightShiftCount(0);
            context.setLastDayOff(false);
            context.setLastShiftType(null);
            context.setWeight(calculateNurseWeight(nurse));
            contextMap.put(nurse.getId(), context);
        }
        return contextMap;
    }

    private double calculateNurseWeight(Nurse nurse) {
        double titleWeight = TITLE_WEIGHT.getOrDefault(nurse.getTitle(), 1.0);
        double yearWeight = 1.0 + (nurse.getWorkYears() * 0.05);
        return titleWeight * yearWeight;
    }

    private List<Schedule> generateDaySchedule(LocalDate date,
                                                 Map<Long, NurseScheduleContext> nurseContextMap) {
        List<Schedule> schedules = new ArrayList<>();

        boolean isWeekend = date.getDayOfWeek() == DayOfWeek.SATURDAY ||
                date.getDayOfWeek() == DayOfWeek.SUNDAY;

        List<NurseScheduleContext> availableNurses = getAvailableNurses(nurseContextMap);

        if (availableNurses.isEmpty()) {
            availableNurses = new ArrayList<>(nurseContextMap.values());
        }

        List<NurseScheduleContext> morningNurses = selectNursesForShift(
                availableNurses, "morning", nurseContextMap);
        for (NurseScheduleContext ctx : morningNurses) {
            schedules.add(createSchedule(ctx.getNurse(), date, "morning"));
            ctx.incrementWorkCount();
            ctx.setLastShiftType("morning");
            ctx.setLastDayOff(false);
        }

        List<NurseScheduleContext> remainingAfterMorning = availableNurses.stream()
                .filter(n -> !morningNurses.contains(n))
                .collect(Collectors.toList());

        List<NurseScheduleContext> afternoonNurses = selectNursesForShift(
                remainingAfterMorning.isEmpty() ? availableNurses : remainingAfterMorning,
                "afternoon", nurseContextMap);
        for (NurseScheduleContext ctx : afternoonNurses) {
            schedules.add(createSchedule(ctx.getNurse(), date, "afternoon"));
            ctx.incrementWorkCount();
            ctx.setLastShiftType("afternoon");
            ctx.setLastDayOff(false);
        }

        List<NurseScheduleContext> remainingAfterAfternoon = availableNurses.stream()
                .filter(n -> !morningNurses.contains(n) && !afternoonNurses.contains(n))
                .collect(Collectors.toList());

        List<NurseScheduleContext> nightNurses = selectNursesForNightShift(
                remainingAfterAfternoon.isEmpty() ? availableNurses : remainingAfterAfternoon,
                nurseContextMap);
        for (NurseScheduleContext ctx : nightNurses) {
            schedules.add(createSchedule(ctx.getNurse(), date, "night"));
            ctx.incrementWorkCount();
            ctx.incrementNightShiftCount();
            ctx.setLastShiftType("night");
            ctx.setLastDayOff(false);
            ctx.setNeedDayOff(true);
        }

        Set<Long> scheduledNurseIds = schedules.stream()
                .map(Schedule::getNurseId)
                .collect(Collectors.toSet());

        for (NurseScheduleContext ctx : nurseContextMap.values()) {
            if (!scheduledNurseIds.contains(ctx.getNurse().getId())) {
                if (ctx.isNeedDayOff() || (!isWeekend && ctx.getWorkCount() >= 5)) {
                    schedules.add(createSchedule(ctx.getNurse(), date, "rest"));
                    ctx.setLastDayOff(true);
                    ctx.setNeedDayOff(false);
                } else {
                    schedules.add(createSchedule(ctx.getNurse(), date, "rest"));
                    ctx.setLastDayOff(true);
                }
                ctx.setLastShiftType("rest");
            }
        }

        return schedules;
    }

    private List<NurseScheduleContext> getAvailableNurses(Map<Long, NurseScheduleContext> contextMap) {
        return contextMap.values().stream()
                .filter(ctx -> !ctx.isNeedDayOff())
                .filter(ctx -> !ctx.isLastDayOff() || ctx.getWorkCount() <= 0)
                .collect(Collectors.toList());
    }

    private List<NurseScheduleContext> selectNursesForShift(List<NurseScheduleContext> candidates,
                                                               String shiftType,
                                                               Map<Long, NurseScheduleContext> contextMap) {
        List<NurseScheduleContext> available = new ArrayList<>(candidates);

        available.sort((a, b) -> {
            int workCompare = Integer.compare(a.getWorkCount(), b.getWorkCount());
            if (workCompare != 0) return workCompare;
            return Double.compare(b.getWeight(), a.getWeight());
        });

        int needCount = Math.min(MIN_STAFF_PER_SHIFT, available.size());
        List<NurseScheduleContext> selected = new ArrayList<>();

        for (int i = 0; i < needCount && i < available.size(); i++) {
            selected.add(available.get(i));
        }

        if (selected.isEmpty() && !available.isEmpty()) {
            selected.add(available.get(0));
        }

        return selected;
    }

    private List<NurseScheduleContext> selectNursesForNightShift(List<NurseScheduleContext> candidates,
                                                                    Map<Long, NurseScheduleContext> contextMap) {
        List<NurseScheduleContext> available = new ArrayList<>(candidates);

        available.sort((a, b) -> {
            int nightCompare = Integer.compare(a.getNightShiftCount(), b.getNightShiftCount());
            if (nightCompare != 0) return nightCompare;
            int workCompare = Integer.compare(a.getWorkCount(), b.getWorkCount());
            if (workCompare != 0) return workCompare;
            return Double.compare(b.getWeight(), a.getWeight());
        });

        int needCount = Math.min(MIN_STAFF_PER_SHIFT, available.size());
        List<NurseScheduleContext> selected = new ArrayList<>();

        for (int i = 0; i < needCount && i < available.size(); i++) {
            selected.add(available.get(i));
        }

        if (selected.isEmpty() && !available.isEmpty()) {
            selected.add(available.get(0));
        }

        return selected;
    }

    private Schedule createSchedule(Nurse nurse, LocalDate date, String shiftType) {
        Schedule schedule = new Schedule();
        schedule.setNurseId(nurse.getId());
        schedule.setScheduleDate(date);
        schedule.setShiftType(shiftType);
        schedule.setStatus(1);
        return schedule;
    }

    @Data
    private static class NurseScheduleContext {
        private Nurse nurse;
        private int workCount;
        private int nightShiftCount;
        private boolean lastDayOff;
        private String lastShiftType;
        private double weight;
        private boolean needDayOff;

        public void incrementWorkCount() {
            this.workCount++;
        }

        public void incrementNightShiftCount() {
            this.nightShiftCount++;
        }
    }
}
