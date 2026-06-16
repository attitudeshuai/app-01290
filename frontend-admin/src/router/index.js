import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { title: '注册' }
  },
  // 管理员路由
  {
    path: '/admin',
    component: () => import('@/layouts/AdminLayout.vue'),
    meta: { requiresAuth: true, role: 1 },
    children: [
      { path: '', redirect: '/admin/users' },
      { path: 'users', component: () => import('@/views/admin/UserManage.vue'), meta: { title: '用户管理' } },
      { path: 'departments', component: () => import('@/views/admin/DepartmentManage.vue'), meta: { title: '院系管理' } },
      { path: 'classes', component: () => import('@/views/admin/ClassManage.vue'), meta: { title: '班级管理' } },
      { path: 'majors', component: () => import('@/views/admin/MajorManage.vue'), meta: { title: '专业管理' } },
      { path: 'courses', component: () => import('@/views/admin/CourseManage.vue'), meta: { title: '课程管理' } },
      { path: 'feedbacks', component: () => import('@/views/admin/FeedbackManage.vue'), meta: { title: '反馈管理' } },
      { path: 'logs', component: () => import('@/views/admin/LogManage.vue'), meta: { title: '日志管理' } },
      { path: 'config', component: () => import('@/views/admin/ConfigManage.vue'), meta: { title: '系统配置' } },
      { path: 'permissions', component: () => import('@/views/admin/PermissionManage.vue'), meta: { title: '权限管理' } }
    ]
  },
  // 督导路由
  {
    path: '/supervisor',
    component: () => import('@/layouts/SupervisorLayout.vue'),
    meta: { requiresAuth: true, role: 2 },
    children: [
      { path: '', redirect: '/supervisor/notes' },
      { path: 'notes', component: () => import('@/views/supervisor/NoteAudit.vue'), meta: { title: '笔记审核' } },
      { path: 'spot-check', component: () => import('@/views/supervisor/SpotCheck.vue'), meta: { title: '抽查笔记' } },
      { path: 'statistics', component: () => import('@/views/supervisor/Statistics.vue'), meta: { title: '数据统计' } },
      { path: 'feedback', component: () => import('@/views/supervisor/Feedback.vue'), meta: { title: '反馈建议' } }
    ]
  },
  // 教师路由
  {
    path: '/teacher',
    component: () => import('@/layouts/TeacherLayout.vue'),
    meta: { requiresAuth: true, role: 3 },
    children: [
      { path: '', redirect: '/teacher/notes' },
      { path: 'notes', component: () => import('@/views/teacher/MyNotes.vue'), meta: { title: '我的笔记' } },
      { path: 'note/edit', component: () => import('@/views/teacher/NoteEdit.vue'), meta: { title: '编辑笔记' } },
      { path: 'student-notes', component: () => import('@/views/teacher/StudentNotes.vue'), meta: { title: '学生笔记' } },
      { path: 'tasks', component: () => import('@/views/teacher/TaskManage.vue'), meta: { title: '任务管理' } },
      { path: 'questions', component: () => import('@/views/teacher/Questions.vue'), meta: { title: '学生提问' } }
    ]
  },
  // 学生路由
  {
    path: '/student',
    component: () => import('@/layouts/StudentLayout.vue'),
    meta: { requiresAuth: true, role: 4 },
    children: [
      { path: '', redirect: '/student/notes' },
      { path: 'notes', component: () => import('@/views/student/BrowseNotes.vue'), meta: { title: '浏览笔记' } },
      { path: 'note/:id', component: () => import('@/views/student/NoteDetail.vue'), meta: { title: '笔记详情' } },
      { path: 'my-notes', component: () => import('@/views/student/MyNotes.vue'), meta: { title: '我的笔记' } },
      { path: 'note/edit', component: () => import('@/views/student/NoteEdit.vue'), meta: { title: '编辑笔记' } },
      { path: 'tasks', component: () => import('@/views/student/MyTasks.vue'), meta: { title: '我的任务' } }
    ]
  },
  // 默认重定向
  {
    path: '/',
    redirect: '/login'
  },
  // 404
  {
    path: '/:pathMatch(.*)*',
    redirect: '/login'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  // 设置页面标题
  document.title = to.meta.title ? `${to.meta.title} - 课堂笔记管理系统` : '课堂笔记管理系统'

  const token = localStorage.getItem('token')
  const user = JSON.parse(localStorage.getItem('user') || 'null')

  // 需要登录的页面
  if (to.meta.requiresAuth) {
    if (!token) {
      next('/login')
      return
    }
    // 检查角色权限
    if (to.meta.role && user?.roleId !== to.meta.role) {
      // 跳转到对应角色的首页
      const roleRoutes = { 1: '/admin', 2: '/supervisor', 3: '/teacher', 4: '/student' }
      next(roleRoutes[user?.roleId] || '/login')
      return
    }
  }

  // 已登录用户访问登录页，跳转到首页
  if (to.path === '/login' && token && user) {
    const roleRoutes = { 1: '/admin', 2: '/supervisor', 3: '/teacher', 4: '/student' }
    next(roleRoutes[user.roleId] || '/login')
    return
  }

  next()
})

export default router
