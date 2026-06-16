<template>
  <div class="page-container">
    <div class="card">
      <el-empty v-if="tasks.length === 0" description="暂无任务" />
      
      <el-table v-else :data="tasks" v-loading="loading" stripe>
        <el-table-column prop="taskName" label="任务名称" min-width="200" />
        <el-table-column prop="courseName" label="课程" width="150" />
        <el-table-column label="任务类型" width="100">
          <template #default="{ row }">
            {{ row.taskType === 1 ? '笔记提交' : '笔记互评' }}
          </template>
        </el-table-column>
        <el-table-column prop="deadline" label="截止时间" width="170" />
        <el-table-column label="完成状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.submitCount > 0 ? 'success' : 'warning'">
              {{ row.submitCount > 0 ? '已完成' : '未完成' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="120">
          <template #default="{ row }">
            <el-button 
              v-if="row.submitCount === 0 && features?.module_task" 
              type="primary" 
              link 
              @click="handleSubmit(row)"
            >
              提交
            </el-button>
            <span v-else-if="row.submitCount > 0" style="color: #67c23a">已提交</span>
            <span v-else style="color: #909399">-</span>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container" v-if="total > 0">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :total="total"
          layout="total, prev, pager, next"
          @change="loadData"
        />
      </div>
    </div>

    <!-- 提交任务弹窗 -->
    <el-dialog v-model="dialogVisible" title="提交任务" width="500px">
      <el-form label-width="80px">
        <el-form-item label="任务名称">
          <span>{{ currentTask?.taskName }}</span>
        </el-form-item>
        <el-form-item label="关联笔记">
          <el-select v-model="submitForm.noteId" placeholder="选择要提交的笔记" style="width: 100%">
            <el-option v-for="n in myNotes" :key="n.id" :label="n.title" :value="n.id" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="currentTask?.taskType === 2" label="互评内容">
          <el-input v-model="submitForm.content" type="textarea" :rows="4" placeholder="请输入互评内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmSubmit">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, inject } from 'vue'
import { ElMessage } from 'element-plus'
import { getMyTasks, submitTask, getMyNotes } from '@/api/student'

// 从父组件注入功能开关
const features = inject('features', ref({ module_task: true, module_note_review: true }))

const loading = ref(false)
const tasks = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const dialogVisible = ref(false)
const currentTask = ref(null)
const myNotes = ref([])

const submitForm = ref({ noteId: null, content: '' })

onMounted(async () => {
  loadData()
  // 获取我的笔记列表
  const res = await getMyNotes({ pageNum: 1, pageSize: 100 })
  myNotes.value = res.data.records
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await getMyTasks({ pageNum: pageNum.value, pageSize: pageSize.value })
    tasks.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const handleSubmit = (row) => {
  currentTask.value = row
  submitForm.value = { noteId: null, content: '' }
  dialogVisible.value = true
}

const confirmSubmit = async () => {
  if (!submitForm.value.noteId) {
    ElMessage.warning('请选择要提交的笔记')
    return
  }
  await submitTask(currentTask.value.id, submitForm.value)
  ElMessage.success('提交成功')
  dialogVisible.value = false
  loadData()
}
</script>
