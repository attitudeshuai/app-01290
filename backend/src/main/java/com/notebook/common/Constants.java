package com.notebook.common;

/**
 * 系统常量定义
 */
public class Constants {

    /** 角色编码 */
    public static final class Role {
        public static final int ADMIN = 1;          // 系统管理员
        public static final int SUPERVISOR = 2;     // 督导
        public static final int TEACHER = 3;        // 教师
        public static final int STUDENT = 4;        // 学生

        public static final String CODE_ADMIN = "ADMIN";
        public static final String CODE_SUPERVISOR = "SUPERVISOR";
        public static final String CODE_TEACHER = "TEACHER";
        public static final String CODE_STUDENT = "STUDENT";
    }

    /** 用户状态 */
    public static final class UserStatus {
        public static final int PENDING = 0;    // 待审核
        public static final int NORMAL = 1;     // 正常
        public static final int DISABLED = 2;   // 禁用
        public static final int REJECTED = 3;   // 已驳回
    }

    /** 笔记类型 */
    public static final class NoteType {
        public static final int TEACHER_NOTE = 1;   // 教师笔记
        public static final int STUDENT_NOTE = 2;   // 学生笔记
        public static final int COURSEWARE = 3;     // 课件
        public static final int ERROR_BOOK = 4;     // 错题本
    }

    /** 笔记可见范围 */
    public static final class Visibility {
        public static final int PRIVATE = 1;        // 仅自己
        public static final int CLASS = 2;          // 本班
        public static final int GRADE = 3;          // 全年级
        public static final int PUBLIC = 4;         // 公开
    }

    /** 笔记状态 */
    public static final class NoteStatus {
        public static final int DRAFT = 0;          // 草稿
        public static final int PUBLISHED = 1;      // 已发布
        public static final int OFFLINE = 2;        // 已下架
        public static final int PENDING = 3;        // 待审核
    }

    /** 任务类型 */
    public static final class TaskType {
        public static final int NOTE_SUBMIT = 1;    // 笔记提交
        public static final int NOTE_REVIEW = 2;    // 笔记互评
    }

    /** 日志类型 */
    public static final class LogType {
        public static final int LOGIN = 1;          // 登录日志
        public static final int OPERATION = 2;      // 操作日志
        public static final int EXCEPTION = 3;      // 异常日志
    }

    /** Token相关 */
    public static final String TOKEN_HEADER = "Authorization";
    public static final String TOKEN_PREFIX = "Bearer ";
}
