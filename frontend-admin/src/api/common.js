import request from './request'

// 获取角色列表
export function getRoles() {
  return request.get('/common/roles')
}

// 获取院系列表
export function getDepartments() {
  return request.get('/common/departments')
}

// 获取院系下的班级
export function getClassesByDept(deptId) {
  return request.get(`/common/department/${deptId}/classes`)
}

// 获取所有班级
export function getAllClasses() {
  return request.get('/common/classes')
}

// 文件上传
export function uploadFile(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/common/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

// 检查功能是否启用
export function isFeatureEnabled(key) {
  return request.get(`/common/feature/${key}`)
}

// 获取多个功能开关状态
export function getFeatures(keys) {
  return request.get('/common/features', { params: { keys: keys.join(',') } })
}

// 获取所有专业
export function getMajors() {
  return request.get('/common/majors')
}

// 获取院系下的专业
export function getMajorsByDept(deptId) {
  return request.get(`/common/department/${deptId}/majors`)
}
