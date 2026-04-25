<template>
  <div class="schedule-page">
    <div class="page-container">
      <div class="page-header">
        <h2 class="page-title">
          <el-icon><Calendar /></el-icon>
          排班管理
        </h2>
        <div class="header-actions">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            @change="loadScheduleData"
            style="width: 300px; margin-right: 12px"
          />
          <el-button type="primary" @click="handleAutoGenerate">
            <el-icon><MagicStick /></el-icon>
            智能排班
          </el-button>
        </div>
      </div>

      <div class="legend-section">
        <span class="legend-item">
          <span class="legend-color" style="background: #409eff"></span>
          早班
        </span>
        <span class="legend-item">
          <span class="legend-color" style="background: #67c23a"></span>
          午班
        </span>
        <span class="legend-item">
          <span class="legend-color" style="background: #e6a23c"></span>
          夜班
        </span>
        <span class="legend-item">
          <span class="legend-color" style="background: #909399"></span>
          休息
        </span>
      </div>

      <div class="page-content" v-loading="loading">
        <el-empty v-if="scheduleDates.length === 0" description="暂无排班数据，请先进行智能排班" />

        <div v-else class="schedule-table-wrapper">
          <div v-for="(dayData, index) in scheduleDates" :key="index" class="day-schedule">
            <div class="day-header">
              <span class="day-date">{{ dayData.dateStr }}</span>
              <span class="day-week">{{ getDayOfWeek(dayData.date) }}</span>
            </div>

            <div class="day-content">
              <div class="shift-group">
                <div class="shift-title morning">早班</div>
                <div class="nurse-list">
                  <div
                    v-for="(nurse, idx) in dayData.shifts.morning"
                    :key="idx"
                    class="nurse-item morning"
                  >
                    <span class="nurse-name">{{ nurse.nurseName }}</span>
                    <el-tag size="small" type="primary">{{ nurse.nurseTitle }}</el-tag>
                  </div>
                  <div v-if="dayData.shifts.morning.length === 0" class="empty-shift">
                    暂无排班
                  </div>
                </div>
              </div>

              <div class="shift-group">
                <div class="shift-title afternoon">午班</div>
                <div class="nurse-list">
                  <div
                    v-for="(nurse, idx) in dayData.shifts.afternoon"
                    :key="idx"
                    class="nurse-item afternoon"
                  >
                    <span class="nurse-name">{{ nurse.nurseName }}</span>
                    <el-tag size="small" type="success">{{ nurse.nurseTitle }}</el-tag>
                  </div>
                  <div v-if="dayData.shifts.afternoon.length === 0" class="empty-shift">
                    暂无排班
                  </div>
                </div>
              </div>

              <div class="shift-group">
                <div class="shift-title night">夜班</div>
                <div class="nurse-list">
                  <div
                    v-for="(nurse, idx) in dayData.shifts.night"
                    :key="idx"
                    class="nurse-item night"
                  >
                    <span class="nurse-name">{{ nurse.nurseName }}</span>
                    <el-tag size="small" type="warning">{{ nurse.nurseTitle }}</el-tag>
                  </div>
                  <div v-if="dayData.shifts.night.length === 0" class="empty-shift">
                    暂无排班
                  </div>
                </div>
              </div>

              <div class="shift-group">
                <div class="shift-title rest">休息</div>
                <div class="nurse-list">
                  <div
                    v-for="(nurse, idx) in dayData.shifts.rest"
                    :key="idx"
                    class="nurse-item rest"
                  >
                    <span class="nurse-name">{{ nurse.nurseName }}</span>
                    <el-tag size="small" type="info">{{ nurse.nurseTitle }}</el-tag>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <el-dialog
      v-model="generateDialogVisible"
      title="智能排班"
      width="400px"
      :close-on-click-modal="false"
    >
      <el-form label-width="100px">
        <el-form-item label="开始日期">
          <el-date-picker
            v-model="generateStartDate"
            type="date"
            placeholder="选择开始日期"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="结束日期">
          <el-date-picker
            v-model="generateEndDate"
            type="date"
            placeholder="选择结束日期"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <div class="generate-tips">
        <el-alert
          title="排班规则说明"
          type="info"
          :closable="false"
          show-icon
        >
          <template #default>
            <ul>
              <li>• 融合职称等级、工作年限权重推荐</li>
              <li>• 确保每日最低2人在岗</li>
              <li>• 夜班上完次日强制调休</li>
              <li>• 工作负载均衡分配</li>
            </ul>
          </template>
        </el-alert>
      </div>
      <template #footer>
        <el-button @click="generateDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmGenerate" :loading="generating">
          开始排班
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import { getScheduleList, autoGenerateSchedule } from '@/api/schedule'

