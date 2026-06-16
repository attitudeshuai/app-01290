<template>
  <div class="page-container">
    <div class="card">
      <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px;">
        <h3 class="page-title">院系管理</h3>
        <el-button type="primary" @click="handleAdd">新增院系</el-button>
      </div>
      
      <el-table :data="departments" v-loading="loading" stripe>
        <el-table-column prop="deptName" label="院系名称" />
        <el-table-column prop="deptCode" label="院系编码" width="150" />
        <el-table-column prop="sortOrder" label="排序" width="100" />
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 新增/编辑对话框 -->
    <el-dialog 
      v-model="dialogVisible" 
      :title="form.id ? '编辑院系' : '新增院系'"
      width="500px"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="院系名称" prop="deptName">
          <el-input v-model="form.deptName" placeholder="请输入院系名称" />
        </el-form-item>
        <el-form-item label="院系编码" prop="deptCode">
          <el-input v-model="form.deptCode" placeholder="请输入院系编码" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getDepartmentList, addDepartment, updateDepartment, deleteDepartment } from '@/api/admin'

const loading = ref(false)
const departments = ref([])
const dialogVisible = ref(false)
const submitting = ref(false)
const formRef = ref(null)

const form = ref({
  id: null,
  deptName: '',
  deptCode: '',
  sortOrder: 0
})

const rules = {
  deptName: [{ required: true, message: '请输入院系名称', trigger: 'blur' }],
  deptCode: [{ required: true, message: '请输入院系编码', trigger: 'blur' }]
}

onMounted(() => {
  loadData()
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await getDepartmentList()
    departments.value = res.data
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  form.value = { id: null, deptName: '', deptCode: '', sortOrder: 0 }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  form.value = { ...row }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  submitting.value = true
  try {
    if (form.value.id) {
      await updateDepartment(form.value.id, form.value)
      ElMessage.success('更新成功')
    } else {
      await addDepartment(form.value)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该院系吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    await deleteDepartment(row.id)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}
</script>

<style lang="scss" scoped>
.page-title {
  margin: 0;
}
</style>
