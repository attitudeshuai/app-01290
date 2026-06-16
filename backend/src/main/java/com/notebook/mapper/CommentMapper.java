package com.notebook.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.notebook.entity.Comment;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 评论Mapper接口
 */
public interface CommentMapper extends BaseMapper<Comment> {

    /**
     * 查询笔记的评论列表(带用户信息)
     */
    List<Comment> selectByNoteId(@Param("noteId") Long noteId);

    /**
     * 查询教师收到的提问列表
     */
    List<Comment> selectQuestionsByTeacher(@Param("teacherId") Long teacherId);
}
