<template>
  <div class="page-container">
    <div class="search-bar">
      <el-input v-model="query.keyword" placeholder="搜索笔记" clearable style="width: 200px" />
      <el-select v-model="query.courseId" placeholder="选择课程" clearable style="width: 180px">
        <el-option v-for="c in courses" :key="c.id" :label="c.courseName" :value="c.id" />
      </el-select>
      <el-button type="primary" @click="loadData">搜索</el-button>
    </div>

    <div class="card">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="authorName" label="学生" width="100" />
        <el-table-column prop="courseName" label="课程" width="150" />
        <el-table-column prop="score" label="评分" width="80">
          <template #default="{ row }">
            {{ row.score || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="优质笔记" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.isExcellent === 1" type="success">优质</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="提交时间" width="170" />
        <el-table-column label="操作" fixed="right" width="150">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">查看</el-button>
            <el-button type="success" link @click="handleReview(row)">批阅</el-button>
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

    <!-- 批阅弹窗 -->
    <el-dialog v-model="reviewDialogVisible" title="批阅笔记" width="500px">
      <el-form label-width="80px">
        <el-form-item label="笔记标题">
          <span>{{ currentNote?.title }}</span>
        </el-form-item>
        <el-form-item label="评分">
          <el-rate v-model="reviewForm.score" :max="5" show-score />
        </el-form-item>
        <el-form-item label="批注">
          <el-input v-model="reviewForm.comment" type="textarea" :rows="4" placeholder="请输入批注内容" />
        </el-form-item>
        <el-form-item label="优质笔记">
          <el-switch v-model="reviewForm.isExcellent" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reviewDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReview">提交</el-button>
      </template>
    </el-dialog>

    <!-- 查看弹窗 -->
    <el-dialog v-model="viewDialogVisible" title="笔记详情" width="700px">
      <div v-if="currentNote">
        <h3>{{ currentNote.title }}</h3>
        <p style="color: #909399; margin-bottom: 16px">
          {{ currentNote.authorName }} | {{ currentNote.courseName }} | {{ currentNote.createTime }}
        </p>
        <div class="rich-content" style="white-space: pre-wrap">{{ currentNote.content }}</div>
        <div v-if="currentNote.keyPoints" style="margin-top: 16px; padding: 12px; background: #f5f7fa; border-radius: 4px">
          <strong>重难点：</strong>{{ currentNote.keyPoints }}
        </div>
        <div v-if="currentNote.attachmentUrl" style="margin-top: 16px; padding: 12px; background: #f0f9eb; border-radius: 4px">
          <strong>附件：</strong>
          <a href="javascript:void(0)" @click="downloadFile(currentNote.attachmentUrl)" style="color: #409eff">点击下载</a>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getStudentNotes, reviewStudentNote, getMyCourses } from '@/api/teacher'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const courses = ref([])
const reviewDialogVisible = ref(false)
const viewDialogVisible = ref(false)
const currentNote = ref(null)

const query = ref({ pageNum: 1, pageSize: 10, keyword: '', courseId: null })
const reviewForm = ref({ score: 0, comment: '', isExcellent: 0 })

onMounted(async () => {
  const res = await getMyCourses()
  courses.value = res.data
  loadData()
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await getStudentNotes(query.value)
    tableData.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const handleView = (row) => {
  currentNote.value = row
  viewDialogVisible.value = true
}

const handleReview = (row) => {
  currentNote.value = row
  reviewForm.value = { score: row.score || 0, comment: row.teacherComment || '', isExcellent: row.isExcellent || 0 }
  reviewDialogVisible.value = true
}

const submitReview = async () => {
  await reviewStudentNote(currentNote.value.id, {
    score: reviewForm.value.score * 20 > 99 ? 99 : reviewForm.value.score * 20, // 转换为百分制，最大99
    comment: reviewForm.value.comment,
    isExcellent: reviewForm.value.isExcellent
  })
  ElMessage.success('批阅完成')
  reviewDialogVisible.value = false
  loadData()
}

// 下载文件
const downloadFile = async (url) => {
  try {
    const response = await fetch(url)
    if (!response.ok) {
      ElMessage.error('下载失败')
      return
    }
    const blob = await response.blob()
    const blobUrl = window.URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = blobUrl
    a.download = url.split('/').pop() || 'attachment'
    document.body.appendChild(a)
    a.click()
    document.body.removeChild(a)
    window.URL.revokeObjectURL(blobUrl)
  } catch (e) {
    ElMessage.error('下载失败')
  }
}
</script>
