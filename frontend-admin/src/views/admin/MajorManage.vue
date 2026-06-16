<template>
  <div class="page-container">
    <div class="card">
      <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px;">
        <h3 class="page-title">专业管理</h3>
        <el-button type="primary" @click="handleAdd">新增专业</el-button>
      </div>
      
      <div class="search-bar">
        <el-select v-model="query.deptId" placeholder="选择院系" clearable style="width: 200px">
          <el-option 
            v-for="dept in departments" 
            :key="dept.id" 
            :label="dept.deptName" 
            :value="dept.id" 
          />
        </el-select>
        <el-button type="primary" @click="loadData">搜索</el-button>
      </div>
      
      <el-table :data="majors" v-loading="loading" stripe>
        <el-table-column prop="majorName" label="专业名称" />
        <el-table-column prop="majorCode" label="专业编码" width="150" />
        <el-table-column prop="deptName" label="所属院系" width="150" />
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
      :title="form.id ? '编辑专业' : '新增专业'"
      width="500px"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="专业名称" prop="majorName">
          <el-input v-model="form.majorName" placeholder="请输入专业名称" />
        </el-form-item>
        <el-form-item label="专业编码" prop="majorCode">
          <el-input v-model="form.majorCode" placeholder="请输入专业编码" />
        </el-form-item>
        <el-form-item label="所属院系" prop="deptId">
          <el-select v-model="form.deptId" placeholder="选择院系" style="width: 100%">
            <el-option 
              v-for="dept in departments" 
              :key="dept.id" 
              :label="dept.deptName" 
              :value="dept.id" 
            />
          </el-select>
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
import { getDepartments } from '@/api/common'
import { getMajorList, addMajor, updateMajor, deleteMajor } from '@/api/admin'

const loading = ref(false)
const majors = ref([])
const departments = ref([])
const dialogVisible = ref(false)
const submitting = ref(false)
const formRef = ref(null)

const query = ref({
  deptId: null
})

const form = ref({
  id: null,
  majorName: '',
  majorCode: '',
  deptId: null,
  sortOrder: 0
})

const rules = {
  majorName: [{ required: true, message: '请输入专业名称', trigger: 'blur' }],
  majorCode: [{ required: true, message: '请输入专业编码', trigger: 'blur' }],
  deptId: [{ required: true, message: '请选择院系', trigger: 'change' }]
}

onMounted(async () => {
  const res = await getDepartments()
  departments.value = res.data
  loadData()
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await getMajorList(query.value.deptId)
    majors.value = res.data
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  form.value = { id: null, majorName: '', majorCode: '', deptId: null, sortOrder: 0 }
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
      await updateMajor(form.value.id, form.value)
      ElMessage.success('更新成功')
    } else {
      await addMajor(form.value)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该专业吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    await deleteMajor(row.id)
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
