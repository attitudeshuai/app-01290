<template>
  <div class="page-container">
    <div class="card" v-loading="loading">
      <template v-if="note">
        <div class="note-header">
          <h2>{{ note.title }}</h2>
          <div class="note-info">
            <span>{{ note.authorName }}</span>
            <span>{{ note.courseName }}</span>
            <span>{{ note.createTime }}</span>
          </div>
        </div>

        <div class="note-body">
          <div class="rich-content" style="white-space: pre-wrap">{{ note.content }}</div>
          
          <div v-if="note.keyPoints" class="key-points">
            <strong>📌 重难点：</strong>
            <p>{{ note.keyPoints }}</p>
          </div>

          <div v-if="note.attachmentUrl" class="attachment-section">
            <strong>📎 附件：</strong>
            <a href="javascript:void(0)" @click="downloadAttachment" class="attachment-link">
              点击下载附件
            </a>
          </div>
        </div>

        <div class="note-actions">
          <el-button :type="isLiked ? 'danger' : 'default'" @click="handleLike">
            <el-icon><Star /></el-icon> {{ note.likeCount }} 点赞
          </el-button>
          <el-button :type="isCollected ? 'warning' : 'default'" @click="handleCollect">
            <el-icon><Collection /></el-icon> 收藏
          </el-button>
          <span class="view-count"><el-icon><View /></el-icon> {{ note.viewCount }} 浏览</span>
        </div>

        <!-- 评论区 -->
        <div class="comment-section">
          <h3>💬 评论与提问 ({{ comments.length }})</h3>
          
          <div class="comment-input">
            <el-input v-model="commentContent" type="textarea" :rows="3" placeholder="输入评论或向教师提问..." />
            <div style="margin-top: 12px; display: flex; justify-content: space-between; align-items: center">
              <span style="color: #909399; font-size: 13px">💡 点击"向教师提问"可以向笔记作者提问</span>
              <div>
                <el-button v-if="features?.module_note_review" @click="submitComment(1)">发表评论</el-button>
                <el-button type="warning" @click="submitComment(2)">
                  <el-icon><QuestionFilled /></el-icon> 向教师提问
                </el-button>
              </div>
            </div>
          </div>

          <div class="comment-list">
            <el-empty v-if="comments.length === 0" description="暂无评论，快来发表第一条评论吧" :image-size="80" />
            <div v-for="c in comments" :key="c.id" class="comment-item">
              <div class="comment-header">
                <span class="comment-user">{{ c.userName }}</span>
                <el-tag v-if="c.commentType === 2" type="warning" size="small">提问</el-tag>
                <span class="comment-time">{{ c.createTime }}</span>
              </div>
              <div class="comment-content">{{ c.content }}</div>
              <div v-if="c.replyContent" class="comment-reply">
                <strong>教师回复：</strong>{{ c.replyContent }}
              </div>
            </div>
          </div>
        </div>
      </template>
    </div>
    
    <el-button style="margin-top: 16px" @click="$router.back()">返回</el-button>
  </div>
</template>

<script setup>
import { ref, onMounted, inject } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { QuestionFilled, Star, Collection, View } from '@element-plus/icons-vue'
import { getNoteDetail, likeNote, collectNote, getComments, addComment } from '@/api/student'

const route = useRoute()
const loading = ref(false)
const note = ref(null)
const comments = ref([])
const commentContent = ref('')
const isLiked = ref(false)
const isCollected = ref(false)

// 从父组件注入功能开关
const features = inject('features', ref({ module_task: true, module_note_review: true }))

onMounted(async () => {
  loading.value = true
  try {
    const [noteRes, commentsRes] = await Promise.all([
      getNoteDetail(route.params.id),
      getComments(route.params.id)
    ])
    note.value = noteRes.data.note
    isLiked.value = noteRes.data.isLiked
    isCollected.value = noteRes.data.isCollected
    comments.value = commentsRes.data || []
  } finally {
    loading.value = false
  }
})

const handleLike = async () => {
  await likeNote(route.params.id)
  isLiked.value = !isLiked.value
  note.value.likeCount += isLiked.value ? 1 : -1
}

const handleCollect = async () => {
  await collectNote(route.params.id)
  isCollected.value = !isCollected.value
  ElMessage.success(isCollected.value ? '收藏成功' : '取消收藏')
}

const submitComment = async (type) => {
  if (!commentContent.value.trim()) {
    ElMessage.warning('请输入内容')
    return
  }
  await addComment({
    noteId: route.params.id,
    content: commentContent.value,
    commentType: type
  })
  ElMessage.success('发表成功')
  commentContent.value = ''
  const res = await getComments(route.params.id)
  comments.value = res.data
}

// 下载附件 - 使用 fetch 确保正确下载
const downloadAttachment = async () => {
  if (!note.value?.attachmentUrl) return
  try {
    const response = await fetch(note.value.attachmentUrl)
    if (!response.ok) {
      ElMessage.error('下载失败，文件可能不存在')
      return
    }
    const blob = await response.blob()
    const url = window.URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    // 从 URL 中提取文件名
    const filename = note.value.attachmentUrl.split('/').pop() || 'attachment'
    a.download = filename
    document.body.appendChild(a)
    a.click()
    document.body.removeChild(a)
    window.URL.revokeObjectURL(url)
  } catch (e) {
    ElMessage.error('下载失败: ' + e.message)
  }
}
</script>

<style lang="scss" scoped>
.note-header {
  border-bottom: 1px solid #ebeef5;
  padding-bottom: 16px;
  margin-bottom: 20px;
  
  h2 {
    margin-bottom: 12px;
  }
  
  .note-info {
    color: #909399;
    font-size: 14px;
    
    span {
      margin-right: 16px;
    }
  }
}

.note-body {
  min-height: 200px;
  margin-bottom: 20px;
}

.key-points {
  margin-top: 20px;
  padding: 16px;
  background: #fdf6ec;
  border-radius: 8px;
  border-left: 4px solid #e6a23c;
}

.attachment-section {
  margin-top: 20px;
  padding: 16px;
  background: #f0f9eb;
  border-radius: 8px;
  border-left: 4px solid #67c23a;
  
  .attachment-link {
    color: #409eff;
    text-decoration: none;
    margin-left: 8px;
    
    &:hover {
      text-decoration: underline;
    }
  }
}

.note-actions {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 0;
  border-top: 1px solid #ebeef5;
  border-bottom: 1px solid #ebeef5;
  
  .view-count {
    color: #909399;
    display: flex;
    align-items: center;
    gap: 4px;
  }
}

.comment-section {
  margin-top: 24px;
  
  h3 {
    margin-bottom: 16px;
  }
}

.comment-input {
  margin-bottom: 20px;
}

.comment-list {
  .comment-item {
    padding: 12px 0;
    border-bottom: 1px solid #ebeef5;
    
    &:last-child {
      border-bottom: none;
    }
  }
  
  .comment-header {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 8px;
    
    .comment-user {
      font-weight: 600;
    }
    
    .comment-time {
      color: #909399;
      font-size: 12px;
      margin-left: auto;
    }
  }
  
  .comment-content {
    color: #606266;
    line-height: 1.6;
  }
  
  .comment-reply {
    margin-top: 10px;
    padding: 12px;
    background: #f0f9eb;
    border-radius: 6px;
    border-left: 3px solid #67c23a;
    color: #606266;
    font-size: 14px;
    
    strong {
      color: #67c23a;
      margin-right: 8px;
    }
  }
}
</style>
