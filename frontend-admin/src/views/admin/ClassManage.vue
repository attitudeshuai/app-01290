<template>
  <div class="page-container">
    <div class="card">
      <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px;">
        <h3 class="page-title">班级管理</h3>
        <el-button type="primary" @click="handleAdd">新增班级</el-button>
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
      
      <el-table :data="classes" v-loading="loading" stripe>
        <el-table-column prop="className" label="班级名称" />
        <el-table-column prop="classCode" label="班级编码" width="150" />
        <el-table-column prop="deptName" label="所属院系" width="150" />
        <el-table-column prop="grade" label="年级" width="100" />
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
      :title="form.id ? '编辑班级' : '新增班级'"
      width="500px"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="班级名称" prop="className">
          <el-input v-model="form.className" placeholder="请输入班级名称" />
        </el-form-item>
        <el-form-item label="班级编码" prop="classCode">
          <el-input v-model="form.classCode" placeholder="请输入班级编码" />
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
        <el-form-item label="年级" prop="grade">
          <el-input v-model="form.grade" placeholder="如：2021" />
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
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getDepartments } from '@/api/common'
import { getClassList, addClass, updateClass, deleteClass } from '@/api/admin'

const loading = ref(false)
const classes = ref([])
const departments = ref([])
const dialogVisible = ref(false)
const submitting = ref(false)
const formRef = ref(null)

const query = ref({
  deptId: null
})

const form = ref({
  id: null,
  className: '',
  classCode: '',
  deptId: null,
  grade: ''
})

const rules = {
  className: [{ required: true, message: '请输入班级名称', trigger: 'blur' }],
  classCode: [{ required: true, message: '请输入班级编码', trigger: 'blur' }],
  deptId: [{ required: true, message: '请选择院系', trigger: 'change' }],
  grade: [{ required: true, message: '请输入年级', trigger: 'blur' }]
}

onMounted(async () => {
  const res = await getDepartments()
  departments.value = res.data
  loadData()
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await getClassList(query.value.deptId)
    // 添加院系名称
    classes.value = res.data.map(item => ({
      ...item,
      deptName: departments.value.find(d => d.id === item.deptId)?.deptName || '-'
    }))
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  form.value = { id: null, className: '', classCode: '', deptId: null, grade: '' }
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
      await updateClass(form.value.id, form.value)
      ElMessage.success('更新成功')
    } else {
      await addClass(form.value)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该班级吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    await deleteClass(row.id)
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
