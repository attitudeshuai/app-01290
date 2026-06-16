<template>
  <div class="page-container">
    <div class="card">
      <h3 class="page-title">权限管理</h3>
      
      <el-alert 
        title="权限说明" 
        type="info" 
        :closable="false"
        style="margin-bottom: 20px"
      >
        <template #default>
          <div style="line-height: 1.8">
            <p style="margin: 0 0 8px 0">每个角色只能分配其权限范围内的权限：</p>
            <ul style="margin: 0; padding-left: 20px">
              <li><strong>管理员</strong>：用户管理、院系管理、班级管理、专业管理、课程管理、反馈管理、日志管理、系统配置、权限管理</li>
              <li><strong>督导</strong>：笔记审核、抽查笔记、数据统计、反馈建议</li>
              <li><strong>教师</strong>：我的笔记、学生笔记、任务管理、学生提问</li>
              <li><strong>学生</strong>：浏览笔记、我的笔记、我的任务、评论互动</li>
            </ul>
          </div>
        </template>
      </el-alert>
      
      <el-table :data="roles" stripe>
        <el-table-column prop="roleName" label="角色名称" width="150" />
        <el-table-column prop="roleCode" label="角色编码" width="150" />
        <el-table-column label="权限范围" width="200">
          <template #default="{ row }">
            <el-tag v-if="row.id === 1" type="danger">管理员权限（ID 1-99）</el-tag>
            <el-tag v-else-if="row.id === 2" type="warning">督导权限（ID 100-199）</el-tag>
            <el-tag v-else-if="row.id === 3" type="success">教师权限（ID 200-299）</el-tag>
            <el-tag v-else-if="row.id === 4" type="info">学生权限（ID 300-399）</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="角色描述" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleAssign(row)">
              分配权限
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 权限分配对话框 -->
    <el-dialog 
      v-model="dialogVisible" 
      :title="`为【${currentRole?.roleName}】分配权限`"
      width="600px"
    >
      <el-alert 
        :title="`当前显示的是${currentRole?.roleName}角色可用的权限范围`" 
        type="info" 
        :closable="false"
        style="margin-bottom: 16px"
      />
      <el-tree
        ref="treeRef"
        :data="permissionTree"
        show-checkbox
        node-key="id"
        :default-checked-keys="checkedKeys"
        :props="{ label: 'permName', children: 'children' }"
      />
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getRoles } from '@/api/common'
import { getPermissions, getRolePermissions, assignPermissions } from '@/api/admin'

const roles = ref([])
const permissions = ref([])
const permissionTree = ref([])
const dialogVisible = ref(false)
const currentRole = ref(null)
const checkedKeys = ref([])
const treeRef = ref(null)
const submitting = ref(false)

onMounted(async () => {
  await loadRoles()
  await loadPermissions()
})

const loadRoles = async () => {
  const res = await getRoles()
  roles.value = res.data
}

const loadPermissions = async () => {
  const res = await getPermissions()
  permissions.value = res.data
  // 构建树形结构
  permissionTree.value = buildTree(permissions.value)
}

// 根据角色过滤权限
const filterPermissionsByRole = (roleId) => {
  // 权限ID范围：
  // 管理员: 1-99
  // 督导: 100-199
  // 教师: 200-299
  // 学生: 300-399
  let minId = 0
  let maxId = 999
  
  switch(roleId) {
    case 1: // 管理员
      minId = 1
      maxId = 99
      break
    case 2: // 督导
      minId = 100
      maxId = 199
      break
    case 3: // 教师
      minId = 200
      maxId = 299
      break
    case 4: // 学生
      minId = 300
      maxId = 399
      break
  }
  
  return permissions.value.filter(p => p.id >= minId && p.id <= maxId)
}

// 构建权限树
const buildTree = (list) => {
  const map = {}
  const roots = []
  
  // 创建映射
  list.forEach(item => {
    map[item.id] = { ...item, children: [] }
  })
  
  // 构建树
  list.forEach(item => {
    if (item.parentId === 0) {
      roots.push(map[item.id])
    } else if (map[item.parentId]) {
      map[item.parentId].children.push(map[item.id])
    }
  })
  
  return roots
}

const handleAssign = async (role) => {
  currentRole.value = role
  
  // 根据角色过滤权限，只显示该角色应该有的权限
  const filteredPermissions = filterPermissionsByRole(role.id)
  permissionTree.value = buildTree(filteredPermissions)
  
  // 加载角色已有权限
  const res = await getRolePermissions(role.id)
  checkedKeys.value = res.data
  
  console.log('=== 加载角色权限 ===')
  console.log('角色:', role.roleName, '(ID:', role.id, ')')
  console.log('可选权限数量:', filteredPermissions.length)
  console.log('已分配权限ID:', res.data)
  
  dialogVisible.value = true
}

const handleSubmit = async () => {
  // 获取选中的权限ID
  // 注意：只获取完全选中的节点，不包括半选中的父节点
  // 因为菜单权限检查的是父节点（如 admin:user），不是子节点（如 admin:user:add）
  const checkedNodes = treeRef.value.getCheckedNodes()
  const halfCheckedNodes = treeRef.value.getHalfCheckedNodes()
  
  // 合并完全选中和半选中的节点
  const permissionIds = [
    ...checkedNodes.map(node => node.id),
    ...halfCheckedNodes.map(node => node.id)
  ]
  
  console.log('=== 权限分配调试 ===')
  console.log('完全选中的节点:', checkedNodes.map(n => n.permName))
  console.log('半选中的节点:', halfCheckedNodes.map(n => n.permName))
  console.log('权限ID列表:', permissionIds)
  
  submitting.value = true
  try {
    await assignPermissions(currentRole.value.id, permissionIds)
    ElMessage.success('权限分配成功！该角色的用户需要重新登录后权限才会生效。')
    dialogVisible.value = false
  } finally {
    submitting.value = false
  }
}
</script>

<style lang="scss" scoped>
.page-title {
  margin-bottom: 20px;
}
</style>
