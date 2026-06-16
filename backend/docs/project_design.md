# 课堂笔记管理系统 - 设计文档

## 一、系统架构

```mermaid
flowchart TD
    subgraph 前端["前端 (Vue 3 + Element Plus)"]
        A[登录/注册页面]
        B[管理员模块]
        C[督导模块]
        D[教师模块]
        E[学生模块]
    end
    
    subgraph 后端["后端 (Spring Boot 2.3.9)"]
        F[Controller层]
        G[Service层]
        H[Mapper层]
        I[安全过滤器]
    end
    
    subgraph 数据库["数据库 (MySQL 5.5)"]
        J[(用户表)]
        K[(角色权限表)]
        L[(笔记表)]
        M[(课程表)]
        N[(任务表)]
        O[(日志表)]
    end
    
    A --> F
    B --> F
    C --> F
    D --> F
    E --> F
    F --> I
    I --> G
    G --> H
    H --> J
    H --> K
    H --> L
    H --> M
    H --> N
    H --> O
```

## 二、ER 图

```mermaid
erDiagram
    USER ||--o{ NOTE : creates
    USER ||--o{ TASK : creates
    USER ||--o{ COMMENT : writes
    USER }|--|| ROLE : has
    ROLE ||--o{ ROLE_PERMISSION : has
    PERMISSION ||--o{ ROLE_PERMISSION : belongs
    COURSE ||--o{ NOTE : contains
    COURSE ||--o{ CHAPTER : has
    NOTE ||--o{ COMMENT : has
    NOTE ||--o{ NOTE_LIKE : has
    NOTE ||--o{ NOTE_COLLECTION : has
    TASK ||--o{ TASK_SUBMIT : has
    CLASS ||--o{ USER : contains
    
    USER {
        bigint id PK
        varchar username
        varchar password
        varchar real_name
        int role_id FK
        bigint class_id FK
        varchar phone
        varchar email
        int status
        datetime create_time
    }
    
    ROLE {
        int id PK
        varchar role_name
        varchar role_code
        varchar description
    }
    
    PERMISSION {
        int id PK
        varchar perm_name
        varchar perm_code
        varchar url
        int parent_id
    }
    
    COURSE {
        bigint id PK
        varchar course_code
        varchar course_name
        varchar major
        bigint teacher_id FK
        int status
    }
    
    CHAPTER {
        bigint id PK
        bigint course_id FK
        varchar chapter_name
        int sort_order
    }
    
    NOTE {
        bigint id PK
        varchar title
        text content
        varchar key_points
        bigint user_id FK
        bigint course_id FK
        bigint chapter_id FK
        int note_type
        int visibility
        varchar attachment_url
        int status
        int view_count
        int like_count
        datetime create_time
    }
    
    TASK {
        bigint id PK
        varchar task_name
        bigint course_id FK
        bigint teacher_id FK
        int task_type
        datetime deadline
        int status
    }
    
    SYSTEM_LOG {
        bigint id PK
        bigint user_id FK
        varchar operation
        varchar method
        varchar params
        varchar ip
        int log_type
        datetime create_time
    }
```

## 三、接口清单

### 3.1 认证模块 (AuthController)
| 方法 | 路径 | 描述 |
|------|------|------|
| POST | /api/auth/login | 用户登录 |
| POST | /api/auth/register | 用户注册 |
| POST | /api/auth/logout | 退出登录 |
| GET | /api/auth/info | 获取当前用户信息 |

### 3.2 管理员模块 (AdminController)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/admin/users | 用户列表(分页) |
| POST | /api/admin/user | 新增用户 |
| PUT | /api/admin/user/{id} | 修改用户 |
| DELETE | /api/admin/user/{id} | 删除用户 |
| PUT | /api/admin/user/{id}/audit | 审核用户 |
| GET | /api/admin/logs | 系统日志列表 |
| GET | /api/admin/courses | 课程管理 |
| POST | /api/admin/backup | 数据备份 |
| GET | /api/admin/config | 系统配置 |
| PUT | /api/admin/config | 更新配置 |

### 3.3 督导模块 (SupervisorController)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/supervisor/notes | 查看所有笔记 |
| PUT | /api/supervisor/note/{id}/audit | 审核笔记 |
| GET | /api/supervisor/statistics | 教学数据统计 |
| POST | /api/supervisor/feedback | 提交反馈建议 |
| GET | /api/supervisor/spot-check | 抽查学生笔记 |

### 3.4 教师模块 (TeacherController)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/teacher/notes | 我的笔记列表 |
| POST | /api/teacher/note | 发布笔记 |
| PUT | /api/teacher/note/{id} | 编辑笔记 |
| DELETE | /api/teacher/note/{id} | 删除笔记 |
| GET | /api/teacher/student-notes | 学生笔记列表 |
| PUT | /api/teacher/student-note/{id}/review | 批阅学生笔记 |
| GET | /api/teacher/tasks | 任务列表 |
| POST | /api/teacher/task | 创建任务 |
| GET | /api/teacher/task/{id}/statistics | 任务统计 |
| GET | /api/teacher/questions | 学生提问列表 |
| POST | /api/teacher/question/{id}/reply | 回复提问 |

### 3.5 学生模块 (StudentController)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/student/notes | 浏览笔记 |
| GET | /api/student/note/{id} | 笔记详情 |
| POST | /api/student/note/{id}/collect | 收藏笔记 |
| POST | /api/student/note/{id}/like | 点赞笔记 |
| GET | /api/student/my-notes | 我的笔记 |
| POST | /api/student/note | 上传笔记 |
| PUT | /api/student/note/{id} | 编辑笔记 |
| DELETE | /api/student/note/{id} | 删除笔记 |
| POST | /api/student/comment | 发表评论 |
| GET | /api/student/tasks | 我的任务 |
| POST | /api/student/task/{id}/submit | 提交任务 |
| GET | /api/student/statistics | 个人数据统计 |

## 四、UI/UX 规范

### 4.1 色彩规范
- 主色调: #409EFF (Element Plus 默认蓝)
- 成功色: #67C23A
- 警告色: #E6A23C
- 危险色: #F56C6C
- 信息色: #909399
- 背景色: #F5F7FA
- 卡片背景: #FFFFFF
- 边框色: #EBEEF5

### 4.2 字体规范
- 主字体: "Helvetica Neue", Helvetica, "PingFang SC", "Hiragino Sans GB", "Microsoft YaHei", Arial, sans-serif
- 标题字号: 20px / 18px / 16px
- 正文字号: 14px
- 辅助文字: 12px

### 4.3 间距规范
- 页面边距: 20px
- 卡片内边距: 20px
- 元素间距: 16px / 12px / 8px
- 按钮圆角: 4px
- 卡片圆角: 8px
- 卡片阴影: 0 2px 12px 0 rgba(0, 0, 0, 0.1)

### 4.4 交互规范
- 按钮 Hover: 透明度 0.8 或颜色加深
- Loading 状态: 使用 Element Plus 的 v-loading
- 操作反馈: ElMessage 提示成功/失败
- 表格分页: 每页 10/20/50 条可选
- 表单校验: 实时校验 + 提交校验
