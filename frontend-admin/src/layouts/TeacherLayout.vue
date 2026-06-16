<template>
  <el-container class="layout-container">
    <el-aside width="220px" class="aside">
      <div class="logo">
        <span>笔记管理系统</span>
      </div>
      <el-menu
        :default-active="$route.path"
        router
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
      >
        <el-menu-item 
          v-for="item in menuItems" 
          :key="item.path" 
          :index="item.path"
        >
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.label }}</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <span class="page-title">{{ $route.meta.title }}</span>
        </div>
        <div class="header-right">
          <span class="user-info">
            <span class="role-icon">👨‍🏫</span>
            {{ userStore.realName }}
          </span>
          <el-button type="danger" text @click="handleLogout">退出</el-button>
        </div>
      </el-header>
      
      <el-main class="main">
        <router-view :features="features" />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, onMounted, provide, computed } from 'vue'
import { useUserStore } from '@/store/user'
import { ElMessageBox } from 'element-plus'
import { getFeatures } from '@/api/common'
import { Notebook, Files, List, ChatDotRound } from '@element-plus/icons-vue'

const userStore = useUserStore()
const features = ref({ module_task: true, module_note_review: true })

onMounted(async () => {
  try {
    const res = await getFeatures(['module_task', 'module_note_review'])
    features.value = res.data
  } catch (e) {
    console.error('获取功能开关失败', e)
  }
})

// 提供给子组件使用
provide('features', features)

// 定义菜单项及其所需权限
const menuItems = computed(() => {
  const items = [
    { path: '/teacher/notes', icon: Notebook, label: '我的笔记', permission: 'teacher:note' },
    { path: '/teacher/student-notes', icon: Files, label: '学生笔记', permission: 'teacher:student:note' },
    { path: '/teacher/questions', icon: ChatDotRound, label: '学生提问', permission: 'teacher:question' }
  ]
  
  // 任务管理需要同时满足权限和功能开关
  if (features.value.module_task) {
    items.splice(2, 0, { path: '/teacher/tasks', icon: List, label: '任务管理', permission: 'teacher:task' })
  }
  
  return items.filter(item => userStore.hasPermission(item.permission))
})

const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    type: 'warning'
  }).then(() => {
    userStore.logout()
  }).catch(() => {})
}
</script>

<style lang="scss" scoped>
.layout-container {
  height: 100vh;
}

.aside {
  background: linear-gradient(180deg, #2c3e50 0%, #34495e 100%);
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.1);
  
  .logo {
    height: 70px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    font-size: 18px;
    font-weight: 600;
    background: rgba(0, 0, 0, 0.1);
    border-bottom: 1px solid rgba(255, 255, 255, 0.1);
    letter-spacing: 1px;
    position: relative;
    
    &::after {
      content: '';
      position: absolute;
      bottom: 0;
      left: 50%;
      transform: translateX(-50%);
      width: 60px;
      height: 3px;
      background: linear-gradient(90deg, transparent, #667eea, transparent);
      border-radius: 2px;
    }
  }
  
  .el-menu {
    border-right: none;
    background: transparent;
    padding: 12px 8px;
    
    .el-menu-item {
      border-radius: 8px;
      margin-bottom: 8px;
      height: 48px;
      line-height: 48px;
      transition: all 0.3s ease;
      position: relative;
      overflow: hidden;
      
      &::before {
        content: '';
        position: absolute;
        left: 0;
        top: 0;
        width: 4px;
        height: 100%;
        background: #667eea;
        transform: scaleY(0);
        transition: transform 0.3s ease;
      }
      
      &:hover {
        background: rgba(102, 126, 234, 0.15) !important;
        transform: translateX(4px);
        
        &::before {
          transform: scaleY(1);
        }
      }
      
      &.is-active {
        background: linear-gradient(90deg, rgba(102, 126, 234, 0.2) 0%, rgba(118, 75, 162, 0.1) 100%) !important;
        color: #fff !important;
        font-weight: 600;
        
        &::before {
          transform: scaleY(1);
        }
        
        .el-icon {
          color: #667eea;
          transform: scale(1.1);
        }
      }
      
      .el-icon {
        font-size: 18px;
        transition: all 0.3s ease;
      }
      
      span {
        margin-left: 8px;
      }
    }
  }
}

.header {
  background: #fff;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  
  .page-title {
    font-size: 18px;
    font-weight: 600;
  }
  
  .header-right {
    display: flex;
    align-items: center;
    gap: 16px;
    
    .user-info {
      display: flex;
      align-items: center;
      gap: 6px;
      color: #606266;
      font-weight: 500;
      
      .role-icon {
        font-size: 20px;
        line-height: 1;
      }
    }
  }
}

.main {
  background: #f5f7fa;
  padding: 20px;
}
</style>
