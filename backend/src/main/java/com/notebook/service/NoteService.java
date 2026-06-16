package com.notebook.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.notebook.dto.NoteDTO;
import com.notebook.dto.NoteQueryDTO;
import com.notebook.entity.Note;

import java.util.List;
import java.util.Map;

/**
 * 笔记服务接口
 */
public interface NoteService {

    /**
     * 分页查询笔记列表
     */
    IPage<Note> getNotePage(NoteQueryDTO query);

    /**
     * 查询学生可见的笔记
     */
    IPage<Note> getVisibleNotes(NoteQueryDTO query, Long userId, Long classId);

    /**
     * 获取笔记详情
     */
    Note getNoteById(Long id);

    /**
     * 发布/保存笔记
     */
    void saveNote(NoteDTO dto, Long userId);

    /**
     * 更新笔记
     */
    void updateNote(NoteDTO dto, Long userId);

    /**
     * 删除笔记
     */
    void deleteNote(Long id, Long userId);

    /**
     * 点赞笔记
     */
    void likeNote(Long noteId, Long userId);

    /**
     * 收藏笔记
     */
    void collectNote(Long noteId, Long userId);

    /**
     * 教师批阅学生笔记
     */
    void reviewNote(Long noteId, Double score, String comment, Integer isExcellent);

    /**
     * 督导审核笔记
     */
    void auditNote(Long noteId, Integer auditStatus, String auditRemark);

    /**
     * 随机抽查学生笔记
     */
    List<Note> spotCheckNotes(Integer limit);

    /**
     * 统计教师笔记发布数量
     */
    List<Map<String, Object>> countTeacherNotes(Long teacherId, String period);

    /**
     * 统计课程笔记质量分布
     */
    List<Map<String, Object>> countNoteQuality(Long courseId);

    /**
     * 获取概览统计
     */
    Map<String, Object> getOverviewStats();

    /**
     * 获取笔记发布趋势
     */
    List<Map<String, Object>> getNoteTrend();

    /**
     * 增加浏览量
     */
    void incrementViewCount(Long noteId);

    /**
     * 检查用户是否已点赞
     */
    boolean isLiked(Long noteId, Long userId);

    /**
     * 检查用户是否已收藏
     */
    boolean isCollected(Long noteId, Long userId);
}
