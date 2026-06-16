<template>
  <div class="page-container">
    <div class="search-bar">
      <el-input v-model="query.keyword" placeholder="搜索笔记" clearable style="width: 200px" @keyup.enter="loadData" />
      <el-select v-model="query.courseId" placeholder="选择课程" clearable style="width: 180px" @change="handleCourseChange">
        <el-option v-for="c in courses" :key="c.id" :label="c.courseName" :value="c.id" />
      </el-select>
      <el-select v-model="query.chapterId" placeholder="选择章节" clearable style="width: 180px">
        <el-option v-for="ch in chapters" :key="ch.id" :label="ch.chapterName" :value="ch.id" />
      </el-select>
      <el-button type="primary" @click="loadData">搜索</el-button>
    </div>

    <div v-loading="loading">
      <el-empty v-if="notes.length === 0" description="暂无笔记" />
      
      <el-row :gutter="16" v-else>
        <el-col :span="8" v-for="note in notes" :key="note.id">
          <div class="note-card" @click="goDetail(note.id)">
            <div class="note-title">{{ note.title }}</div>
            <div class="note-content">{{ note.content }}</div>
            <div class="note-meta">
              <span>{{ note.authorName }} | {{ note.courseName }}</span>
              <div class="note-stats">
                <span><el-icon><View /></el-icon> {{ note.viewCount }}</span>
                <span><el-icon><Star /></el-icon> {{ note.likeCount }}</span>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>

      <div class="pagination-container" v-if="total > 0">
        <el-pagination
          v-model:current-page="query.pageNum"
          v-model:page-size="query.pageSize"
          :total="total"
          layout="total, prev, pager, next"
          @change="loadData"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { View, Star } from '@element-plus/icons-vue'
import { browseNotes, getAllCourses, getCourseChapters } from '@/api/student'

const router = useRouter()
const loading = ref(false)
const notes = ref([])
const total = ref(0)
const courses = ref([])
const chapters = ref([])

const query = ref({ pageNum: 1, pageSize: 9, keyword: '', courseId: null, chapterId: null })

onMounted(async () => {
  const res = await getAllCourses()
  courses.value = res.data
  loadData()
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await browseNotes(query.value)
    notes.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const handleCourseChange = async (courseId) => {
  query.value.chapterId = null
  if (courseId) {
    const res = await getCourseChapters(courseId)
    chapters.value = res.data
  } else {
    chapters.value = []
  }
}

const goDetail = (id) => {
  router.push(`/student/note/${id}`)
}
</script>
