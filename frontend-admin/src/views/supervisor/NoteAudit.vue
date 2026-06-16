<template>
  <div class="page-container">
    <div class="search-bar">
      <el-input v-model="query.keyword" placeholder="搜索笔记" clearable style="width: 200px" />
      <el-select v-model="query.auditStatus" placeholder="审核状态" clearable style="width: 120px">
        <el-option label="未审核" :value="0" />
        <el-option label="已通过" :value="1" />
        <el-option label="未通过" :value="2" />
      </el-select>
      <el-button type="primary" @click="loadData">搜索</el-button>
    </div>

    <div class="card">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="authorName" label="教师" width="100" />
        <el-table-column prop="courseName" label="课程" width="150" />
        <el-table-column prop="createTime" label="发布时间" width="170" />
        <el-table-column label="审核状态" width="100">
          <template #default="{ row }">
            <el-tag :type="auditStatusType(row.auditStatus)">
              {{ auditStatusText(row.auditStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="180">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">查看</el-button>
            <el-button v-if="row.auditStatus === 0" type="success" link @click="handleAudit(row, 1)">通过</el-button>
            <el-button v-if="row.auditStatus === 0" type="danger" link @click="handleAudit(row, 2)">不通过</el-button>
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
    <el-dialog v-model="viewDialogVisible" title="笔记详情" width="700px">
      <div v-if="currentNote">
        <h3>{{ currentNote.title }}</h3>
        <p style="color: #909399; margin-bottom: 16px">
          {{ currentNote.authorName }} | {{ currentNote.courseName }} | {{ currentNote.createTime }}
        </p>
        <div class="rich-content" style="white-space: pre-wrap; max-height: 400px; overflow-y: auto">
          {{ currentNote.content }}
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAllNotes, auditNote } from '@/api/supervisor'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const viewDialogVisible = ref(false)
const currentNote = ref(null)

const query = ref({ pageNum: 1, pageSize: 10, keyword: '', auditStatus: null })

const auditStatusText = (s) => ['未审核', '已通过', '未通过'][s] || '未知'
const auditStatusType = (s) => ['warning', 'success', 'danger'][s] || 'info'

onMounted(() => loadData())

const loadData = async () => {
  loading.value = true
  try {
    const res = await getAllNotes(query.value)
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

const handleAudit = (row, status) => {
  const action = status === 1 ? '通过' : '不通过'
  ElMessageBox.prompt(`确定${action}该笔记吗？请输入审核备注`, '审核', {
    inputPlaceholder: '审核备注(可选)'
  }).then(async ({ value }) => {
    await auditNote(row.id, status, value || '')
    ElMessage.success('审核完成')
    loadData()
  }).catch(() => {})
}
</script>
