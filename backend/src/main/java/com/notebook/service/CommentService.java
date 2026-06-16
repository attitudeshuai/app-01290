package com.notebook.service;

import com.notebook.entity.Comment;

import java.util.List;

/**
 * 评论服务接口
 */
public interface CommentService {

    /**
     * 获取笔记的评论列表
     */
    List<Comment> getCommentsByNote(Long noteId);

    /**
     * 发表评论
     */
    void addComment(Comment comment);

    /**
     * 删除评论
     */
    void deleteComment(Long id, Long userId);

    /**
     * 获取教师收到的提问列表
     */
    List<Comment> getQuestionsByTeacher(Long teacherId);

    /**
     * 回复评论/提问
     */
    void replyComment(Long parentId, String content, Long userId);
}
