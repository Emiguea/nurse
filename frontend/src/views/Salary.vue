<template>
  <div class="salary-page">
    <div class="page-container">
      <div class="page-header">
        <h2 class="page-title">
          <el-icon><Money /></el-icon>
          薪资管理
        </h2>
        <div class="header-actions">
          <el-select v-model="filterForm.year" placeholder="选择年份" style="width: 120px; margin-right: 12px">
            <el-option
              v-for="year in yearOptions"
              :key="year"
              :label="year + '年'"
              :value="year"
            />
          </el-select>
          <el-select v-model="filterForm.month" placeholder="选择月份" style="width: 100px; margin-right: 12px">
            <el-option
              v-for="month in 12"
              :key="month"
              :label="month + '月'"
              :value="month"
            />
          </el-select>
          <el-button type="primary" @click="loadSalaryData" style="margin-right: 8px">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
          <el-button type="success" @click="handleCalculate" style="margin-right: 8px">
            <el-icon><Calculator /></el-icon>
            计算薪资
          </el-button>
          <el-button type="warning" @click="handleExport">
            <el-icon><Download /></el-icon>
            导出Excel
          </el-button>
        </div>
      </div>

      <div class="salary-info" v-if="salaryList.length > 0">
        <el-row :gutter="20">
          <el-col :xs="12" :sm="8" :md="6">
            <el-card shadow="hover">
              <div class="salary-stat">
                <el-icon :size="24" color="#409eff"><User /></el-icon>
                <div class="stat-info">
                  <div class="stat-num">{{ salaryList.length }}</div>
                  <div class="stat-text">薪资记录数</div>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :xs="12" :sm="8" :md="6">
            <el-card shadow="hover">
              <div class="salary-stat">
                <el-icon :size="24" color="#67c23a"><Money /></el-icon>
                <div class="stat-info">
                  <div class="stat-num">¥{{ formatNumber(totalBaseSalary) }}</div>
                  <div class="stat-text">基本工资总额</div>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :xs="12" :sm="8" :md="6">
            <el-card shadow="hover">
              <div class="salary-stat">
                <el-icon :size="24" color="#e6a23c"><TrendCharts /></el-icon>
                <div class="stat-info">
                  <div class="stat-num">¥{{ formatNumber(totalPerformanceSalary) }}</div>
                  <div class="stat-text">绩效工资总额</div>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :xs="12" :sm="8" :md="6">
            <el-card shadow="hover">
              <div class="salary-stat">
                <el-icon :size="24" color="#f56c6c"><Coin /></el-icon>
                <div class="stat-info">
                  <div class="stat-num">¥{{ formatNumber(totalSalary) }}</div>
                  <div class="stat-text">实发工资总额</div>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>

      <div class="page-content" v-loading="loading">
        <el-empty v-if="salaryList.length === 0" description="暂无薪资数据，请先进行薪资计算" />

        <el-table
          v-else
          :data="salaryList"
          stripe
          border
          style="width: 100%"
          :scrollbar-always-on="true"
        >
          <el-table-column prop="nurseNo" label="工号" min-width="100" fixed />
          <el-table-column prop="nurseName" label="姓名" min-width="80" fixed />
          <el-table-column prop="nurseTitle" label="职称" min-width="100">
            <template #default="scope">
              <el-tag type="success" size="small">{{ scope.row.nurseTitle }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="workYears" label="工龄" min-width="80">
            <template #default="scope">{{ scope.row.workYears }}年</template>
          </el-table-column>
          <el-table-column prop="baseSalary" label="基本工资" min-width="100">
            <template #default="scope">
              <span style="color: #409eff">¥{{ formatNumber(scope.row.baseSalary) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="performanceSalary" label="绩效工资" min-width="100">
            <template #default="scope">
              <span style="color: #67c23a">¥{{ formatNumber(scope.row.performanceSalary) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="nightShiftBonus" label="夜班补贴" min-width="100">
            <template #default="scope">
              <span style="color: #e6a23c">¥{{ formatNumber(scope.row.nightShiftBonus) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="attendanceDays" label="出勤天数" min-width="90" />
          <el-table-column prop="nightShiftCount" label="夜班次数" min-width="90">
            <template #default="scope">
              <el-tag v-if="scope.row.nightShiftCount > 0" type="warning" size="small">
                {{ scope.row.nightShiftCount }}次
              </el-tag>
              <span v-else>0次</span>
            </template>
          </el-table-column>
          <el-table-column prop="totalSalary" label="实发工资" min-width="110">
            <template #default="scope">
              <span style="font-weight: 600; color: #f56c6c">¥{{ formatNumber(scope.row.totalSalary) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="statusText" label="发放状态" min-width="80">
            <template #default="scope">
              <el-tag :type="scope.row.status === 1 ? 'success' : 'info'" size="small">
                {{ scope.row.statusText }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" min-width="100" fixed="right">
            <template #default="scope">
              <el-button
                v-if="scope.row.status === 0"
                type="success"
                link
                size="small"
                @click="handleConfirm(scope.row)"
              >
                确认发放
              </el-button>
              <span v-else style="color: #909399">已发放</span>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import { getSalaryList, calculateSalary, updateSalaryStatus, exportSalary } from '@/api/salary'

const loading = ref(false)
const salaryList = ref([])

const currentYear = dayjs().year()
const currentMonth = dayjs().month() + 1

const filterForm = reactive({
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

const totalBaseSalary = computed(() => {
  return salaryList.value.reduce((sum, item) => sum + (item.baseSalary || 0), 0)
})

const totalPerformanceSalary = computed(() => {
  return salaryList.value.reduce((sum, item) => sum + (item.performanceSalary || 0), 0)
})

const totalSalary = computed(() => {
  return salaryList.value.reduce((sum, item) => sum + (item.totalSalary || 0), 0)
})

const formatNumber = (num) => {
  if (num === null || num === undefined) return '0.00'
  return Number(num).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

const loadSalaryData = async () => {
  loading.value = true
  try {
    const res = await getSalaryList({
      year: filterForm.year,
      month: filterForm.month
    })
    salaryList.value = res.data || []
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handleCalculate = async () => {
  try {
    await ElMessageBox.confirm(
      `确定要计算 ${filterForm.year} 年 ${filterForm.month} 月的薪资吗？这将覆盖该月份已有的薪资数据。`,
      '提示',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )

    loading.value = true
    await calculateSalary({
      year: filterForm.year,
      month: filterForm.month
    })

    ElMessage.success('薪资计算完成')
    loadSalaryData()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e.message || '计算失败')
    }
  } finally {
    loading.value = false
  }
}

const handleConfirm = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要将 ${row.nurseName} 的薪资标记为已发放吗？`,
      '提示',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )

    await updateSalaryStatus(row.id, 1)
    ElMessage.success('已确认发放')
    loadSalaryData()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e.message || '操作失败')
    }
  }
}

const handleExport = () => {
  if (salaryList.value.length === 0) {
    ElMessage.warning('该月份暂无薪资数据，请先进行薪资计算')
    return
  }
  exportSalary(filterForm.year, filterForm.month)
  ElMessage.success('正在导出...')
}

onMounted(() => {
  loadSalaryData()
})
</script>

<style scoped>
.salary-info {
  margin-bottom: 20px;
}

.salary-stat {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-info {
  flex: 1;
}

.stat-num {
  font-size: 18px;
  font-weight: 700;
  color: #303133;
}

.stat-text {
  font-size: 13px;
  color: #909399;
  margin-top: 4px;
}

@media (max-width: 768px) {
  .header-actions {
    width: 100%;
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
  }

  .header-actions .el-select {
    flex: 1;
    min-width: 80px;
    margin-right: 0 !important;
  }

  .salary-stat {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }

  .stat-num {
    font-size: 14px;
  }
}
</style>
