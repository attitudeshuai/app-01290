<template>
  <div class="register-container">
    <div class="register-card">
      <div class="register-header">
        <h1>用户注册</h1>
        <p>创建您的账号</p>
      </div>
      
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="角色" prop="roleId">
          <el-select v-model="form.roleId" placeholder="请选择角色" @change="handleRoleChange">
            <el-option 
              v-for="role in roles.filter(r => r.id !== 1)" 
              :key="role.id" 
              :label="role.roleName" 
              :value="role.id"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="账号" prop="username">
          <el-input v-model="form.username" placeholder="请输入账号" />
        </el-form-item>
        
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
        
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="form.confirmPassword" type="password" placeholder="请再次输入密码" show-password />
        </el-form-item>
        
        <el-form-item label="姓名" prop="realName">
          <el-input v-model="form.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        
        <el-form-item label="院系" prop="deptId">
          <el-select v-model="form.deptId" placeholder="请选择院系" @change="handleDeptChange">
            <el-option 
              v-for="dept in departments" 
              :key="dept.id" 
              :label="dept.deptName" 
              :value="dept.id"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item v-if="form.roleId === 4" label="班级" prop="classId">
          <el-select v-model="form.classId" placeholder="请选择班级">
            <el-option 
              v-for="cls in classes" 
              :key="cls.id" 
              :label="cls.className" 
              :value="cls.id"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="手机号">
          <el-input v-model="form.phone" placeholder="请输入手机号(选填)" />
        </el-form-item>
        
        <el-form-item label="邮箱">
          <el-input v-model="form.email" placeholder="请输入邮箱(选填)" />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="handleRegister">注 册</el-button>
          <el-button @click="$router.push('/login')">返回登录</el-button>
        </el-form-item>
      </el-form>
      
      <el-alert 
        v-if="form.roleId && form.roleId !== 4"
        title="提示：督导和教师账号注册后需要管理员审核通过才能登录"
        type="warning"
        :closable="false"
        show-icon
        style="margin-top: 16px"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { register } from '@/api/auth'
import { getRoles, getDepartments, getClassesByDept } from '@/api/common'

const router = useRouter()

const formRef = ref(null)
const loading = ref(false)
const roles = ref([])
const departments = ref([])
const classes = ref([])

const form = ref({
  roleId: null,
  username: '',
  password: '',
  confirmPassword: '',
  realName: '',
  deptId: null,
  classId: null,
  phone: '',
  email: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== form.value.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  roleId: [{ required: true, message: '请选择角色', trigger: 'change' }],
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  deptId: [{ required: true, message: '请选择院系', trigger: 'change' }],
  classId: [{ required: true, message: '请选择班级', trigger: 'change' }]
}

onMounted(async () => {
  try {
    const [rolesRes, deptsRes] = await Promise.all([getRoles(), getDepartments()])
    roles.value = rolesRes.data
    departments.value = deptsRes.data
  } catch (e) {
    console.error('获取数据失败', e)
  }
})

const handleRoleChange = () => {
  form.value.classId = null
}

const handleDeptChange = async (deptId) => {
  form.value.classId = null
  if (deptId) {
    try {
      const res = await getClassesByDept(deptId)
      classes.value = res.data
    } catch (e) {
      console.error('获取班级失败', e)
    }
  }
}

const handleRegister = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const res = await register(form.value)
    ElMessage.success(res.msg)
    router.push('/login')
  } catch (e) {
    // 错误已在拦截器处理
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
.register-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 40px 20px;
}

.register-card {
  width: 500px;
  padding: 40px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

.register-header {
  text-align: center;
  margin-bottom: 30px;
  
  h1 {
    font-size: 24px;
    color: #303133;
    margin-bottom: 8px;
  }
  
  p {
    font-size: 14px;
    color: #909399;
  }
}
</style>
