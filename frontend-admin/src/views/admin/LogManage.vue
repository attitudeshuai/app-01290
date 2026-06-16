<template>
  <div class="page-container">
    <div class="search-bar">
      <el-select v-model="query.logType" placeholder="日志类型" clearable style="width: 120px">
        <el-option label="登录日志" :value="1" />
        <el-option label="操作日志" :value="2" />
        <el-option label="异常日志" :value="3" />
      </el-select>
      <el-input v-model="query.username" placeholder="操作人" clearable style="width: 150px" />
      <el-date-picker
        v-model="dateRange"
        type="daterange"
        range-separator="至"
        start-placeholder="开始日期"
        end-placeholder="结束日期"
        value-format="YYYY-MM-DD"
        style="width: 260px"
      />
      <el-button type="primary" @click="loadData">搜索</el-button>
      <el-button @click="resetQuery">重置</el-button>
    </div>

    <div class="card">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column label="日志类型" width="100">
          <template #default="{ row }">
            <el-tag :type="logTypeTag(row.logType)">{{ logTypeText(row.logType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="username" label="操作人" width="120" />
        <el-table-column prop="operation" label="操作描述" min-width="200" show-overflow-tooltip />
        <el-table-column label="结果" width="80">
          <template #default="{ row }">
            <el-tag :type="row.resultStatus === 1 ? 'success' : 'danger'" size="small">
              {{ row.resultStatus === 1 ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="executeTime" label="耗时(ms)" width="100" />
        <el-table-column prop="createTime" label="操作时间" width="170" />
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="query.pageNum"
          v-model:page-size="query.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next"
          @change="loadData"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { getLogList } from '@/api/admin'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dateRange = ref([])

const query = ref({
  pageNum: 1,
  pageSize: 20,
  logType: null,
  username: '',
  startTime: '',
  endTime: ''
})

const logTypeText = (type) => ['', '登录', '操作', '异常'][type] || '未知'
const logTypeTag = (type) => ['', 'info', 'success', 'danger'][type] || 'info'

watch(dateRange, (val) => {
  query.value.startTime = val?.[0] || ''
  query.value.endTime = val?.[1] || ''
})

onMounted(() => loadData())

const loadData = async () => {
  loading.value = true
  try {
    const res = await getLogList(query.value)
    tableData.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const resetQuery = () => {
  query.value = { pageNum: 1, pageSize: 20, logType: null, username: '', startTime: '', endTime: '' }
  dateRange.value = []
  loadData()
}
</script>
