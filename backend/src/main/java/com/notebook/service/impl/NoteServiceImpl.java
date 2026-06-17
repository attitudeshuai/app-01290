package com.notebook.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.notebook.dto.NoteDTO;
import com.notebook.dto.NoteQueryDTO;
import com.notebook.entity.Note;
import com.notebook.entity.NoteCollection;
import com.notebook.entity.NoteLike;
import com.notebook.exception.BusinessException;
import com.notebook.mapper.NoteCollectionMapper;
import com.notebook.mapper.NoteLikeMapper;
import com.notebook.mapper.NoteMapper;
import com.notebook.service.NoteService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 笔记服务实现类
 */
@Service
public class NoteServiceImpl implements NoteService {

    private static final Logger log = LoggerFactory.getLogger(NoteServiceImpl.class);

    @Autowired
    private NoteMapper noteMapper;

    @Autowired
    private NoteLikeMapper likeMapper;

    @Autowired
    private NoteCollectionMapper collectionMapper;

    @Override
    public IPage<Note> getNotePage(NoteQueryDTO query) {
        Page<Note> page = new Page<>(query.getPageNum(), query.getPageSize());
        return noteMapper.selectNotePage(page, query);
    }

    @Override
    public IPage<Note> getVisibleNotes(NoteQueryDTO query, Long userId, Long classId) {
        Page<Note> page = new Page<>(query.getPageNum(), query.getPageSize());
        return noteMapper.selectVisibleNotes(page, query, userId, classId);
    }

    @Override
    public Note getNoteById(Long id) {
        return noteMapper.selectNoteById(id);
    }

    @Override
    @Transactional
    public void saveNote(NoteDTO dto, Long userId) {
        Note note = new Note();
        BeanUtils.copyProperties(dto, note);
        note.setUserId(userId);
        note.setViewCount(0);
        note.setLikeCount(0);
        note.setCommentCount(0);
        note.setVersion(1);
        note.setCreateTime(new Date());
        noteMapper.insert(note);
        log.info("保存笔记: {}, 用户: {}", note.getTitle(), userId);
    }

    @Override
    @Transactional
    public void updateNote(NoteDTO dto, Long userId) {
        Note existing = noteMapper.selectById(dto.getId());
        if (existing == null) {
            throw new BusinessException("笔记不存在");
        }
        if (!existing.getUserId().equals(userId)) {
            throw new BusinessException("无权修改此笔记");
        }
        Note note = new Note();
        BeanUtils.copyProperties(dto, note);
        note.setVersion(existing.getVersion() + 1);
        note.setUpdateTime(new Date());
        noteMapper.updateById(note);
        log.info("更新笔记: {}", dto.getId());
    }

    @Override
    @Transactional
    public void deleteNote(Long id, Long userId) {
        Note note = noteMapper.selectById(id);
        if (note == null) {
            throw new BusinessException("笔记不存在");
        }
        if (!note.getUserId().equals(userId)) {
            throw new BusinessException("无权删除此笔记");
        }
        noteMapper.deleteById(id);
        log.info("删除笔记: {}", id);
    }

    @Override
    @Transactional
    public void likeNote(Long noteId, Long userId) {
        // 检查是否已点赞
        LambdaQueryWrapper<NoteLike> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NoteLike::getNoteId, noteId).eq(NoteLike::getUserId, userId);
        NoteLike existing = likeMapper.selectOne(wrapper);

        if (existing != null) {
            // 取消点赞
            likeMapper.deleteById(existing.getId());
            // 减少点赞数
            LambdaUpdateWrapper<Note> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(Note::getId, noteId).setSql("like_count = like_count + 1");
            noteMapper.update(null, updateWrapper);
        } else {
            // 点赞
            NoteLike like = new NoteLike();
            like.setNoteId(noteId);
            like.setUserId(userId);
            like.setCreateTime(new Date());
            likeMapper.insert(like);
            // 增加点赞数
            LambdaUpdateWrapper<Note> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(Note::getId, noteId).setSql("like_count = like_count + 1");
            noteMapper.update(null, updateWrapper);
        }
    }

    @Override
    @Transactional
    public void collectNote(Long noteId, Long userId) {
        // 检查是否已收藏
        LambdaQueryWrapper<NoteCollection> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NoteCollection::getNoteId, noteId).eq(NoteCollection::getUserId, userId);
        NoteCollection existing = collectionMapper.selectOne(wrapper);

        if (existing != null) {
            // 取消收藏
            collectionMapper.deleteById(existing.getId());
        } else {
            // 收藏
            NoteCollection collection = new NoteCollection();
            collection.setNoteId(noteId);
            collection.setUserId(userId);
            collection.setCreateTime(new Date());
            collectionMapper.insert(collection);
        }
    }

    @Override
    @Transactional
    public void reviewNote(Long noteId, Double score, String comment, Integer isExcellent) {
        Note note = noteMapper.selectById(noteId);
        if (note == null) {
            throw new BusinessException("笔记不存在");
        }
        note.setScore(score != null ? BigDecimal.valueOf(score) : null);
        note.setTeacherComment(comment);
        note.setIsExcellent(isExcellent != null ? isExcellent : 0);
        note.setUpdateTime(new Date());
        noteMapper.updateById(note);
        log.info("批阅笔记: {}, 评分: {}", noteId, score);
    }

    @Override
    @Transactional
    public void auditNote(Long noteId, Integer auditStatus, String auditRemark) {
        Note note = noteMapper.selectById(noteId);
        if (note == null) {
            throw new BusinessException("笔记不存在");
        }
        note.setAuditStatus(auditStatus);
        note.setAuditRemark(auditRemark);
        note.setUpdateTime(new Date());
        noteMapper.updateById(note);
        log.info("督导审核笔记: {}, 状态: {}", noteId, auditStatus);
    }

    @Override
    public List<Note> spotCheckNotes(Integer limit) {
        return noteMapper.selectRandomStudentNotes(limit != null ? limit : 10);
    }

    @Override
    public List<Map<String, Object>> countTeacherNotes(Long teacherId, String period) {
        return noteMapper.countTeacherNotesByPeriod(teacherId, period);
    }

    @Override
    public List<Map<String, Object>> countNoteQuality(Long courseId) {
        return noteMapper.countNoteQualityByCourse(courseId);
    }

    @Override
    public Map<String, Object> getOverviewStats() {
        return noteMapper.selectOverviewStats();
    }

    @Override
    public List<Map<String, Object>> getNoteTrend() {
        return noteMapper.selectNoteTrend();
    }

    @Override
    public void incrementViewCount(Long noteId) {
        LambdaUpdateWrapper<Note> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Note::getId, noteId).setSql("view_count = view_count + 1");
        noteMapper.update(null, wrapper);
    }

    @Override
    public boolean isLiked(Long noteId, Long userId) {
        LambdaQueryWrapper<NoteLike> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NoteLike::getNoteId, noteId).eq(NoteLike::getUserId, userId);
        return likeMapper.selectCount(wrapper) > 0;
    }

    @Override
    public boolean isCollected(Long noteId, Long userId) {
        LambdaQueryWrapper<NoteCollection> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NoteCollection::getNoteId, noteId).eq(NoteCollection::getUserId, userId);
        return collectionMapper.selectCount(wrapper) > 0;
    }
}
