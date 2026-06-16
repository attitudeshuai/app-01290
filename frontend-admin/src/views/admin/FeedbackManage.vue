<template>
  <div class="page-container">
    <div class="search-bar">
      <el-select v-model="query.status" placeholder="处理状态" clearable style="width: 150px">
        <el-option label="待处理" :value="0" />
        <el-option label="已处理" :value="1" />
      </el-select>
      <el-button type="primary" @click="loadData">查询</el-button>
    </div>

    <div class="card">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="title" label="标题" min-width="150" show-overflow-tooltip />
        <el-table-column label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.feedbackType === 1 ? 'warning' : 'info'">
              {{ row.feedbackType === 1 ? '教学问题' : '系统优化' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="supervisorName" label="提交人" width="100" />
        <el-table-column prop="courseName" label="相关课程" width="120" />
        <el-table-column prop="teacherName" label="相关教师" width="100" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '已处理' : '待处理' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="提交时间" width="170" />
        <el-table-column label="操作" fixed="right" width="150">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">查看</el-button>
            <el-button v-if="row.status === 0" type="success" link @click="handleReply(row)">回复</el-button>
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

    <!-- 查看弹窗 -->
    <el-dialog v-model="viewDialogVisible" title="反馈详情" width="600px">
      <el-descriptions :column="1" border v-if="currentFeedback">
        <el-descriptions-item label="标题">{{ currentFeedback.title }}</el-descriptions-item>
        <el-descriptions-item label="类型">
          {{ currentFeedback.feedbackType === 1 ? '教学问题' : '系统优化' }}
        </el-descriptions-item>
        <el-descriptions-item label="提交人">{{ currentFeedback.supervisorName }}</el-descriptions-item>
        <el-descriptions-item label="相关课程">{{ currentFeedback.courseName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="相关教师">{{ currentFeedback.teacherName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="反馈内容">{{ currentFeedback.content }}</el-descriptions-item>
        <el-descriptions-item label="改进建议">{{ currentFeedback.suggestion || '-' }}</el-descriptions-item>
        <el-descriptions-item label="提交时间">{{ currentFeedback.createTime }}</el-descriptions-item>
        <el-descriptions-item label="处理状态">
          <el-tag :type="currentFeedback.status === 1 ? 'success' : 'danger'">
            {{ currentFeedback.status === 1 ? '已处理' : '待处理' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item v-if="currentFeedback.replyContent" label="管理员回复">
          {{ currentFeedback.replyContent }}
        </el-descriptions-item>
        <el-descriptions-item v-if="currentFeedback.replyTime" label="回复时间">
          {{ currentFeedback.replyTime }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 回复弹窗 -->
    <el-dialog v-model="replyDialogVisible" title="回复反馈" width="500px">
      <div style="margin-bottom: 16px; padding: 12px; background: #f5f7fa; border-radius: 4px">
        <strong>反馈标题：</strong>{{ currentFeedback?.title }}
      </div>
      <el-input v-model="replyContent" type="textarea" :rows="4" placeholder="请输入回复内容" />
      <template #footer>
        <el-button @click="replyDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReply" :loading="submitting">回复</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getFeedbackList, replyFeedback } from '@/api/admin'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const viewDialogVisible = ref(false)
const replyDialogVisible = ref(false)
const currentFeedback = ref(null)
const replyContent = ref('')
const submitting = ref(false)

const query = ref({ pageNum: 1, pageSize: 10, status: null })

onMounted(() => loadData())

const loadData = async () => {
  loading.value = true
  try {
    const res = await getFeedbackList(query.value)
    tableData.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const handleView = (row) => {
  currentFeedback.value = row
  viewDialogVisible.value = true
}

const handleReply = (row) => {
  currentFeedback.value = row
  replyContent.value = ''
  replyDialogVisible.value = true
}

const submitReply = async () => {
  if (!replyContent.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  submitting.value = true
  try {
    await replyFeedback(currentFeedback.value.id, replyContent.value)
    ElMessage.success('回复成功')
    replyDialogVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}
</script>
