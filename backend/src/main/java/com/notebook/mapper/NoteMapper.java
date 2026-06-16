package com.notebook.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.notebook.dto.NoteQueryDTO;
import com.notebook.entity.Note;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 笔记Mapper接口
 */
public interface NoteMapper extends BaseMapper<Note> {

    /**
     * 分页查询笔记列表(带关联信息)
     */
    IPage<Note> selectNotePage(Page<Note> page, @Param("query") NoteQueryDTO query);

    /**
     * 查询笔记详情(带关联信息)
     */
    Note selectNoteById(@Param("id") Long id);

    /**
     * 查询学生可见的笔记(教师笔记+公开笔记)
     */
    IPage<Note> selectVisibleNotes(Page<Note> page, @Param("query") NoteQueryDTO query, 
                                   @Param("userId") Long userId, @Param("classId") Long classId);

    /**
     * 统计教师笔记发布数量(按周/月)
     */
    List<Map<String, Object>> countTeacherNotesByPeriod(@Param("teacherId") Long teacherId, 
                                                         @Param("period") String period);

    /**
     * 统计课程笔记质量分布
     */
    List<Map<String, Object>> countNoteQualityByCourse(@Param("courseId") Long courseId);

    /**
     * 随机抽查学生笔记
     */
    List<Note> selectRandomStudentNotes(@Param("limit") Integer limit);

    /**
     * 获取概览统计
     */
    Map<String, Object> selectOverviewStats();

    /**
     * 获取笔记发布趋势（近30天）
     */
    List<Map<String, Object>> selectNoteTrend();
}
