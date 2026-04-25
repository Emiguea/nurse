<template>
  <div class="attendance-page">
    <div class="page-container">
      <div class="page-header">
        <h2 class="page-title">
          <el-icon><Clock /></el-icon>
          考勤管理
        </h2>
      </div>

      <div class="filter-section">
        <el-form :inline="true" :model="filterForm">
          <el-form-item label="护士">
            <el-select
              v-model="filterForm.nurseId"
              placeholder="全部护士"
              clearable
              filterable
              style="width: 200px"
            >
              <el-option
                v-for="nurse in nurseList"
                :key="nurse.id"
                :label="nurse.name"
                :value="nurse.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="年份">
            <el-select v-model="filterForm.year" placeholder="选择年份" style="width: 120px">
              <el-option
                v-for="year in yearOptions"
                :key="year"
                :label="year + '年'"
                :value="year"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="月份">
            <el-select v-model="filterForm.month" placeholder="选择月份" style="width: 100px">
              <el-option
                v-for="month in 12"
                :key="month"
                :label="month + '月'"
                :value="month"
              />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="loadAttendanceData">
              <el-icon><Search /></el-icon>
              查询
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <div class="summary-section" v-if="filterForm.nurseId">
        <el-card>
          <template #header>
            <span>考勤汇总</span>
          </template>
          <el-row :gutter="20">
            <el-col :span="6">
              <div class="summary-item">
                <div class="summary-value">{{ summary.totalDays }}</div>
                <div class="summary-label">统计天数</div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="summary-item">
                <div class="summary-value" style="color: #67c23a">{{ summary.presentDays }}</div>
                <div class="summary-label">出勤天数</div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="summary-item">
                <div class="summary-value" style="color: #e6a23c">{{ summary.nightShiftCount }}</div>
                <div class="summary-label">夜班次数</div>
              </div>
            </el-col>
          </el-row>
        </el-card>
      </div>

      <div class="page-content" v-loading="loading">
        <el-table :data="attendanceList" stripe border style="width: 100%">
          <el-table-column prop="attendanceDate" label="日期" min-width="120" />
          <el-table-column label="护士" min-width="100">
            <template #default="scope">
              {{ getNurseName(scope.row.nurseId) }}
            </template>
          </el-table-column>
          <el-table-column prop="attendanceType" label="考勤类型" min-width="100">
            <template #default="scope">
              <el-tag :type="getAttendanceTypeColor(scope.row.attendanceType)" size="small">
                {{ getAttendanceTypeName(scope.row.attendanceType) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="shiftType" label="班次" min-width="80">
            <template #default="scope">
              <el-tag v-if="scope.row.shiftType" :type="getShiftTypeColor(scope.row.shiftType)" size="small">
                {{ getShiftTypeName(scope.row.shiftType) }}
              </el-tag>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column prop="remark" label="备注" min-width="150">
            <template #default="scope">
              {{ scope.row.remark || '-' }}
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { getNurseList } from '@/api/nurse'
import { getAttendanceList, getAttendanceSummary } from '@/api/attendance'
import dayjs from 'dayjs'

const loading = ref(false)
const nurseList = ref([])
const attendanceList = ref([])
const summary = ref({
  totalDays: 0,
  presentDays: 0,
  nightShiftCount: 0
})

const currentYear = dayjs().year()
const currentMonth = dayjs().month() + 1

const filterForm = reactive({
  nurseId: null,
  year: currentYear,
  month: currentMonth
})

const yearOptions = computed(() => {
  const years = []
  for (let i = currentYear - 5; i <= currentYear; i++) {
    years.push(i)
  }
  return years
})

const getNurseName = (nurseId) => {
  const nurse = nurseList.value.find(n => n.id === nurseId)
  return nurse ? nurse.name : '-'
}

const getAttendanceTypeName = (type) => {
  const map = {
    present: '正常出勤',
    vacation: '休假',
    sick: '病假',
    other: '其他'
  }
  return map[type] || type
}

const getAttendanceTypeColor = (type) => {
  const map = {
    present: 'success',
    vacation: 'warning',
    sick: 'danger',
    other: 'info'
  }
  return map[type] || ''
}

const getShiftTypeName = (type) => {
  const map = {
    morning: '早班',
    afternoon: '午班',
    night: '夜班'
  }
  return map[type] || type
}

const getShiftTypeColor = (type) => {
  const map = {
    morning: 'primary',
    afternoon: 'success',
    night: 'warning'
  }
  return map[type] || ''
}

const loadNurseList = async () => {
  try {
    const res = await getNurseList()
    nurseList.value = res.data || []
  } catch (e) {
    console.error(e)
  }
}

const loadAttendanceData = async () => {
  loading.value = true
  try {
    const res = await getAttendanceList({
      nurseId: filterForm.nurseId,
      year: filterForm.year,
      month: filterForm.month
    })
    attendanceList.value = res.data || []

    if (filterForm.nurseId) {
      const summaryRes = await getAttendanceSummary({
        nurseId: filterForm.nurseId,
        year: filterForm.year,
        month: filterForm.month
      })
      summary.value = summaryRes.data || summary.value
    }
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadNurseList()
  loadAttendanceData()
})
</script>

<style scoped>
.filter-section {
  margin-bottom: 20px;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
}

.summary-section {
  margin-bottom: 20px;
}

.summary-item {
  text-align: center;
}

.summary-value {
  font-size: 28px;
  font-weight: 700;
  color: #409eff;
  margin-bottom: 4px;
}

.summary-label {
  font-size: 14px;
  color: #909399;
}

@media (max-width: 768px) {
  .filter-section .el-form-item {
    margin-bottom: 12px;
  }

  .filter-section .el-select {
    width: 100% !important;
  }

  .summary-value {
    font-size: 20px;
  }
}
</style>
