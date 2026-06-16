<template>
  <div class="page-container">
    <div class="card">
      <h3 class="page-title">{{ isEdit ? '编辑笔记' : '上传笔记' }}</h3>
      
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" style="max-width: 800px">
        <el-form-item label="笔记标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入笔记标题" />
        </el-form-item>
        
        <el-form-item label="所属课程">
          <el-select v-model="form.courseId" placeholder="选择课程" @change="handleCourseChange">
            <el-option v-for="c in courses" :key="c.id" :label="c.courseName" :value="c.id" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="所属章节">
          <el-select v-model="form.chapterId" placeholder="选择章节" clearable>
            <el-option v-for="ch in chapters" :key="ch.id" :label="ch.chapterName" :value="ch.id" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="笔记类型">
          <el-radio-group v-model="form.noteType">
            <el-radio :label="2">学习笔记</el-radio>
            <el-radio :label="4">错题本</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="笔记内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="10" placeholder="请输入笔记内容" />
        </el-form-item>
        
        <el-form-item label="可见范围">
          <el-radio-group v-model="form.visibility">
            <el-radio :label="1">仅自己可见</el-radio>
            <el-radio :label="2">本班可见</el-radio>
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
          <el-button type="primary" @click="handleSubmit">提交</el-button>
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
import { getAllCourses, getCourseChapters, uploadNote, updateNote, getMyNotes } from '@/api/student'

const route = useRoute()
const router = useRouter()

const formRef = ref(null)
const courses = ref([])
const chapters = ref([])
const isEdit = computed(() => !!route.query.id)

const form = ref({
  title: '',
  content: '',
  courseId: null,
  chapterId: null,
  noteType: 2,
  visibility: 1,
  attachmentUrl: '',
  status: 1
})

const rules = {
  title: [{ required: true, message: '请输入笔记标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入笔记内容', trigger: 'blur' }]
}

const uploadUrl = '/api/common/upload'
const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${localStorage.getItem('token')}`
}))

onMounted(async () => {
  const res = await getAllCourses()
  courses.value = res.data
  
  if (route.query.id) {
    // 加载笔记详情
    const noteRes = await getMyNotes({ pageNum: 1, pageSize: 100 })
    const note = noteRes.data.records.find(n => n.id == route.query.id)
    if (note) {
      form.value = {
        title: note.title,
        content: note.content,
        courseId: note.courseId,
        chapterId: note.chapterId,
        noteType: note.noteType || 2,
        visibility: note.visibility || 1,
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

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  if (isEdit.value) {
    await updateNote(route.query.id, form.value)
  } else {
    await uploadNote(form.value)
  }
  
  ElMessage.success('提交成功')
  router.push('/student/my-notes')
}
</script>
