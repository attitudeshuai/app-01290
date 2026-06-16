import request from './request'

// ==================== 笔记浏览 ====================
export function browseNotes(params) {
  return request.get('/student/notes', { params })
}

export function getNoteDetail(id) {
  return request.get(`/student/note/${id}`)
}

export function likeNote(id) {
  return request.post(`/student/note/${id}/like`)
}

export function collectNote(id) {
  return request.post(`/student/note/${id}/collect`)
}

// ==================== 个人笔记管理 ====================
export function getMyNotes(params) {
  return request.get('/student/my-notes', { params })
}

export function uploadNote(data) {
  return request.post('/student/note', data)
}

export function updateNote(id, data) {
  return request.put(`/student/note/${id}`, data)
}

export function deleteNote(id) {
  return request.delete(`/student/note/${id}`)
}

// ==================== 评论互动 ====================
export function getComments(noteId) {
  return request.get(`/student/note/${noteId}/comments`)
}

export function addComment(data) {
  return request.post('/student/comment', data)
}

export function deleteComment(id) {
  return request.delete(`/student/comment/${id}`)
}

// ==================== 任务相关 ====================
export function getMyTasks(params) {
  return request.get('/student/tasks', { params })
}

export function submitTask(id, data) {
  return request.post(`/student/task/${id}/submit`, null, { params: data })
}

// ==================== 统计数据 ====================
export function getStatistics() {
  return request.get('/student/statistics')
}

// ==================== 课程相关 ====================
export function getAllCourses() {
  return request.get('/student/courses')
}

export function getCourseChapters(courseId) {
  return request.get(`/student/course/${courseId}/chapters`)
}
