package com.notebook.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.notebook.common.Constants;
import com.notebook.common.Result;
import com.notebook.dto.NoteDTO;
import com.notebook.dto.NoteQueryDTO;
import com.notebook.entity.*;
import com.notebook.exception.BusinessException;
import com.notebook.service.*;
import com.notebook.util.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 学生控制器
 */
@RestController
@RequestMapping("/student")
public class StudentController {

    @Autowired
    private NoteService noteService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private CourseService courseService;

    @Autowired
    private CommentService commentService;

    @Autowired
    private CommonService commonService;

    // ==================== 笔记浏览 ====================

    /**
     * 浏览笔记列表(可见范围内)
     */
    @GetMapping("/notes")
    public Result<IPage<Note>> browseNotes(NoteQueryDTO query) {
        SysUser user = UserContext.getCurrentUser();
        IPage<Note> page = noteService.getVisibleNotes(query, user.getId(), user.getClassId());
        return Result.success(page);
    }

    /**
     * 获取笔记详情
     */
    @GetMapping("/note/{id}")
    public Result<Map<String, Object>> getNoteDetail(@PathVariable Long id) {
        Note note = noteService.getNoteById(id);
        // 增加浏览量
        noteService.incrementViewCount(id);
        
        Long userId = UserContext.getCurrentUserId();
        Map<String, Object> result = new HashMap<>();
        result.put("note", note);
        result.put("isLiked", noteService.isLiked(id, userId));
        result.put("isCollected", noteService.isCollected(id, userId));
        return Result.success(result);
    }

    /**
     * 点赞笔记
     */
    @PostMapping("/note/{id}/like")
    public Result<Void> likeNote(@PathVariable Long id) {
        noteService.likeNote(id, UserContext.getCurrentUserId());
        return Result.success();
    }

    /**
     * 收藏笔记
     */
    @PostMapping("/note/{id}/collect")
    public Result<Void> collectNote(@PathVariable Long id) {
        noteService.collectNote(id, UserContext.getCurrentUserId());
        return Result.success();
    }

    // ==================== 个人笔记管理 ====================

    /**
     * 获取我的笔记列表
     */
    @GetMapping("/my-notes")
    public Result<IPage<Note>> getMyNotes(NoteQueryDTO query) {
        query.setUserId(UserContext.getCurrentUserId());
        IPage<Note> page = noteService.getNotePage(query);
        return Result.success(page);
    }

    /**
     * 上传笔记
     */
    @PostMapping("/note")
    public Result<Void> uploadNote(@RequestBody @Validated NoteDTO dto) {
        dto.setNoteType(Constants.NoteType.STUDENT_NOTE);
        noteService.saveNote(dto, UserContext.getCurrentUserId());
        return Result.success("上传成功", null);
    }

    /**
     * 编辑笔记
     */
    @PutMapping("/note/{id}")
    public Result<Void> updateNote(@PathVariable Long id, @RequestBody @Validated NoteDTO dto) {
        dto.setId(id);
        noteService.updateNote(dto, UserContext.getCurrentUserId());
        return Result.success("更新成功", null);
    }

    /**
     * 删除笔记
     */
    @DeleteMapping("/note/{id}")
    public Result<Void> deleteNote(@PathVariable Long id) {
        noteService.deleteNote(id, UserContext.getCurrentUserId());
        return Result.success("删除成功", null);
    }

    // ==================== 学习互动 ====================

    /**
     * 获取笔记评论列表
     */
    @GetMapping("/note/{noteId}/comments")
    public Result<List<Comment>> getComments(@PathVariable Long noteId) {
        List<Comment> comments = commentService.getCommentsByNote(noteId);
        return Result.success(comments);
    }

    /**
     * 发表评论/提问
     */
    @PostMapping("/comment")
    public Result<Void> addComment(@RequestBody Comment comment) {
        // 如果是评论类型（非提问），检查互评模块开关
        if (comment.getCommentType() == null || comment.getCommentType() == 1) {
            if (!commonService.isFeatureEnabled("module_note_review")) {
                throw new BusinessException("笔记互评模块已关闭");
            }
        }
        comment.setUserId(UserContext.getCurrentUserId());
        commentService.addComment(comment);
        return Result.success("发表成功", null);
    }

    /**
     * 删除评论
     */
    @DeleteMapping("/comment/{id}")
    public Result<Void> deleteComment(@PathVariable Long id) {
        commentService.deleteComment(id, UserContext.getCurrentUserId());
        return Result.success("删除成功", null);
    }

    // ==================== 任务相关 ====================

    /**
     * 获取我的任务列表
     */
    @GetMapping("/tasks")
    public Result<IPage<Task>> getMyTasks(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        SysUser user = UserContext.getCurrentUser();
        IPage<Task> page = taskService.getStudentTasks(pageNum, pageSize, user.getClassId(), user.getId());
        return Result.success(page);
    }

    /**
     * 提交任务
     */
    @PostMapping("/task/{id}/submit")
    public Result<Void> submitTask(@PathVariable Long id,
                                   @RequestParam(required = false) Long noteId,
                                   @RequestParam(required = false) String content) {
        if (!commonService.isFeatureEnabled("module_task")) {
            throw new BusinessException("任务管理模块已关闭");
        }
        taskService.submitTask(id, UserContext.getCurrentUserId(), noteId, content);
        return Result.success("提交成功", null);
    }

    // ==================== 个人数据统计 ====================

    /**
     * 获取个人统计数据
     */
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics() {
        Long userId = UserContext.getCurrentUserId();
        NoteQueryDTO query = new NoteQueryDTO();
        query.setUserId(userId);
        query.setPageNum(1);
        query.setPageSize(1);
        
        IPage<Note> notePage = noteService.getNotePage(query);
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("noteCount", notePage.getTotal());
        // 可以添加更多统计数据
        return Result.success(stats);
    }

    // ==================== 课程相关 ====================

    /**
     * 获取所有课程
     */
    @GetMapping("/courses")
    public Result<List<Course>> getAllCourses() {
        List<Course> courses = courseService.getAllCourses();
        return Result.success(courses);
    }

    /**
     * 获取课程章节
     */
    @GetMapping("/course/{courseId}/chapters")
    public Result<List<Chapter>> getChapters(@PathVariable Long courseId) {
        List<Chapter> chapters = courseService.getChaptersByCourse(courseId);
        return Result.success(chapters);
    }
}
