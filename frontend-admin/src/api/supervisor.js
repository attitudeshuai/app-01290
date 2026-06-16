import request from './request'

// 查看所有笔记
export function getAllNotes(params) {
  return request.get('/supervisor/notes', { params })
}

// 审核笔记
export function auditNote(id, auditStatus, auditRemark) {
  return request.put(`/supervisor/note/${id}/audit`, null, { params: { auditStatus, auditRemark } })
}

// 抽查学生笔记
export function spotCheckNotes(limit) {
  return request.get('/supervisor/spot-check', { params: { limit } })
}

// 统计教师笔记发布频率
export function getTeacherNoteStats(teacherId, period) {
  return request.get('/supervisor/statistics/teacher-notes', { params: { teacherId, period } })
}

// 统计课程笔记质量分布
export function getNoteQualityStats(courseId) {
  return request.get('/supervisor/statistics/note-quality', { params: { courseId } })
}

// 获取概览统计
export function getOverviewStats() {
  return request.get('/supervisor/statistics/overview')
}

// 获取笔记发布趋势
export function getNoteTrend() {
  return request.get('/supervisor/statistics/trend')
}

// 获取教师列表（督导用）
export function getTeachers() {
  return request.get('/supervisor/teachers')
}

// 获取课程列表（督导用）
export function getCourses() {
  return request.get('/supervisor/courses')
}

// 提交反馈
export function submitFeedback(data) {
  return request.post('/supervisor/feedback', data)
}

// 获取我的反馈列表
export function getMyFeedbacks(params) {
  return request.get('/supervisor/feedbacks', { params })
}
