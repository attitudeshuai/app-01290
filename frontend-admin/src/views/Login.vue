<template>
  <div class="login-container">
    <!-- 背景装饰 -->
    <div class="bg-decoration">
      <div class="circle circle-1"></div>
      <div class="circle circle-2"></div>
      <div class="circle circle-3"></div>
    </div>

    <div class="login-card">
      <!-- Logo 和标题 -->
      <div class="login-header">
        <div class="logo-icon">
          <svg viewBox="0 0 1024 1024" width="48" height="48">
            <path d="M854.6 288.6L639.4 73.4c-6-6-14.1-9.4-22.6-9.4H192c-17.7 0-32 14.3-32 32v832c0 17.7 14.3 32 32 32h640c17.7 0 32-14.3 32-32V311.3c0-8.5-3.4-16.7-9.4-22.7zM790.2 326H602V137.8L790.2 326zm1.8 562H232V136h302v216c0 23.2 18.8 42 42 42h216v494z" fill="currentColor"/>
            <path d="M402 549c0 5.5 4.5 10 10 10h200c5.5 0 10-4.5 10-10v-49c0-5.5-4.5-10-10-10H412c-5.5 0-10 4.5-10 10v49zM402 669c0 5.5 4.5 10 10 10h200c5.5 0 10-4.5 10-10v-49c0-5.5-4.5-10-10-10H412c-5.5 0-10 4.5-10 10v49zM402 789c0 5.5 4.5 10 10 10h200c5.5 0 10-4.5 10-10v-49c0-5.5-4.5-10-10-10H412c-5.5 0-10 4.5-10 10v49z" fill="currentColor"/>
          </svg>
        </div>
        <h1>课堂笔记管理系统</h1>
      </div>

      <!-- 角色选择步骤 -->
      <div v-if="!selectedRole" class="role-selection">
        <p class="selection-title">请选择您的身份</p>
        <div class="role-cards">
          <div 
            v-for="role in roles" 
            :key="role.id" 
            class="role-card"
            @click="selectRole(role)"
          >
            <div class="role-icon">{{ getRoleIcon(role.id) }}</div>
            <div class="role-name">{{ role.roleName }}</div>
            <div class="role-desc">{{ getRoleDesc(role.id) }}</div>
          </div>
        </div>
      </div>

      <!-- 登录表单 -->
      <div v-else class="login-form-wrapper">
        <div class="selected-role-info">
          <span class="role-badge">{{ selectedRole.roleName }}</span>
          <el-button type="text" @click="selectedRole = null" class="change-role-btn">
            切换身份
          </el-button>
        </div>
        
        <el-form ref="formRef" :model="form" :rules="rules" class="login-form">
          <el-form-item prop="username">
            <el-input 
              v-model="form.username" 
              placeholder="请输入账号"
              prefix-icon="User"
              size="large"
              clearable
            />
          </el-form-item>
          
          <el-form-item prop="password">
            <el-input 
              v-model="form.password" 
              type="password" 
              placeholder="请输入密码"
              prefix-icon="Lock"
              size="large"
              show-password
              @keyup.enter="handleLogin"
            />
          </el-form-item>
          
          <el-form-item>
            <el-button 
              type="primary" 
              :loading="loading" 
              size="large"
              style="width: 100%"
              @click="handleLogin"
            >
              <span v-if="!loading">登 录</span>
              <span v-else>登录中...</span>
            </el-button>
          </el-form-item>
          
          <div class="login-footer">
            <span>还没有账号？</span>
            <router-link to="/register">立即注册</router-link>
          </div>
        </el-form>
      </div>
    </div>

    <!-- 页脚信息 -->
    <div class="page-footer">
      <p>© 2026 课堂笔记管理系统 · 基于 Spring Boot + Vue 3</p>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'
import { getRoles } from '@/api/common'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref(null)
const loading = ref(false)
const roles = ref([])
const selectedRole = ref(null)

