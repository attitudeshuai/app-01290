import request from './request'

// ==================== 用户管理 ====================
export function getUserList(params) {
  return request.get('/admin/users', { params })
}

export function getUserById(id) {
  return request.get(`/admin/user/${id}`)
}

export function addUser(data) {
  return request.post('/admin/user', data)
}

export function updateUser(id, data) {
  return request.put(`/admin/user/${id}`, data)
}

export function deleteUser(id) {
  return request.delete(`/admin/user/${id}`)
}

export function auditUser(id, status, reason) {
  return request.put(`/admin/user/${id}/audit`, null, { params: { status, reason } })
}

export function resetPassword(id, password) {
  return request.put(`/admin/user/${id}/password`, null, { params: { password } })
}

// ==================== 课程管理 ====================
export function getCourseList(params) {
  return request.get('/admin/courses', { params })
}

export function addCourse(data) {
  return request.post('/admin/course', data)
}

export function updateCourse(id, data) {
  return request.put(`/admin/course/${id}`, data)
}

export function deleteCourse(id) {
  return request.delete(`/admin/course/${id}`)
}

// ==================== 章节管理 ====================
export function getChapters(courseId) {
  return request.get(`/admin/course/${courseId}/chapters`)
}

export function addChapter(data) {
  return request.post('/admin/chapter', data)
}

export function updateChapter(id, data) {
  return request.put(`/admin/chapter/${id}`, data)
}

export function deleteChapter(id) {
  return request.delete(`/admin/chapter/${id}`)
}

// ==================== 系统日志 ====================
export function getLogList(params) {
  return request.get('/admin/logs', { params })
}

// ==================== 系统配置 ====================
export function getConfigs() {
  return request.get('/admin/configs')
}

export function updateConfig(key, value) {
  return request.put('/admin/config', null, { params: { key, value } })
}

// ==================== 数据备份 ====================
export function backup() {
  return request.post('/admin/backup')
}

export function getBackupList() {
  return request.get('/admin/backups')
}

export function restore(filename) {
  return request.post('/admin/restore', null, { params: { filename } })
}

export function deleteBackup(filename) {
  return request.delete(`/admin/backup/${filename}`)
}

export function cleanExpiredData(days = 365) {
  return request.post('/admin/clean', null, { params: { days } })
}

// ==================== 督导反馈管理 ====================
export function getFeedbackList(params) {
  return request.get('/admin/feedbacks', { params })
}

export function replyFeedback(id, content) {
  return request.put(`/admin/feedback/${id}/reply`, null, { params: { content } })
}

// ==================== 权限管理 ====================
export function getPermissions() {
  return request.get('/admin/permissions')
}

export function getRolePermissions(roleId) {
  return request.get(`/admin/role/${roleId}/permissions`)
}

export function assignPermissions(roleId, permissionIds) {
  return request.post(`/admin/role/${roleId}/permissions`, permissionIds)
}

// ==================== 院系管理 ====================
export function getDepartmentList() {
  return request.get('/admin/departments')
}

export function addDepartment(data) {
  return request.post('/admin/department', data)
}

export function updateDepartment(id, data) {
  return request.put(`/admin/department/${id}`, data)
}

export function deleteDepartment(id) {
  return request.delete(`/admin/department/${id}`)
}

// ==================== 班级管理 ====================
export function getClassList(deptId) {
  return request.get('/admin/classes', { params: { deptId } })
}

export function addClass(data) {
  return request.post('/admin/class', data)
}

export function updateClass(id, data) {
  return request.put(`/admin/class/${id}`, data)
}

export function deleteClass(id) {
  return request.delete(`/admin/class/${id}`)
}

// ==================== 专业管理 ====================
export function getMajorList(deptId) {
  return request.get('/admin/majors', { params: { deptId } })
}

export function addMajor(data) {
  return request.post('/admin/major', data)
}

export function updateMajor(id, data) {
  return request.put(`/admin/major/${id}`, data)
}

export function deleteMajor(id) {
  return request.delete(`/admin/major/${id}`)
}