const loading = ref(false)
const generating = ref(false)
const scheduleDates = ref([])
const dateRange = ref([])
const generateDialogVisible = ref(false)
const generateStartDate = ref('')
const generateEndDate = ref('')

const getDefaultDateRange = () => {
  const today = dayjs()
  const startOfMonth = today.startOf('month').format('YYYY-MM-DD')
  const endOfMonth = today.endOf('month').format('YYYY-MM-DD')
  return [startOfMonth, endOfMonth]
}

const loadScheduleData = async () => {
  if (!dateRange.value || dateRange.value.length !== 2) {
    dateRange.value = getDefaultDateRange()
  }

  const [startDate, endDate] = dateRange.value
  if (!startDate || !endDate) return

  loading.value = true
  try {
    const res = await getScheduleList({ startDate, endDate })
    scheduleDates.value = res.data?.dates || []
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const getDayOfWeek = (dateStr) => {
  const days = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
  const date = dayjs(dateStr)
  return days[date.day()]
}

const handleAutoGenerate = () => {
  generateStartDate.value = dateRange.value[0] || ''
  generateEndDate.value = dateRange.value[1] || ''
  generateDialogVisible.value = true
}

const confirmGenerate = async () => {
  if (!generateStartDate.value || !generateEndDate.value) {
    ElMessage.warning('请选择开始日期和结束日期')
    return
  }

  generating.value = true
  try {
    await ElMessageBox.confirm(
      '智能排班将覆盖选中日期范围内的现有排班数据，确定继续吗？',
      '提示',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )

    const res = await autoGenerateSchedule({
      startDate: generateStartDate.value,
      endDate: generateEndDate.value
    })

    ElMessage.success(`排班完成！共生成 ${res.data?.totalSchedules || 0} 条排班记录`)
    generateDialogVisible.value = false
    dateRange.value = [generateStartDate.value, generateEndDate.value]
    loadScheduleData()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e.message || '排班失败')
    }
  } finally {
    generating.value = false
  }
}

onMounted(() => {
  dateRange.value = getDefaultDateRange()
  nextTick(() => {
    loadScheduleData()
  })
})
</script>

<style scoped>
.legend-section {
  display: flex;
  gap: 24px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: #606266;
}

.legend-color {
  width: 16px;
  height: 16px;
  border-radius: 4px;
}

.schedule-table-wrapper {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.day-schedule {
  background: #fff;
  border-radius: 8px;
  border: 1px solid #ebeef5;
  overflow: hidden;
}

.day-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  padding: 12px 16px;
  display: flex;
  gap: 12px;
  align-items: center;
}

.day-date {
  font-size: 16px;
  font-weight: 600;
}

.day-week {
  font-size: 14px;
  opacity: 0.9;
}

.day-content {
  padding: 16px;
}

.shift-group {
  margin-bottom: 16px;
}

.shift-group:last-child {
  margin-bottom: 0;
}

.shift-title {
  font-size: 14px;
  font-weight: 600;
  padding: 8px 12px;
  border-radius: 4px;
  margin-bottom: 8px;
}

.shift-title.morning {
  background: #ecf5ff;
  color: #409eff;
}

.shift-title.afternoon {
  background: #f0f9eb;
  color: #67c23a;
}

.shift-title.night {
  background: #fdf6ec;
  color: #e6a23c;
}

.shift-title.rest {
  background: #f4f4f5;
  color: #909399;
}

.nurse-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.nurse-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  border-radius: 4px;
  border: 1px solid;
  font-size: 14px;
}

.nurse-item.morning {
  background: #ecf5ff;
  border-color: #a0cfff;
  color: #409eff;
}

.nurse-item.afternoon {
  background: #f0f9eb;
  border-color: #b3e19d;
  color: #67c23a;
}

.nurse-item.night {
  background: #fdf6ec;
  border-color: #f5dab1;
  color: #e6a23c;
}

.nurse-item.rest {
  background: #f4f4f5;
  border-color: #d3d4d6;
  color: #909399;
}

.nurse-name {
  font-weight: 500;
}

.empty-shift {
  color: #c0c4cc;
  font-size: 13px;
  padding: 6px 0;
}

.generate-tips {
  margin-top: 16px;
}

.generate-tips ul {
  margin: 8px 0 0 0;
  padding-left: 20px;
}

.generate-tips li {
  font-size: 12px;
  color: #909399;
  line-height: 1.8;
}

@media (max-width: 768px) {
  .header-actions {
    width: 100%;
    display: flex;
    flex-direction: column;
    gap: 12px;
  }

  .header-actions .el-date-picker {
    width: 100% !important;
    margin-right: 0 !important;
  }

  .legend-section {
    gap: 12px;
  }
}
</style>