const form = ref({
  roleId: null,
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const getRoleIcon = (roleId) => {
  const icons = {
    1: '👑',
    2: '👨‍💼',
    3: '👨‍🏫',
    4: '👨‍🎓'
  }
  return icons[roleId] || '👤'
}

const getRoleDesc = (roleId) => {
  const descs = {
    1: '系统管理员',
    2: '教学督导',
    3: '任课教师',
    4: '在校学生'
  }
  return descs[roleId] || ''
}

// 选择角色
const selectRole = (role) => {
  selectedRole.value = role
  form.value.roleId = role.id
}

// 获取角色列表
onMounted(async () => {
  try {
    const res = await getRoles()
    roles.value = res.data
  } catch (e) {
    console.error('获取角色列表失败', e)
  }
})

// 登录
const handleLogin = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const res = await userStore.login(form.value)
    console.log('=== 登录返回数据 ===')
    console.log('完整响应:', res)
    console.log('权限列表:', res.data?.permissions)
    ElMessage.success('登录成功')
    router.push(userStore.getHomeRoute())
  } catch (e) {
    // 错误已在拦截器处理
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

// 背景装饰
.bg-decoration {
  position: absolute;
  width: 100%;
  height: 100%;
  overflow: hidden;
  
  .circle {
    position: absolute;
    border-radius: 50%;
    background: rgba(255, 255, 255, 0.1);
    animation: float 20s infinite ease-in-out;
  }
  
  .circle-1 {
    width: 300px;
    height: 300px;
    top: -100px;
    left: -100px;
    animation-delay: 0s;
  }
  
  .circle-2 {
    width: 200px;
    height: 200px;
    bottom: -50px;
    right: 100px;
    animation-delay: 5s;
  }
  
  .circle-3 {
    width: 150px;
    height: 150px;
    top: 50%;
    right: -50px;
    animation-delay: 10s;
  }
}

@keyframes float {
  0%, 100% {
    transform: translateY(0) rotate(0deg);
  }
  50% {
    transform: translateY(-20px) rotate(180deg);
  }
}

.login-card {
  width: 520px;
  padding: 48px 40px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-radius: 16px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  position: relative;
  z-index: 1;
  animation: slideUp 0.5s ease-out;
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.login-header {
  text-align: center;
  margin-bottom: 40px;
  
  .logo-icon {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    width: 80px;
    height: 80px;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border-radius: 20px;
    color: white;
    margin-bottom: 20px;
    box-shadow: 0 8px 16px rgba(102, 126, 234, 0.4);
  }
  
  h1 {
    font-size: 28px;
    font-weight: 600;
    color: #303133;
    margin: 0;
    letter-spacing: 1px;
  }
}

// 角色选择
.role-selection {
  .selection-title {
    text-align: center;
    font-size: 16px;
    color: #606266;
    margin-bottom: 24px;
    font-weight: 500;
  }
  
  .role-cards {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;
  }
  
  .role-card {
    padding: 24px 16px;
    background: linear-gradient(135deg, #f5f7fa 0%, #ffffff 100%);
    border: 2px solid #e4e7ed;
    border-radius: 12px;
    text-align: center;
    cursor: pointer;
    transition: all 0.3s ease;
    
    &:hover {
      border-color: #667eea;
      background: linear-gradient(135deg, #ffffff 0%, #f0f2ff 100%);
      transform: translateY(-4px);
      box-shadow: 0 8px 20px rgba(102, 126, 234, 0.2);
    }
    
    .role-icon {
      font-size: 48px;
      margin-bottom: 12px;
      filter: grayscale(0.3);
      transition: all 0.3s ease;
    }
    
    &:hover .role-icon {
      filter: grayscale(0);
      transform: scale(1.1);
    }
    
    .role-name {
      font-size: 18px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 8px;
    }
    
    .role-desc {
      font-size: 13px;
      color: #909399;
    }
  }
}

// 登录表单包装器
.login-form-wrapper {
  .selected-role-info {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 24px;
    padding: 12px 16px;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border-radius: 8px;
    
    .role-badge {
      color: white;
      font-size: 16px;
      font-weight: 600;
    }
    
    .change-role-btn {
      color: white;
      font-size: 14px;
      padding: 0;
      
      &:hover {
        color: rgba(255, 255, 255, 0.8);
      }
    }
  }
}

.login-form {
  :deep(.el-form-item) {
    margin-bottom: 24px;
  }
  
  :deep(.el-input__wrapper) {
    box-shadow: 0 0 0 1px #dcdfe6 inset;
    transition: all 0.3s;
    
    &:hover {
      box-shadow: 0 0 0 1px #c0c4cc inset;
    }
  }
  
  :deep(.el-input__wrapper.is-focus) {
    box-shadow: 0 0 0 1px #667eea inset !important;
  }
  
  :deep(.el-button--primary) {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border: none;
    font-size: 16px;
    font-weight: 500;
    letter-spacing: 2px;
    transition: all 0.3s;
    
    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 8px 16px rgba(102, 126, 234, 0.4);
    }
    
    &:active {
      transform: translateY(0);
    }
  }
}

.login-footer {
  text-align: center;
  color: #909399;
  font-size: 14px;
  margin-top: 20px;
  
  a {
    color: #667eea;
    text-decoration: none;
    margin-left: 8px;
    font-weight: 500;
    transition: all 0.3s;
    
    &:hover {
      color: #764ba2;
      text-decoration: underline;
    }
  }
}

.page-footer {
  position: absolute;
  bottom: 20px;
  left: 0;
  right: 0;
  text-align: center;
  color: rgba(255, 255, 255, 0.8);
  font-size: 13px;
  z-index: 1;
  
  p {
    margin: 0;
  }
}

// 响应式设计
@media (max-width: 768px) {
  .login-card {
    width: 90%;
    padding: 32px 24px;
  }
  
  .login-header {
    h1 {
      font-size: 24px;
    }
  }
  
  .role-cards {
    grid-template-columns: 1fr !important;
  }
}
</style>
