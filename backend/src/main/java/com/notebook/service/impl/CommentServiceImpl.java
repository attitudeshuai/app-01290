package com.notebook.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.notebook.entity.Comment;
import com.notebook.entity.Note;
import com.notebook.exception.BusinessException;
import com.notebook.mapper.CommentMapper;
import com.notebook.mapper.NoteMapper;
import com.notebook.service.CommentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 评论服务实现类
 */
@Service
public class CommentServiceImpl implements CommentService {

    private static final Logger log = LoggerFactory.getLogger(CommentServiceImpl.class);

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private NoteMapper noteMapper;

    @Override
    public List<Comment> getCommentsByNote(Long noteId) {
        return commentMapper.selectByNoteId(noteId);
    }

    @Override
    @Transactional
    public void addComment(Comment comment) {
        comment.setStatus(1);
        comment.setCreateTime(new Date());
        commentMapper.insert(comment);

        // 更新笔记评论数
        LambdaUpdateWrapper<Note> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Note::getId, comment.getNoteId()).setSql("comment_count = comment_count + 1");
        noteMapper.update(null, wrapper);

        log.info("发表评论: 笔记{}, 用户{}", comment.getNoteId(), comment.getUserId());
    }

    @Override
    @Transactional
    public void deleteComment(Long id, Long userId) {
        Comment comment = commentMapper.selectById(id);
        if (comment == null) {
            throw new BusinessException("评论不存在");
        }
        if (!comment.getUserId().equals(userId)) {
            throw new BusinessException("无权删除此评论");
        }
        comment.setStatus(0);
        commentMapper.updateById(comment);

        // 更新笔记评论数
        LambdaUpdateWrapper<Note> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Note::getId, comment.getNoteId()).setSql("comment_count = comment_count - 1");
        noteMapper.update(null, wrapper);

        log.info("删除评论: {}", id);
    }

    @Override
    public List<Comment> getQuestionsByTeacher(Long teacherId) {
        return commentMapper.selectQuestionsByTeacher(teacherId);
    }

    @Override
    @Transactional
    public void replyComment(Long parentId, String content, Long userId) {
        Comment parent = commentMapper.selectById(parentId);
        if (parent == null) {
            throw new BusinessException("原评论不存在");
        }

        Comment reply = new Comment();
        reply.setNoteId(parent.getNoteId());
        reply.setUserId(userId);
        reply.setContent(content);
        reply.setParentId(parentId);
        reply.setReplyUserId(parent.getUserId());
        reply.setCommentType(1);
        reply.setStatus(1);
        reply.setCreateTime(new Date());
        commentMapper.insert(reply);

        log.info("回复评论: {}", parentId);
    }
}
