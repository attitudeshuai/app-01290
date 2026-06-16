<template>
  <div class="page-container">
    <div class="card">
      <h3 class="page-title">系统配置</h3>
      
      <el-form label-width="150px" v-loading="loading">
        <el-form-item v-for="config in configs" :key="config.configKey" :label="config.configDesc">
          <template v-if="config.configKey.includes('enabled') || config.configKey.includes('module')">
            <el-switch
              :model-value="config.configValue === '1'"
              @change="(val) => handleUpdate(config.configKey, val ? '1' : '0')"
            />
          </template>
          <template v-else>
            <el-input
              v-model="config.configValue"
              style="width: 300px"
              @blur="handleUpdate(config.configKey, config.configValue)"
            />
          </template>
        </el-form-item>
      </el-form>
    </div>

    <div class="card">
      <h3 class="page-title">数据备份与恢复</h3>
      
      <div class="btn-group" style="margin-bottom: 20px;">
        <el-button type="primary" @click="handleBackup" :loading="backupLoading">
          立即备份
        </el-button>
        <el-button type="warning" @click="handleClean">
          清理过期数据
        </el-button>
      </div>

      <el-table :data="backups" v-loading="backupListLoading" stripe>
        <el-table-column prop="filename" label="文件名" />
        <el-table-column prop="size" label="大小" width="120" />
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleRestore(row.filename)">
              恢复
            </el-button>
            <el-button type="danger" size="small" @click="handleDeleteBackup(row.filename)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getConfigs, updateConfig, backup, getBackupList, restore, deleteBackup, cleanExpiredData } from '@/api/admin'

const loading = ref(false)
const configs = ref([])
const backups = ref([])
const backupLoading = ref(false)
const backupListLoading = ref(false)

onMounted(async () => {
  await Promise.all([loadConfigs(), loadBackups()])
})

const loadConfigs = async () => {
  loading.value = true
  try {
    const res = await getConfigs()
    configs.value = res.data
  } finally {
    loading.value = false
  }
}

const loadBackups = async () => {
  backupListLoading.value = true
  try {
    const res = await getBackupList()
    backups.value = res.data
  } finally {
    backupListLoading.value = false
  }
}

const handleUpdate = async (key, value) => {
  try {
    await updateConfig(key, value)
    ElMessage.success('配置已更新')
    // 立即重新加载配置以确保状态同步
    await loadConfigs()
  } catch (e) {
    // 错误时重新加载配置
    await loadConfigs()
  }
}

const handleBackup = async () => {
  backupLoading.value = true
  try {
    const res = await backup()
    ElMessage.success(`备份成功: ${res.data}`)
    await loadBackups()
  } finally {
    backupLoading.value = false
  }
}

const handleRestore = async (filename) => {
  try {
    await ElMessageBox.confirm('确定要恢复此备份吗？当前数据将被覆盖！', '警告', {
      type: 'warning'
    })
    await restore(filename)
    ElMessage.success('数据恢复成功')
  } catch (e) {
    if (e !== 'cancel') {
      // 错误已处理
    }
  }
}

const handleDeleteBackup = async (filename) => {
  try {
    await ElMessageBox.confirm('确定要删除此备份文件吗？', '提示', {
      type: 'warning'
    })
    await deleteBackup(filename)
    ElMessage.success('删除成功')
    await loadBackups()
  } catch (e) {
    if (e !== 'cancel') {
      // 错误已处理
    }
  }
}

const handleClean = async () => {
  try {
    const { value } = await ElMessageBox.prompt('请输入要清理的天数（超过该天数的已删除笔记将被永久删除）', '清理过期数据', {
      inputValue: '365',
      inputPattern: /^\d+$/,
      inputErrorMessage: '请输入有效的天数'
    })
    const res = await cleanExpiredData(parseInt(value))
    ElMessage.success(`清理完成，共删除 ${res.data} 条记录`)
  } catch (e) {
    if (e !== 'cancel') {
      // 错误已处理
    }
  }
}
</script>
