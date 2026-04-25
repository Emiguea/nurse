<template>
  <div class="dashboard-page">
    <div class="page-container">
      <div class="page-header">
        <h2 class="page-title">
          <el-icon><DataBoard /></el-icon>
          仪表盘
        </h2>
      </div>

      <el-row :gutter="20" class="stats-row">
        <el-col :xs="12" :sm="6" :md="6">
          <div class="stat-card" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);">
            <el-icon :size="32"><User /></el-icon>
            <div class="stat-value">{{ stats.nurseCount }}</div>
            <div class="stat-label">在职护士</div>
          </div>
        </el-col>
        <el-col :xs="12" :sm="6" :md="6">
          <div class="stat-card" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);">
            <el-icon :size="32"><Calendar /></el-icon>
            <div class="stat-value">{{ stats.onDutyToday }}</div>
            <div class="stat-label">今日在岗</div>
          </div>
        </el-col>
        <el-col :xs="12" :sm="6" :md="6">
          <div class="stat-card" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);">
            <el-icon :size="32"><Clock /></el-icon>
            <div class="stat-value">{{ stats.nightShiftToday }}</div>
            <div class="stat-label">今日夜班</div>
          </div>
        </el-col>
        <el-col :xs="12" :sm="6" :md="6">
          <div class="stat-card" style="background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);">
            <el-icon :size="32"><Money /></el-icon>
            <div class="stat-value">{{ stats.totalSalary }}</div>
            <div class="stat-label">本月薪资总额</div>
          </div>
        </el-col>
      </el-row>

      <el-row :gutter="20" class="content-row">
        <el-col :xs="24" :sm="24" :md="12">
          <div class="card-box">
            <div class="card-header">
              <h3>快捷操作</h3>
            </div>
            <el-row :gutter="10">
              <el-col :span="8">
                <el-button type="primary" plain @click="$router.push('/schedule')" class="action-btn">
                  <el-icon><Calendar /></el-icon>
                  <span>排班管理</span>
                </el-button>
              </el-col>
              <el-col :span="8">
                <el-button type="success" plain @click="$router.push('/salary')" class="action-btn">
                  <el-icon><Money /></el-icon>
                  <span>薪资管理</span>
                </el-button>
              </el-col>
              <el-col :span="8">
                <el-button type="warning" plain @click="$router.push('/nurse')" class="action-btn">
                  <el-icon><User /></el-icon>
                  <span>护士管理</span>
                </el-button>
              </el-col>
            </el-row>
          </div>
        </el-col>

        <el-col :xs="24" :sm="24" :md="12">
          <div class="card-box">
            <div class="card-header">
              <h3>系统说明</h3>
            </div>
            <el-descriptions :column="1" border size="small">
              <el-descriptions-item label="排班算法">
                智能推荐算法，融合职称等级、工作年限，确保每日最低2人在岗，夜班后强制调休
              </el-descriptions-item>
              <el-descriptions-item label="薪资计算">
                按职级系数、工龄奖金、出勤比例、夜班补贴综合核算绩效工资
              </el-descriptions-item>
              <el-descriptions-item label="Excel导出">
                支持一键导出薪资表，便于财务部门统一下发
              </el-descriptions-item>
            </el-descriptions>
          </div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getNurseList } from '@/api/nurse'

const stats = reactive({
  nurseCount: 0,
  onDutyToday: 0,
  nightShiftToday: 0,
  totalSalary: '0'
})

const loadData = async () => {
  try {
    const res = await getNurseList()
    stats.nurseCount = res.data?.length || 0
  } catch (e) {
    console.error(e)
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.stats-row {
  margin-bottom: 24px;
}

.content-row {
  margin-bottom: 24px;
}

.card-box {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.card-header {
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #eee;
}

.card-header h3 {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.action-btn {
  width: 100%;
  height: 80px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  font-size: 14px;
}

.action-btn .el-icon {
  font-size: 28px;
}

@media (max-width: 768px) {
  .action-btn {
    height: 60px;
  }

  .action-btn .el-icon {
    font-size: 20px;
  }
}
</style>
