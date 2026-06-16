<template>
  <div class="page-container">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input v-model="query.username" placeholder="账号" clearable style="width: 150px" />
      <el-input v-model="query.realName" placeholder="姓名" clearable style="width: 150px" />
      <el-select v-model="query.roleId" placeholder="角色" clearable style="width: 120px">
        <el-option v-for="r in roles" :key="r.id" :label="r.roleName" :value="r.id" />
      </el-select>
      <el-select v-model="query.status" placeholder="状态" clearable style="width: 120px">
        <el-option label="待审核" :value="0" />
        <el-option label="正常" :value="1" />
        <el-option label="禁用" :value="2" />
      </el-select>
      <el-button type="primary" @click="loadData">搜索</el-button>
      <el-button @click="resetQuery">重置</el-button>
      <el-button type="success" @click="handleAdd">新增用户</el-button>
    </div>

    <!-- 数据表格 -->
    <div class="card">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="username" label="账号" min-width="120" />
        <el-table-column prop="realName" label="姓名" min-width="100" />
        <el-table-column prop="roleName" label="角色" min-width="100" />
        <el-table-column prop="deptName" label="院系" min-width="150" show-overflow-tooltip />
        <el-table-column prop="className" label="班级" min-width="150" show-overflow-tooltip />
        <el-table-column prop="phone" label="手机号" min-width="130" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" fixed="right" width="200">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button v-if="row.status === 0" type="success" link @click="handleAudit(row, 1)">通过</el-button>
            <el-button v-if="row.status === 0" type="warning" link @click="handleAudit(row, 3)">驳回</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="query.pageNum"
          v-model:page-size="query.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @change="loadData"
        />
      </div>
    </div>

    <!-- 编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑用户' : '新增用户'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="账号" prop="username">
          <el-input v-model="form.username" :disabled="isEdit" />
        </el-form-item>
        <el-form-item v-if="!isEdit" label="密码" prop="password">
          <el-input v-model="form.password" type="password" show-password />
        </el-form-item>
        <el-form-item label="姓名" prop="realName">
          <el-input v-model="form.realName" />
        </el-form-item>
        <el-form-item label="角色" prop="roleId">
          <el-select v-model="form.roleId" @change="handleRoleChange">
            <el-option v-for="r in roles" :key="r.id" :label="r.roleName" :value="r.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="院系">
          <el-select v-model="form.deptId" @change="handleDeptChange">
            <el-option v-for="d in departments" :key="d.id" :label="d.deptName" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="form.roleId === 4" label="班级">
          <el-select v-model="form.classId">
            <el-option v-for="c in classes" :key="c.id" :label="c.className" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getUserList, addUser, updateUser, deleteUser, auditUser } from '@/api/admin'
import { getRoles, getDepartments, getClassesByDept } from '@/api/common'

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const roles = ref([])
const departments = ref([])
const classes = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

const query = ref({ pageNum: 1, pageSize: 10, username: '', realName: '', roleId: null, status: null })
const form = ref({ username: '', password: '', realName: '', roleId: null, deptId: null, classId: null, phone: '', email: '' })

const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  roleId: [{ required: true, message: '请选择角色', trigger: 'change' }]
}

const statusText = (s) => ['待审核', '正常', '禁用', '已驳回'][s] || '未知'
const statusType = (s) => ['warning', 'success', 'danger', 'info'][s] || 'info'

onMounted(async () => {
  const [rolesRes, deptsRes] = await Promise.all([getRoles(), getDepartments()])
  roles.value = rolesRes.data
  departments.value = deptsRes.data
  loadData()
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await getUserList(query.value)
    tableData.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const resetQuery = () => {
  query.value = { pageNum: 1, pageSize: 10, username: '', realName: '', roleId: null, status: null }
  loadData()
}

const handleAdd = () => {
  isEdit.value = false
  form.value = { username: '', password: '', realName: '', roleId: null, deptId: null, classId: null, phone: '', email: '' }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  form.value = { ...row }
  if (row.deptId) handleDeptChange(row.deptId)
  dialogVisible.value = true
}

const handleRoleChange = () => { form.value.classId = null }

const handleDeptChange = async (deptId) => {
  form.value.classId = null
  if (deptId) {
    const res = await getClassesByDept(deptId)
    classes.value = res.data
  }
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateUser(form.value.id, form.value)
    } else {
      await addUser(form.value)
    }
    ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
    dialogVisible.value = false
    loadData()
  } finally {
    submitLoading.value = false
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定删除该用户吗？', '提示', { type: 'warning' }).then(async () => {
    await deleteUser(row.id)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

const handleAudit = (row, status) => {
  const action = status === 1 ? '通过' : '驳回'
  ElMessageBox.confirm(`确定${action}该用户的注册申请吗？`, '提示', { type: 'warning' }).then(async () => {
    await auditUser(row.id, status, '')
    ElMessage.success('审核完成')
    loadData()
  }).catch(() => {})
}
</script>
