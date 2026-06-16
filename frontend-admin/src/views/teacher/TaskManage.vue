<template>
  <div class="page-container">
    <div class="search-bar">
      <el-select v-model="query.courseId" placeholder="选择课程" clearable style="width: 180px">
        <el-option v-for="c in courses" :key="c.id" :label="c.courseName" :value="c.id" />
      </el-select>
      <el-select v-model="query.status" placeholder="任务状态" clearable style="width: 120px">
        <el-option label="进行中" :value="1" />
        <el-option label="已结束" :value="2" />
      </el-select>
      <el-button type="primary" @click="loadData">搜索</el-button>
      <el-button v-if="features?.module_task" type="success" @click="handleAdd">创建任务</el-button>
    </div>

    <div class="card">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="taskName" label="任务名称" min-width="200" />
        <el-table-column prop="courseName" label="课程" width="150" />
        <el-table-column prop="className" label="目标班级" width="150" />
        <el-table-column label="任务类型" width="100">
          <template #default="{ row }">
            {{ row.taskType === 1 ? '笔记提交' : '笔记互评' }}
          </template>
        </el-table-column>
        <el-table-column label="完成情况" width="120">
          <template #default="{ row }">
            {{ row.submitCount || 0 }} / {{ row.totalCount || 0 }}
          </template>
        </el-table-column>
        <el-table-column prop="deadline" label="截止时间" width="170" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '进行中' : '已结束' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="180">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleViewSubmits(row)">查看提交</el-button>
            <el-button v-if="row.status === 1" type="warning" link @click="handleClose(row)">关闭</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="query.pageNum"
          v-model:page-size="query.pageSize"
          :total="total"
          layout="total, sizes, prev, pager, next"
          @change="loadData"
        />
      </div>
    </div>

    <!-- 创建任务弹窗 -->
    <el-dialog v-model="dialogVisible" title="创建任务" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="任务名称" prop="taskName">
          <el-input v-model="form.taskName" />
        </el-form-item>
        <el-form-item label="任务描述">
          <el-input v-model="form.taskDesc" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="关联课程">
          <el-select v-model="form.courseId" placeholder="选择课程">
            <el-option v-for="c in courses" :key="c.id" :label="c.courseName" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="目标班级" prop="classId">
          <el-select v-model="form.classId" placeholder="选择班级">
            <el-option v-for="c in classes" :key="c.id" :label="c.className" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="任务类型">
          <el-radio-group v-model="form.taskType">
            <el-radio :label="1">笔记提交</el-radio>
            <el-radio :label="2">笔记互评</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="截止时间">
          <el-date-picker v-model="form.deadline" type="datetime" placeholder="选择截止时间" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 查看提交弹窗 -->
    <el-dialog v-model="submitDialogVisible" title="提交情况" width="700px">
      <el-table :data="submits" size="small">
        <el-table-column prop="userName" label="学生" width="100" />
        <el-table-column prop="noteTitle" label="关联笔记" />
        <el-table-column prop="submitTime" label="提交时间" width="170" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, inject } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getTaskList, createTask, deleteTask, closeTask, getTaskSubmits, getMyCourses } from '@/api/teacher'
import { getAllClasses } from '@/api/common'

// 从父组件注入功能开关
const features = inject('features', ref({ module_task: true, module_note_review: true }))

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const courses = ref([])
const classes = ref([])
const dialogVisible = ref(false)
const submitDialogVisible = ref(false)
const submits = ref([])
const formRef = ref(null)

const query = ref({ pageNum: 1, pageSize: 10, courseId: null, status: null })
const form = ref({ taskName: '', taskDesc: '', courseId: null, classId: null, taskType: 1, deadline: null })

const rules = {
  taskName: [{ required: true, message: '请输入任务名称', trigger: 'blur' }],
  classId: [{ required: true, message: '请选择目标班级', trigger: 'change' }]
}

onMounted(async () => {
  const [coursesRes, classesRes] = await Promise.all([getMyCourses(), getAllClasses()])
  courses.value = coursesRes.data
  classes.value = classesRes.data
  loadData()
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await getTaskList(query.value)
    tableData.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  form.value = { taskName: '', taskDesc: '', courseId: null, classId: null, taskType: 1, deadline: null }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  // 格式化日期
  const data = { ...form.value }
  if (data.deadline) {
    const d = new Date(data.deadline)
    data.deadline = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}:${String(d.getSeconds()).padStart(2, '0')}`
  }
  
  await createTask(data)
  ElMessage.success('创建成功')
  dialogVisible.value = false
  loadData()
}

const handleViewSubmits = async (row) => {
  const res = await getTaskSubmits(row.id, { pageNum: 1, pageSize: 100 })
  submits.value = res.data.records
  submitDialogVisible.value = true
}

const handleClose = (row) => {
  ElMessageBox.confirm('确定关闭该任务吗？', '提示', { type: 'warning' }).then(async () => {
    await closeTask(row.id)
    ElMessage.success('任务已关闭')
    loadData()
  }).catch(() => {})
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定删除该任务吗？', '提示', { type: 'warning' }).then(async () => {
    await deleteTask(row.id)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}
</script>
