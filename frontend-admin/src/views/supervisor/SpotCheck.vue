<template>
  <div class="page-container">
    <div class="search-bar">
      <el-input-number v-model="limit" :min="1" :max="50" />
      <el-button type="primary" @click="loadData">随机抽查</el-button>
    </div>

    <div class="card">
      <el-empty v-if="notes.length === 0" description="点击上方按钮随机抽查学生笔记" />
      
      <el-table v-else :data="notes" stripe>
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="authorName" label="学生" width="100" />
        <el-table-column prop="courseName" label="课程" width="150" />
        <el-table-column prop="score" label="教师评分" width="100">
          <template #default="{ row }">
            {{ row.score || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="teacherComment" label="教师批注" show-overflow-tooltip />
        <el-table-column prop="createTime" label="提交时间" width="170" />
        <el-table-column label="操作" fixed="right" width="100">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 查看弹窗 -->
    <el-dialog v-model="viewDialogVisible" title="笔记详情" width="700px">
      <div v-if="currentNote">
        <h3>{{ currentNote.title }}</h3>
        <p style="color: #909399; margin-bottom: 16px">
          {{ currentNote.authorName }} | {{ currentNote.courseName }} | {{ currentNote.createTime }}
        </p>
        <div class="rich-content" style="white-space: pre-wrap; max-height: 300px; overflow-y: auto">
          {{ currentNote.content }}
        </div>
        <div v-if="currentNote.teacherComment" style="margin-top: 16px; padding: 12px; background: #f0f9eb; border-radius: 4px">
          <strong>教师批注：</strong>{{ currentNote.teacherComment }}
          <span v-if="currentNote.score" style="margin-left: 16px">评分：{{ currentNote.score }}</span>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { spotCheckNotes } from '@/api/supervisor'

const limit = ref(10)
const notes = ref([])
const viewDialogVisible = ref(false)
const currentNote = ref(null)

const loadData = async () => {
  const res = await spotCheckNotes(limit.value)
  notes.value = res.data
}

const handleView = (row) => {
  currentNote.value = row
  viewDialogVisible.value = true
}
</script>
