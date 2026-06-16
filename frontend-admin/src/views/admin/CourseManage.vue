<template>
  <div class="page-container">
    <div class="search-bar">
      <el-input v-model="keyword" placeholder="课程名称/编号" clearable style="width: 200px" />
      <el-button type="primary" @click="loadData">搜索</el-button>
      <el-button type="success" @click="handleAdd">新增课程</el-button>
    </div>

    <div class="card">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="courseCode" label="课程编号" min-width="120" />
        <el-table-column prop="courseName" label="课程名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="majorName" label="所属专业" min-width="180" show-overflow-tooltip />
        <el-table-column prop="teacherName" label="授课教师" min-width="120" />
        <el-table-column prop="credit" label="学分" width="80" />
        <el-table-column prop="hours" label="学时" width="80" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="200">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="info" link @click="handleChapters(row)">章节</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :total="total"
          layout="total, sizes, prev, pager, next"
          @change="loadData"
        />
      </div>
    </div>

    <!-- 课程编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑课程' : '新增课程'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="课程编号" prop="courseCode">
          <el-input v-model="form.courseCode" />
        </el-form-item>
        <el-form-item label="课程名称" prop="courseName">
          <el-input v-model="form.courseName" />
        </el-form-item>
        <el-form-item label="所属专业" prop="majorId">
          <el-select v-model="form.majorId" filterable placeholder="选择专业" style="width: 100%">
            <el-option v-for="m in majors" :key="m.id" :label="m.majorName" :value="m.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="授课教师">
          <el-select v-model="form.teacherId" filterable placeholder="选择教师">
            <el-option v-for="t in teachers" :key="t.id" :label="t.realName" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="学分">
          <el-input-number v-model="form.credit" :min="0" :max="10" :precision="1" />
        </el-form-item>
        <el-form-item label="学时">
          <el-input-number v-model="form.hours" :min="0" :max="200" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 章节管理弹窗 -->
    <el-dialog v-model="chapterDialogVisible" title="章节管理" width="600px">
      <div style="margin-bottom: 16px">
        <el-button type="primary" size="small" @click="handleAddChapter">新增章节</el-button>
      </div>
      <el-table :data="chapters" size="small">
        <el-table-column prop="chapterNo" label="序号" width="80" />
        <el-table-column prop="chapterName" label="章节名称" />
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button type="danger" link size="small" @click="handleDeleteChapter(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCourseList, addCourse, updateCourse, deleteCourse, getChapters, addChapter, deleteChapter } from '@/api/admin'
import { getUserList } from '@/api/admin'
import { getMajors } from '@/api/common'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const keyword = ref('')
const teachers = ref([])
const majors = ref([])
const dialogVisible = ref(false)
const chapterDialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const currentCourse = ref(null)
const chapters = ref([])

const form = ref({ courseCode: '', courseName: '', majorId: null, teacherId: null, credit: 0, hours: 0, status: 1 })
const rules = {
  courseCode: [{ required: true, message: '请输入课程编号', trigger: 'blur' }],
  courseName: [{ required: true, message: '请输入课程名称', trigger: 'blur' }]
}

onMounted(async () => {
  // 获取教师列表
  const res = await getUserList({ pageNum: 1, pageSize: 100, roleId: 3, status: 1 })
  teachers.value = res.data.records
  // 获取专业列表
  const majorRes = await getMajors()
  majors.value = majorRes.data
  loadData()
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await getCourseList({ pageNum: pageNum.value, pageSize: pageSize.value, keyword: keyword.value })
    tableData.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  isEdit.value = false
  form.value = { courseCode: '', courseName: '', majorId: null, teacherId: null, credit: 0, hours: 0, status: 1 }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  form.value = { ...row }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  if (isEdit.value) {
    await updateCourse(form.value.id, form.value)
  } else {
    await addCourse(form.value)
  }
  ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
  dialogVisible.value = false
  loadData()
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定删除该课程吗？', '提示', { type: 'warning' }).then(async () => {
    await deleteCourse(row.id)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

const handleChapters = async (row) => {
  currentCourse.value = row
  const res = await getChapters(row.id)
  chapters.value = res.data
  chapterDialogVisible.value = true
}

const handleAddChapter = () => {
  ElMessageBox.prompt('请输入章节名称', '新增章节', { inputPattern: /.+/, inputErrorMessage: '章节名称不能为空' })
    .then(async ({ value }) => {
      await addChapter({ courseId: currentCourse.value.id, chapterName: value, chapterNo: chapters.value.length + 1 })
      ElMessage.success('新增成功')
      const res = await getChapters(currentCourse.value.id)
      chapters.value = res.data
    }).catch(() => {})
}

const handleDeleteChapter = (row) => {
  ElMessageBox.confirm('确定删除该章节吗？', '提示', { type: 'warning' }).then(async () => {
    await deleteChapter(row.id)
    ElMessage.success('删除成功')
    const res = await getChapters(currentCourse.value.id)
    chapters.value = res.data
  }).catch(() => {})
}
</script>
