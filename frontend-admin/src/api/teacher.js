import request from './request'

// ==================== 笔记管理 ====================
export function getMyNotes(params) {
  return request.get('/teacher/notes', { params })
}

export function publishNote(data) {
  return request.post('/teacher/note', data)
}

export function updateNote(id, data) {
  return request.put(`/teacher/note/${id}`, data)
}

export function deleteNote(id) {
  return request.delete(`/teacher/note/${id}`)
}

// ==================== 学生笔记管理 ====================
export function getStudentNotes(params) {
  return request.get('/teacher/student-notes', { params })
}

export function reviewStudentNote(id, data) {
  return request.put(`/teacher/student-note/${id}/review`, null, { params: data })
}

// ==================== 任务管理 ====================
export function getTaskList(params) {
  return request.get('/teacher/tasks', { params })
}

export function getTaskById(id) {
  return request.get(`/teacher/task/${id}`)
}

export function createTask(data) {
  return request.post('/teacher/task', data)
}

export function updateTask(id, data) {
  return request.put(`/teacher/task/${id}`, data)
}

export function deleteTask(id) {
  return request.delete(`/teacher/task/${id}`)
}

export function closeTask(id) {
  return request.put(`/teacher/task/${id}/close`)
}

export function getTaskSubmits(id, params) {
  return request.get(`/teacher/task/${id}/submits`, { params })
}

// ==================== 互动答疑 ====================
export function getQuestions() {
  return request.get('/teacher/questions')
}

export function replyQuestion(id, content) {
  return request.post(`/teacher/question/${id}/reply`, null, { params: { content } })
}

// ==================== 课程相关 ====================
export function getMyCourses() {
  return request.get('/teacher/courses')
}

export function getCourseChapters(courseId) {
  return request.get(`/teacher/course/${courseId}/chapters`)
}
