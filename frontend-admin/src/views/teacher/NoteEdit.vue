<template>
  <div class="page-container">
    <div class="card">
      <h3 class="page-title">{{ isEdit ? '编辑笔记' : '发布笔记' }}</h3>
      
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" style="max-width: 800px">
        <el-form-item label="笔记标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入笔记标题" />
        </el-form-item>
        
        <el-form-item label="所属课程" prop="courseId">
          <el-select v-model="form.courseId" placeholder="选择课程" @change="handleCourseChange">
            <el-option v-for="c in courses" :key="c.id" :label="c.courseName" :value="c.id" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="所属章节">
          <el-select v-model="form.chapterId" placeholder="选择章节" clearable>
            <el-option v-for="ch in chapters" :key="ch.id" :label="ch.chapterName" :value="ch.id" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="笔记内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="10" placeholder="请输入笔记内容" />
        </el-form-item>
        
        <el-form-item label="重难点">
          <el-input v-model="form.keyPoints" type="textarea" :rows="3" placeholder="标注重难点内容" />
        </el-form-item>
        
        <el-form-item label="可见范围">
          <el-radio-group v-model="form.visibility">
            <el-radio :label="2">本班可见</el-radio>
            <el-radio :label="3">全年级可见</el-radio>
            <el-radio :label="4">公开</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="附件">
          <el-upload
            :action="uploadUrl"
            :headers="uploadHeaders"
            :on-success="handleUploadSuccess"
            :limit="1"
          >
            <el-button type="primary">上传附件</el-button>
          </el-upload>
          <span v-if="form.attachmentUrl" style="margin-left: 10px; color: #67c23a">已上传附件</span>
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSubmit(1)">发布</el-button>
          <el-button @click="handleSubmit(0)">保存草稿</el-button>
          <el-button @click="$router.back()">返回</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getMyCourses, getCourseChapters, publishNote, updateNote, getMyNotes } from '@/api/teacher'

const route = useRoute()
const router = useRouter()

const formRef = ref(null)
const courses = ref([])
const chapters = ref([])
const isEdit = computed(() => !!route.query.id)

const form = ref({
  title: '',
  content: '',
  keyPoints: '',
  courseId: null,
  chapterId: null,
  visibility: 4,
  attachmentUrl: '',
  status: 1
})

const rules = {
  title: [{ required: true, message: '请输入笔记标题', trigger: 'blur' }],
  courseId: [{ required: true, message: '请选择课程', trigger: 'change' }],
  content: [{ required: true, message: '请输入笔记内容', trigger: 'blur' }]
}

const uploadUrl = '/api/common/upload'
const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${localStorage.getItem('token')}`
}))

onMounted(async () => {
  const res = await getMyCourses()
  courses.value = res.data
  
  if (route.query.id) {
    // 加载笔记详情 - 从我的笔记列表中查找
    const noteRes = await getMyNotes({ pageNum: 1, pageSize: 100 })
    const note = noteRes.data.records.find(n => n.id == route.query.id)
    if (note) {
      form.value = {
        title: note.title,
        content: note.content,
        keyPoints: note.keyPoints || '',
        courseId: note.courseId,
        chapterId: note.chapterId,
        visibility: note.visibility || 4,
        attachmentUrl: note.attachmentUrl || '',
        status: note.status
      }
      if (note.courseId) {
        const chapRes = await getCourseChapters(note.courseId)
        chapters.value = chapRes.data
      }
    }
  }
})

const handleCourseChange = async (courseId) => {
  form.value.chapterId = null
  if (courseId) {
    const res = await getCourseChapters(courseId)
    chapters.value = res.data
  }
}

const handleUploadSuccess = (response) => {
  if (response.code === 200) {
    form.value.attachmentUrl = response.data.url
    ElMessage.success('上传成功')
  }
}

const handleSubmit = async (status) => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  form.value.status = status
  
  if (isEdit.value) {
    await updateNote(route.query.id, form.value)
  } else {
    await publishNote(form.value)
  }
  
  ElMessage.success(status === 1 ? '发布成功' : '保存成功')
  router.push('/teacher/notes')
}
</script>
