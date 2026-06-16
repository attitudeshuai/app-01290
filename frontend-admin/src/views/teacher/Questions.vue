<template>
  <div class="page-container">
    <div class="card">
      <el-empty v-if="questions.length === 0" description="暂无学生提问" />
      
      <div v-else class="question-list">
        <div v-for="q in questions" :key="q.id" class="question-item">
          <div class="question-header">
            <span class="student-name">{{ q.userName }}</span>
            <el-tag v-if="q.noteTitle" size="small" type="info">{{ q.noteTitle }}</el-tag>
            <span class="question-time">{{ q.createTime }}</span>
          </div>
          <div class="question-content">{{ q.content }}</div>
          <div class="question-actions">
            <el-button type="primary" size="small" @click="handleReply(q)">回复</el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- 回复弹窗 -->
    <el-dialog v-model="dialogVisible" title="回复提问" width="500px">
      <div style="margin-bottom: 16px; padding: 12px; background: #f5f7fa; border-radius: 4px">
        <strong>学生提问：</strong>{{ currentQuestion?.content }}
      </div>
      <el-input v-model="replyContent" type="textarea" :rows="4" placeholder="请输入回复内容" />
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReply" :loading="submitting">回复</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getQuestions, replyQuestion } from '@/api/teacher'

const questions = ref([])
const dialogVisible = ref(false)
const currentQuestion = ref(null)
const replyContent = ref('')
const submitting = ref(false)

const loadQuestions = async () => {
  const res = await getQuestions()
  questions.value = res.data
}

onMounted(loadQuestions)

const handleReply = (q) => {
  currentQuestion.value = q
  replyContent.value = ''
  dialogVisible.value = true
}

const submitReply = async () => {
  if (!replyContent.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  submitting.value = true
  try {
    await replyQuestion(currentQuestion.value.id, replyContent.value)
    ElMessage.success('回复成功')
    dialogVisible.value = false
    // 从列表中移除已回复的问题
    questions.value = questions.value.filter(q => q.id !== currentQuestion.value.id)
  } finally {
    submitting.value = false
  }
}
</script>

<style lang="scss" scoped>
.question-list {
  .question-item {
    padding: 16px;
    border-bottom: 1px solid #ebeef5;
    
    &:last-child {
      border-bottom: none;
    }
  }
  
  .question-header {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 8px;
    
    .student-name {
      font-weight: 600;
      color: #303133;
    }
    
    .question-time {
      color: #909399;
      font-size: 12px;
      margin-left: auto;
    }
  }
  
  .question-content {
    color: #606266;
    line-height: 1.6;
    margin-bottom: 12px;
  }
}
</style>
