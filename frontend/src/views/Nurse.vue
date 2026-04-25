<template>
  <div class="nurse-page">
    <div class="page-container">
      <div class="page-header">
        <h2 class="page-title">
          <el-icon><User /></el-icon>
          护士管理
        </h2>
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          新增护士
        </el-button>
      </div>

      <div class="page-content">
        <el-table :data="nurseList" v-loading="loading" stripe border style="width: 100%">
          <el-table-column prop="nurseNo" label="工号" min-width="100" />
          <el-table-column prop="name" label="姓名" min-width="80" />
          <el-table-column prop="gender" label="性别" min-width="60">
            <template #default="scope">
              <el-tag :type="scope.row.gender === 1 ? 'danger' : 'primary'" size="small">
                {{ scope.row.gender === 1 ? '女' : '男' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="phone" label="联系电话" min-width="120" />
          <el-table-column prop="title" label="职称" min-width="100">
            <template #default="scope">
              <el-tag type="success" size="small">{{ scope.row.title }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="workYears" label="工作年限" min-width="80">
            <template #default="scope">{{ scope.row.workYears }}年</template>
          </el-table-column>
          <el-table-column prop="baseSalary" label="基本工资" min-width="100">
            <template #default="scope">¥{{ scope.row.baseSalary }}</template>
          </el-table-column>
          <el-table-column prop="status" label="状态" min-width="70">
            <template #default="scope">
              <el-tag :type="scope.row.status === 1 ? 'success' : 'info'" size="small">
                {{ scope.row.status === 1 ? '在职' : '离职' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" min-width="150" fixed="right">
            <template #default="scope">
              <el-button type="primary" link size="small" @click="handleEdit(scope.row)">
                编辑
              </el-button>
              <el-button type="danger" link size="small" @click="handleDelete(scope.row)">
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑护士' : '新增护士'"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="工号" prop="nurseNo">
          <el-input v-model="form.nurseNo" placeholder="请输入工号" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="form.gender">
            <el-radio :value="0">男</el-radio>
            <el-radio :value="1">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="职称" prop="title">
          <el-select v-model="form.title" placeholder="请选择职称" style="width: 100%">
            <el-option label="护士" value="护士" />
            <el-option label="护师" value="护师" />
            <el-option label="主管护师" value="主管护师" />
            <el-option label="副主任护师" value="副主任护师" />
            <el-option label="主任护师" value="主任护师" />
          </el-select>
        </el-form-item>
        <el-form-item label="工作年限" prop="workYears">
          <el-input-number v-model="form.workYears" :min="0" :max="50" style="width: 100%" />
        </el-form-item>
        <el-form-item label="基本工资" prop="baseSalary">
          <el-input-number v-model="form.baseSalary" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getNurseList, createNurse, updateNurse, deleteNurse } from '@/api/nurse'

const loading = ref(false)
const nurseList = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

const form = reactive({
  id: null,
  nurseNo: '',
  name: '',
  gender: 1,
  phone: '',
  title: '护士',
  workYears: 0,
  baseSalary: 0
})

const rules = {
  nurseNo: [{ required: true, message: '请输入工号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  title: [{ required: true, message: '请选择职称', trigger: 'change' }]
}

const resetForm = () => {
  form.id = null
  form.nurseNo = ''
  form.name = ''
  form.gender = 1
  form.phone = ''
  form.title = '护士'
  form.workYears = 0
  form.baseSalary = 0
}

const loadNurseList = async () => {
  loading.value = true
  try {
    const res = await getNurseList()
    nurseList.value = res.data || []
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  resetForm()
  isEdit.value = false
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, {
    id: row.id,
    nurseNo: row.nurseNo,
    name: row.name,
    gender: row.gender,
    phone: row.phone || '',
    title: row.title,
    workYears: row.workYears,
    baseSalary: row.baseSalary
  })
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该护士信息吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteNurse(row.id)
    ElMessage.success('删除成功')
    loadNurseList()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e.message || '删除失败')
    }
  }
}

const handleSubmit = async () => {
  await formRef.value.validate()
  try {
    if (isEdit.value) {
      await updateNurse(form.id, form)
      ElMessage.success('修改成功')
    } else {
      await createNurse(form)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadNurseList()
  } catch (e) {
    ElMessage.error(e.message || '操作失败')
  }
}

onMounted(() => {
  loadNurseList()
})
</script>

<style scoped>
</style>
