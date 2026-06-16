<template>
  <div class="page-container">
    <div class="search-bar">
      <el-input v-model="query.keyword" placeholder="搜索笔记" clearable style="width: 200px" />
      <el-select v-model="query.courseId" placeholder="选择课程" clearable style="width: 180px">
        <el-option v-for="c in courses" :key="c.id" :label="c.courseName" :value="c.id" />
      </el-select>
      <el-button type="primary" @click="loadData">搜索</el-button>
      <el-button type="success" @click="handleAdd">发布笔记</el-button>
    </div>

    <div class="card">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="courseName" label="课程" width="150" />
        <el-table-column prop="chapterName" label="章节" width="150" />
        <el-table-column label="可见范围" width="100">
          <template #default="{ row }">
            {{ visibilityText(row.visibility) }}
          </template>
        </el-table-column>
        <el-table-column prop="viewCount" label="浏览" width="80" />
        <el-table-column prop="likeCount" label="点赞" width="80" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '已发布' : '草稿' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="附件" width="80">
          <template #default="{ row }">
            <a v-if="row.attachmentUrl" href="javascript:void(0)" @click="downloadFile(row.attachmentUrl)" style="color: #409eff">下载</a>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" fixed="right" width="150">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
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
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMyNotes, deleteNote, getMyCourses } from '@/api/teacher'

const router = useRouter()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const courses = ref([])

const query = ref({ pageNum: 1, pageSize: 10, keyword: '', courseId: null })

const visibilityText = (v) => ['', '仅自己', '本班', '全年级', '公开'][v] || '未知'

onMounted(async () => {
  const res = await getMyCourses()
  courses.value = res.data
  loadData()
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await getMyNotes(query.value)
    tableData.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  router.push('/teacher/note/edit')
}

const handleEdit = (row) => {
  router.push({ path: '/teacher/note/edit', query: { id: row.id } })
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定删除该笔记吗？', '提示', { type: 'warning' }).then(async () => {
    await deleteNote(row.id)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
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
