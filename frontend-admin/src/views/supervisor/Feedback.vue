<template>
  <div class="page-container">
    <div class="search-bar">
      <el-button type="success" @click="handleAdd">提交反馈</el-button>
    </div>

    <div class="card">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="title" label="标题" min-width="200" />
        <el-table-column label="类型" width="100">
          <template #default="{ row }">
            {{ row.feedbackType === 1 ? '教学问题' : '系统优化' }}
          </template>
        </el-table-column>
        <el-table-column prop="courseName" label="相关课程" width="150" />
        <el-table-column prop="teacherName" label="相关教师" width="100" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'warning' : 'success'">
              {{ row.status === 0 ? '待处理' : '已处理' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="提交时间" width="170" />
        <el-table-column label="操作" fixed="right" width="100">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :total="total"
          layout="total, prev, pager, next"
          @change="loadData"
        />
      </div>
    </div>

    <!-- 提交反馈弹窗 -->
    <el-dialog v-model="dialogVisible" title="提交反馈" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="类型" prop="feedbackType">
          <el-radio-group v-model="form.feedbackType">
            <el-radio :label="1">教学问题</el-radio>
            <el-radio :label="2">系统优化</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="4" />
        </el-form-item>
        <el-form-item v-if="form.feedbackType === 1" label="相关课程">
          <el-select v-model="form.relatedCourseId" placeholder="选择课程" clearable>
            <el-option v-for="c in courses" :key="c.id" :label="c.courseName" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="建议">
          <el-input v-model="form.suggestion" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">提交</el-button>
      </template>
    </el-dialog>

    <!-- 查看详情弹窗 -->
    <el-dialog v-model="viewDialogVisible" title="反馈详情" width="500px">
      <div v-if="currentFeedback">
        <p><strong>标题：</strong>{{ currentFeedback.title }}</p>
        <p><strong>类型：</strong>{{ currentFeedback.feedbackType === 1 ? '教学问题' : '系统优化' }}</p>
        <p><strong>内容：</strong>{{ currentFeedback.content }}</p>
        <p><strong>建议：</strong>{{ currentFeedback.suggestion || '-' }}</p>
        <div v-if="currentFeedback.replyContent" style="margin-top: 16px; padding: 12px; background: #f0f9eb; border-radius: 4px">
          <strong>管理员回复：</strong>{{ currentFeedback.replyContent }}
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getMyFeedbacks, submitFeedback, getCourses } from '@/api/supervisor'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const courses = ref([])
const dialogVisible = ref(false)
const viewDialogVisible = ref(false)
const currentFeedback = ref(null)
const formRef = ref(null)

const form = ref({ feedbackType: 1, title: '', content: '', relatedCourseId: null, suggestion: '' })
const rules = {
  feedbackType: [{ required: true, message: '请选择类型', trigger: 'change' }],
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }]
}

onMounted(async () => {
  const courseRes = await getCourses()
  courses.value = courseRes.data
  loadData()
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await getMyFeedbacks({ pageNum: pageNum.value, pageSize: pageSize.value })
    tableData.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  form.value = { feedbackType: 1, title: '', content: '', relatedCourseId: null, suggestion: '' }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  await submitFeedback(form.value)
  ElMessage.success('提交成功')
  dialogVisible.value = false
  loadData()
}

const handleView = (row) => {
  currentFeedback.value = row
  viewDialogVisible.value = true
}
</script>
