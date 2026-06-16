-- ============================================
-- 课堂笔记管理系统 数据库脚本
-- 适配 MySQL 5.5，避免使用 JSON 类型
-- ============================================

-- 创建数据库（Docker 环境下数据库已由环境变量创建，此处仅作本地使用）
CREATE DATABASE IF NOT EXISTS note_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE note_system;

-- 设置字符集
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ============================================
-- 1. 角色表
-- ============================================
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '角色ID',
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_code VARCHAR(50) NOT NULL COMMENT '角色编码',
    description VARCHAR(200) COMMENT '角色描述',
    status TINYINT DEFAULT 1 COMMENT '状态：0禁用 1启用',
    create_time DATETIME DEFAULT NULL COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='角色表';

-- 初始化角色数据
INSERT INTO sys_role (id, role_name, role_code, description, status, create_time) VALUES
(1, '系统管理员', 'ADMIN', '系统最高权限管理员', 1, NOW()),
(2, '督导', 'SUPERVISOR', '教学督导人员', 1, NOW()),
(3, '教师', 'TEACHER', '授课教师', 1, NOW()),
(4, '学生', 'STUDENT', '在校学生', 1, NOW());

-- ============================================
-- 2. 权限表
-- ============================================
DROP TABLE IF EXISTS sys_permission;
CREATE TABLE sys_permission (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '权限ID',
    perm_name VARCHAR(50) NOT NULL COMMENT '权限名称',
    perm_code VARCHAR(100) NOT NULL COMMENT '权限编码',
    url VARCHAR(200) COMMENT '请求路径',
    parent_id INT DEFAULT 0 COMMENT '父级ID',
    sort_order INT DEFAULT 0 COMMENT '排序',
    perm_type TINYINT DEFAULT 1 COMMENT '类型：1菜单 2按钮',
    icon VARCHAR(50) COMMENT '图标',
    status TINYINT DEFAULT 1 COMMENT '状态：0禁用 1启用'
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='权限表';

-- 初始化权限数据
INSERT INTO sys_permission (id, perm_name, perm_code, url, parent_id, perm_type, sort_order) VALUES
-- 管理员权限
(1, '用户管理', 'admin:user', '/admin/users', 0, 1, 1),
(2, '用户查询', 'admin:user:query', '/admin/users', 1, 2, 1),
(3, '用户新增', 'admin:user:add', '/admin/user', 1, 2, 2),
(4, '用户编辑', 'admin:user:edit', '/admin/user/*', 1, 2, 3),
(5, '用户删除', 'admin:user:delete', '/admin/user/*', 1, 2, 4),
(6, '用户审核', 'admin:user:audit', '/admin/user/*/audit', 1, 2, 5),

(10, '课程管理', 'admin:course', '/admin/courses', 0, 1, 2),
(11, '课程查询', 'admin:course:query', '/admin/courses', 10, 2, 1),
(12, '课程新增', 'admin:course:add', '/admin/course', 10, 2, 2),
(13, '课程编辑', 'admin:course:edit', '/admin/course/*', 10, 2, 3),
(14, '课程删除', 'admin:course:delete', '/admin/course/*', 10, 2, 4),

(20, '反馈管理', 'admin:feedback', '/admin/feedbacks', 0, 1, 3),
(21, '反馈查询', 'admin:feedback:query', '/admin/feedbacks', 20, 2, 1),
(22, '反馈回复', 'admin:feedback:reply', '/admin/feedback/*/reply', 20, 2, 2),

(30, '日志管理', 'admin:log', '/admin/logs', 0, 1, 4),
(31, '日志查询', 'admin:log:query', '/admin/logs', 30, 2, 1),

(40, '系统配置', 'admin:config', '/admin/config', 0, 1, 5),
(41, '配置查询', 'admin:config:query', '/admin/config', 40, 2, 1),
(42, '配置修改', 'admin:config:update', '/admin/config', 40, 2, 2),
(43, '数据备份', 'admin:backup', '/admin/backup', 40, 2, 3),

(50, '权限管理', 'admin:permission', '/admin/permissions', 0, 1, 6),
(51, '权限查询', 'admin:permission:query', '/admin/permissions', 50, 2, 1),
(52, '权限分配', 'admin:permission:assign', '/admin/role/*/permissions', 50, 2, 2),

(60, '院系管理', 'admin:department', '/admin/departments', 0, 1, 7),
(61, '院系查询', 'admin:department:query', '/admin/departments', 60, 2, 1),
(62, '院系新增', 'admin:department:add', '/admin/department', 60, 2, 2),
(63, '院系编辑', 'admin:department:edit', '/admin/department/*', 60, 2, 3),
(64, '院系删除', 'admin:department:delete', '/admin/department/*', 60, 2, 4),

(70, '班级管理', 'admin:class', '/admin/classes', 0, 1, 8),
(71, '班级查询', 'admin:class:query', '/admin/classes', 70, 2, 1),
(72, '班级新增', 'admin:class:add', '/admin/class', 70, 2, 2),
(73, '班级编辑', 'admin:class:edit', '/admin/class/*', 70, 2, 3),
(74, '班级删除', 'admin:class:delete', '/admin/class/*', 70, 2, 4),

(80, '专业管理', 'admin:major', '/admin/majors', 0, 1, 9),
(81, '专业查询', 'admin:major:query', '/admin/majors', 80, 2, 1),
(82, '专业新增', 'admin:major:add', '/admin/major', 80, 2, 2),
(83, '专业编辑', 'admin:major:edit', '/admin/major/*', 80, 2, 3),
(84, '专业删除', 'admin:major:delete', '/admin/major/*', 80, 2, 4),

-- 督导权限
(100, '笔记审核', 'supervisor:note', '/supervisor/notes', 0, 1, 1),
(101, '笔记查询', 'supervisor:note:query', '/supervisor/notes', 100, 2, 1),
(102, '笔记审核', 'supervisor:note:audit', '/supervisor/note/*/audit', 100, 2, 2),

(110, '抽查笔记', 'supervisor:check', '/supervisor/spot-check', 0, 1, 2),
(111, '抽查查询', 'supervisor:check:query', '/supervisor/spot-check', 110, 2, 1),

(120, '数据统计', 'supervisor:statistics', '/supervisor/statistics', 0, 1, 3),
(121, '统计查询', 'supervisor:statistics:query', '/supervisor/statistics', 120, 2, 1),

(130, '反馈建议', 'supervisor:feedback', '/supervisor/feedback', 0, 1, 4),
(131, '反馈提交', 'supervisor:feedback:submit', '/supervisor/feedback', 130, 2, 1),

-- 教师权限
(200, '我的笔记', 'teacher:note', '/teacher/notes', 0, 1, 1),
(201, '笔记查询', 'teacher:note:query', '/teacher/notes', 200, 2, 1),
(202, '笔记发布', 'teacher:note:add', '/teacher/note', 200, 2, 2),
(203, '笔记编辑', 'teacher:note:edit', '/teacher/note/*', 200, 2, 3),
(204, '笔记删除', 'teacher:note:delete', '/teacher/note/*', 200, 2, 4),

(210, '学生笔记', 'teacher:student:note', '/teacher/student-notes', 0, 1, 2),
(211, '学生笔记查询', 'teacher:student:note:query', '/teacher/student-notes', 210, 2, 1),
(212, '学生笔记批阅', 'teacher:student:note:review', '/teacher/student-note/*/review', 210, 2, 2),

(220, '任务管理', 'teacher:task', '/teacher/tasks', 0, 1, 3),
(221, '任务查询', 'teacher:task:query', '/teacher/tasks', 220, 2, 1),
(222, '任务创建', 'teacher:task:add', '/teacher/task', 220, 2, 2),
(223, '任务编辑', 'teacher:task:edit', '/teacher/task/*', 220, 2, 3),
(224, '任务删除', 'teacher:task:delete', '/teacher/task/*', 220, 2, 4),

(230, '学生提问', 'teacher:question', '/teacher/questions', 0, 1, 4),
(231, '提问查询', 'teacher:question:query', '/teacher/questions', 230, 2, 1),
(232, '提问回复', 'teacher:question:reply', '/teacher/question/*/reply', 230, 2, 2),

-- 学生权限
(300, '浏览笔记', 'student:note:browse', '/student/notes', 0, 1, 1),
(301, '笔记查询', 'student:note:query', '/student/notes', 300, 2, 1),
(302, '笔记详情', 'student:note:detail', '/student/note/*', 300, 2, 2),
(303, '笔记点赞', 'student:note:like', '/student/note/*/like', 300, 2, 3),
(304, '笔记收藏', 'student:note:collect', '/student/note/*/collect', 300, 2, 4),

(310, '我的笔记', 'student:my:note', '/student/my-notes', 0, 1, 2),
(311, '我的笔记查询', 'student:my:note:query', '/student/my-notes', 310, 2, 1),
(312, '笔记上传', 'student:my:note:add', '/student/note', 310, 2, 2),
(313, '笔记编辑', 'student:my:note:edit', '/student/note/*', 310, 2, 3),
(314, '笔记删除', 'student:my:note:delete', '/student/note/*', 310, 2, 4),

(320, '我的任务', 'student:task', '/student/tasks', 0, 1, 3),
(321, '任务查询', 'student:task:query', '/student/tasks', 320, 2, 1),
(322, '任务提交', 'student:task:submit', '/student/task/*/submit', 320, 2, 2),

(330, '评论互动', 'student:comment', '/student/comment', 0, 1, 4),
(331, '发表评论', 'student:comment:add', '/student/comment', 330, 2, 1),
(332, '删除评论', 'student:comment:delete', '/student/comment/*', 330, 2, 2);

-- ============================================
-- 3. 角色权限关联表
-- ============================================
DROP TABLE IF EXISTS sys_role_permission;
CREATE TABLE sys_role_permission (
    id INT PRIMARY KEY AUTO_INCREMENT,
    role_id INT NOT NULL COMMENT '角色ID',
    permission_id INT NOT NULL COMMENT '权限ID',
    KEY idx_role_id (role_id),
    KEY idx_permission_id (permission_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='角色权限关联表';

-- 初始化角色权限关联（管理员拥有所有权限）
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 1, id FROM sys_permission WHERE id < 100;

-- 督导权限
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 2, id FROM sys_permission WHERE id >= 100 AND id < 200;

-- 教师权限
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 3, id FROM sys_permission WHERE id >= 200 AND id < 300;

-- 学生权限
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 4, id FROM sys_permission WHERE id >= 300;

-- ============================================
-- 4. 院系表
-- ============================================
DROP TABLE IF EXISTS sys_department;
CREATE TABLE sys_department (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '院系ID',
    dept_name VARCHAR(100) NOT NULL COMMENT '院系名称',
    dept_code VARCHAR(50) COMMENT '院系编码',
    parent_id BIGINT DEFAULT 0 COMMENT '父级ID',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='院系表';

INSERT INTO sys_department (id, dept_name, dept_code, status, create_time) VALUES
(1, '计算机学院', 'CS', 1, NOW()),
(2, '软件学院', 'SE', 1, NOW()),
(3, '信息工程学院', 'IE', 1, NOW());

-- ============================================
-- 5. 班级表
-- ============================================
DROP TABLE IF EXISTS sys_class;
CREATE TABLE sys_class (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '班级ID',
    class_name VARCHAR(100) NOT NULL COMMENT '班级名称',
    class_code VARCHAR(50) COMMENT '班级编码',
    dept_id BIGINT COMMENT '所属院系ID',
    grade VARCHAR(20) COMMENT '年级',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='班级表';

INSERT INTO sys_class (id, class_name, class_code, dept_id, grade, status, create_time) VALUES
(1, '计算机2101班', 'CS2101', 1, '2021', 1, NOW()),
(2, '计算机2102班', 'CS2102', 1, '2021', 1, NOW()),
(3, '软件2101班', 'SE2101', 2, '2021', 1, NOW());

-- ============================================
-- 6. 专业表
-- ============================================
DROP TABLE IF EXISTS sys_major;
CREATE TABLE sys_major (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '专业ID',
    major_name VARCHAR(100) NOT NULL COMMENT '专业名称',
    major_code VARCHAR(50) COMMENT '专业编码',
    dept_id BIGINT COMMENT '所属院系ID',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='专业表';

INSERT INTO sys_major (id, major_name, major_code, dept_id, status, create_time) VALUES
(1, '计算机科学与技术', 'CS', 1, 1, NOW()),
(2, '软件工程', 'SE', 2, 1, NOW()),
(3, '网络工程', 'NE', 1, 1, NOW()),
(4, '信息安全', 'IS', 3, 1, NOW());

-- ============================================
-- 7. 用户表
-- ============================================
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名/账号',
    password VARCHAR(100) NOT NULL COMMENT '密码(MD5加密)',
    real_name VARCHAR(50) COMMENT '真实姓名',
    role_id INT NOT NULL COMMENT '角色ID',
    dept_id BIGINT COMMENT '所属院系ID',
    class_id BIGINT COMMENT '所属班级ID(学生)',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    avatar VARCHAR(200) COMMENT '头像URL',
    status TINYINT DEFAULT 0 COMMENT '状态：0待审核 1正常 2禁用',
    create_time DATETIME DEFAULT NULL COMMENT '创建时间',
    update_time DATETIME DEFAULT NULL COMMENT '更新时间',
    last_login_time DATETIME DEFAULT NULL COMMENT '最后登录时间',
    KEY idx_role_id (role_id),
    KEY idx_dept_id (dept_id),
    KEY idx_class_id (class_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='用户表';

-- 初始化测试用户 (密码均为 123456 的MD5值: e10adc3949ba59abbe56e057f20f883e)
INSERT INTO sys_user (id, username, password, real_name, role_id, dept_id, class_id, status, create_time) VALUES
(1, 'admin', 'e10adc3949ba59abbe56e057f20f883e', '系统管理员', 1, NULL, NULL, 1, NOW()),
(2, 'supervisor', 'e10adc3949ba59abbe56e057f20f883e', '张督导', 2, 1, NULL, 1, NOW()),
(3, 'teacher', 'e10adc3949ba59abbe56e057f20f883e', '李老师', 3, 1, NULL, 1, NOW()),
(4, 'student', 'e10adc3949ba59abbe56e057f20f883e', '王同学', 4, 1, 1, 1, NOW()),
(5, 'student2', 'e10adc3949ba59abbe56e057f20f883e', '赵同学', 4, 1, 1, 1, NOW());

-- ============================================
-- 8. 课程表
-- ============================================
DROP TABLE IF EXISTS course;
CREATE TABLE course (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '课程ID',
    course_code VARCHAR(50) NOT NULL COMMENT '课程编号',
    course_name VARCHAR(100) NOT NULL COMMENT '课程名称',
    major_id BIGINT COMMENT '所属专业ID',
    teacher_id BIGINT COMMENT '授课教师ID',
    credit DECIMAL(3,1) COMMENT '学分',
    hours INT COMMENT '学时',
    description TEXT COMMENT '课程描述',
    status TINYINT DEFAULT 1 COMMENT '状态：0禁用 1启用',
    create_time DATETIME DEFAULT NULL,
    update_time DATETIME DEFAULT NULL,
    KEY idx_teacher_id (teacher_id),
    KEY idx_major_id (major_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='课程表';

INSERT INTO course (id, course_code, course_name, major_id, teacher_id, credit, hours, status, create_time) VALUES
(1, 'CS101', 'Java程序设计', 1, 3, 4.0, 64, 1, NOW()),
(2, 'CS102', '数据结构与算法', 1, 3, 4.0, 64, 1, NOW()),
(3, 'CS103', '数据库原理', 1, 3, 3.0, 48, 1, NOW());

-- ============================================
-- 9. 章节表
-- ============================================
DROP TABLE IF EXISTS chapter;
CREATE TABLE chapter (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '章节ID',
    course_id BIGINT NOT NULL COMMENT '课程ID',
    chapter_name VARCHAR(100) NOT NULL COMMENT '章节名称',
    chapter_no INT COMMENT '章节序号',
    parent_id BIGINT DEFAULT 0 COMMENT '父章节ID',
    sort_order INT DEFAULT 0 COMMENT '排序',
    create_time DATETIME DEFAULT NULL,
    KEY idx_course_id (course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='章节表';

INSERT INTO chapter (id, course_id, chapter_name, chapter_no, sort_order, create_time) VALUES
(1, 1, '第一章 Java概述', 1, 1, NOW()),
(2, 1, '第二章 面向对象基础', 2, 2, NOW()),
(3, 1, '第三章 异常处理', 3, 3, NOW()),
(4, 2, '第一章 绑定论', 1, 1, NOW()),
(5, 2, '第二章 线性表', 2, 2, NOW());

-- ============================================
-- 9. 笔记表
-- ============================================
DROP TABLE IF EXISTS note;
CREATE TABLE note (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '笔记ID',
    title VARCHAR(200) NOT NULL COMMENT '笔记标题',
    content TEXT COMMENT '笔记内容',
    key_points TEXT COMMENT '重难点标注',
    user_id BIGINT NOT NULL COMMENT '创建者ID',
    course_id BIGINT COMMENT '所属课程ID',
    chapter_id BIGINT COMMENT '所属章节ID',
    note_type TINYINT DEFAULT 1 COMMENT '笔记类型：1教师笔记 2学生笔记 3课件 4错题本',
    visibility TINYINT DEFAULT 1 COMMENT '可见范围：1仅自己 2本班 3全年级 4公开',
    attachment_url VARCHAR(500) COMMENT '附件路径',
    status TINYINT DEFAULT 1 COMMENT '状态：0草稿 1已发布 2已下架 3待审核',
    is_excellent TINYINT DEFAULT 0 COMMENT '是否优质笔记：0否 1是',
    view_count INT DEFAULT 0 COMMENT '浏览量',
    like_count INT DEFAULT 0 COMMENT '点赞数',
    comment_count INT DEFAULT 0 COMMENT '评论数',
    score DECIMAL(5,1) COMMENT '评分(教师批阅)',
    teacher_comment VARCHAR(500) COMMENT '教师批注',
    audit_status TINYINT DEFAULT 0 COMMENT '督导审核：0未审核 1通过 2不通过',
    audit_remark VARCHAR(500) COMMENT '审核备注',
    version INT DEFAULT 1 COMMENT '版本号',
    create_time DATETIME DEFAULT NULL,
    update_time DATETIME DEFAULT NULL,
    KEY idx_user_id (user_id),
    KEY idx_course_id (course_id),
    KEY idx_chapter_id (chapter_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='笔记表';

-- 测试笔记数据
INSERT INTO note (id, title, content, key_points, user_id, course_id, chapter_id, note_type, visibility, status, create_time) VALUES
(1, 'Java概述笔记', 'Java是一种面向对象的编程语言...', 'JVM、JDK、JRE的区别', 3, 1, 1, 1, 4, 1, NOW()),
(2, '面向对象学习笔记', '类和对象的概念...', '封装、继承、多态', 3, 1, 2, 1, 4, 1, NOW()),
(3, '我的Java学习心得', '今天学习了Java基础...', NULL, 4, 1, 1, 2, 4, 1, NOW());

-- ============================================
-- 10. 笔记版本历史表
-- ============================================
DROP TABLE IF EXISTS note_version;
CREATE TABLE note_version (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    note_id BIGINT NOT NULL COMMENT '笔记ID',
    title VARCHAR(200) COMMENT '标题',
    content TEXT COMMENT '内容',
    version INT COMMENT '版本号',
    create_time DATETIME DEFAULT NULL,
    KEY idx_note_id (note_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='笔记版本历史表';

-- ============================================
-- 11. 笔记点赞表
-- ============================================
DROP TABLE IF EXISTS note_like;
CREATE TABLE note_like (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    note_id BIGINT NOT NULL COMMENT '笔记ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    create_time DATETIME DEFAULT NULL,
    UNIQUE KEY uk_note_user (note_id, user_id),
    KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='笔记点赞表';

-- ============================================
-- 12. 笔记收藏表
-- ============================================
DROP TABLE IF EXISTS note_collection;
CREATE TABLE note_collection (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    note_id BIGINT NOT NULL COMMENT '笔记ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    create_time DATETIME DEFAULT NULL,
    UNIQUE KEY uk_note_user (note_id, user_id),
    KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='笔记收藏表';

-- ============================================
-- 13. 评论表
-- ============================================
DROP TABLE IF EXISTS comment;
CREATE TABLE comment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '评论ID',
    note_id BIGINT NOT NULL COMMENT '笔记ID',
    user_id BIGINT NOT NULL COMMENT '评论者ID',
    content VARCHAR(1000) NOT NULL COMMENT '评论内容',
    parent_id BIGINT DEFAULT 0 COMMENT '父评论ID(回复)',
    reply_user_id BIGINT COMMENT '被回复用户ID',
    comment_type TINYINT DEFAULT 1 COMMENT '类型：1评论 2提问',
    status TINYINT DEFAULT 1 COMMENT '状态：0删除 1正常',
    create_time DATETIME DEFAULT NULL,
    KEY idx_note_id (note_id),
    KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='评论表';

-- ============================================
-- 14. 任务表
-- ============================================
DROP TABLE IF EXISTS task;
CREATE TABLE task (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '任务ID',
    task_name VARCHAR(200) NOT NULL COMMENT '任务名称',
    task_desc TEXT COMMENT '任务描述',
    course_id BIGINT COMMENT '关联课程ID',
    teacher_id BIGINT NOT NULL COMMENT '创建教师ID',
    class_id BIGINT COMMENT '目标班级ID',
    task_type TINYINT DEFAULT 1 COMMENT '任务类型：1笔记提交 2笔记互评',
    deadline DATETIME COMMENT '截止时间',
    status TINYINT DEFAULT 1 COMMENT '状态：0关闭 1进行中 2已结束',
    create_time DATETIME DEFAULT NULL,
    update_time DATETIME DEFAULT NULL,
    KEY idx_teacher_id (teacher_id),
    KEY idx_course_id (course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='任务表';

INSERT INTO task (id, task_name, task_desc, course_id, teacher_id, class_id, task_type, deadline, status, create_time) VALUES
(1, 'Java第一章笔记提交', '请提交Java概述章节的学习笔记', 1, 3, 1, 1, '2026-02-15 23:59:59', 1, NOW());

-- ============================================
-- 15. 任务提交表
-- ============================================
DROP TABLE IF EXISTS task_submit;
CREATE TABLE task_submit (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    task_id BIGINT NOT NULL COMMENT '任务ID',
    user_id BIGINT NOT NULL COMMENT '提交者ID',
    note_id BIGINT COMMENT '关联笔记ID',
    content TEXT COMMENT '提交内容(互评时为评语)',
    score DECIMAL(3,1) COMMENT '互评分数',
    status TINYINT DEFAULT 1 COMMENT '状态：1已提交 2已批阅',
    submit_time DATETIME DEFAULT NULL,
    UNIQUE KEY uk_task_user (task_id, user_id),
    KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='任务提交表';

-- ============================================
-- 16. 系统日志表
-- ============================================
DROP TABLE IF EXISTS sys_log;
CREATE TABLE sys_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
    user_id BIGINT COMMENT '操作用户ID',
    username VARCHAR(50) COMMENT '用户名',
    operation VARCHAR(100) COMMENT '操作描述',
    method VARCHAR(200) COMMENT '请求方法',
    params TEXT COMMENT '请求参数',
    ip VARCHAR(50) COMMENT 'IP地址',
    log_type TINYINT DEFAULT 1 COMMENT '日志类型：1登录 2操作 3异常',
    result_status TINYINT DEFAULT 1 COMMENT '结果：0失败 1成功',
    error_msg TEXT COMMENT '错误信息',
    execute_time BIGINT COMMENT '执行时长(ms)',
    create_time DATETIME DEFAULT NULL,
    KEY idx_user_id (user_id),
    KEY idx_log_type (log_type),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='系统日志表';

-- ============================================
-- 17. 系统配置表
-- ============================================
DROP TABLE IF EXISTS sys_config;
CREATE TABLE sys_config (
    id INT PRIMARY KEY AUTO_INCREMENT,
    config_key VARCHAR(100) NOT NULL UNIQUE COMMENT '配置键',
    config_value VARCHAR(500) COMMENT '配置值',
    config_desc VARCHAR(200) COMMENT '配置描述',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT NULL,
    update_time DATETIME DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='系统配置表';

INSERT INTO sys_config (config_key, config_value, config_desc, status, create_time) VALUES
('file_upload_path', '/uploads/', '文件上传路径', 1, NOW()),
('backup_path', '/backup/', '备份文件路径', 1, NOW()),
('auto_backup_enabled', '0', '是否开启自动备份', 1, NOW()),
('note_category_rule', 'course', '笔记分类规则：course/chapter/type', 1, NOW()),
('module_note_review', '1', '笔记互评模块开关', 1, NOW()),
('module_task', '1', '任务管理模块开关', 1, NOW());

-- ============================================
-- 18. 督导反馈表
-- ============================================
DROP TABLE IF EXISTS supervisor_feedback;
CREATE TABLE supervisor_feedback (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    supervisor_id BIGINT NOT NULL COMMENT '督导ID',
    feedback_type TINYINT DEFAULT 1 COMMENT '类型：1教学问题 2系统优化',
    title VARCHAR(200) COMMENT '标题',
    content TEXT COMMENT '反馈内容',
    related_course_id BIGINT COMMENT '相关课程ID',
    related_teacher_id BIGINT COMMENT '相关教师ID',
    suggestion TEXT COMMENT '改进建议',
    status TINYINT DEFAULT 0 COMMENT '状态：0待处理 1已处理',
    reply_content TEXT COMMENT '管理员回复',
    reply_time DATETIME COMMENT '回复时间',
    create_time DATETIME DEFAULT NULL,
    KEY idx_supervisor_id (supervisor_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='督导反馈表';

-- ============================================
-- 19. 用户审核申诉表
-- ============================================
DROP TABLE IF EXISTS user_appeal;
CREATE TABLE user_appeal (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '申诉用户ID',
    appeal_type TINYINT DEFAULT 1 COMMENT '类型：1注册驳回申诉 2权限申诉',
    content TEXT COMMENT '申诉内容',
    status TINYINT DEFAULT 0 COMMENT '状态：0待处理 1已处理',
    reply_content TEXT COMMENT '处理结果',
    reply_time DATETIME,
    create_time DATETIME DEFAULT NULL,
    KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='用户申诉表';

-- ============================================
-- 20. 数据备份记录表
-- ============================================
DROP TABLE IF EXISTS backup_record;
CREATE TABLE backup_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    backup_name VARCHAR(200) COMMENT '备份名称',
    backup_path VARCHAR(500) COMMENT '备份文件路径',
    backup_size BIGINT COMMENT '文件大小(字节)',
    backup_type TINYINT DEFAULT 1 COMMENT '类型：1手动 2自动',
    operator_id BIGINT COMMENT '操作人ID',
    status TINYINT DEFAULT 1 COMMENT '状态：0失败 1成功',
    create_time DATETIME DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='数据备份记录表';


-- 恢复外键检查
SET FOREIGN_KEY_CHECKS = 1;
