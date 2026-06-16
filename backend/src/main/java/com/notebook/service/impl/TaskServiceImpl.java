package com.notebook.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.notebook.dto.TaskDTO;
import com.notebook.entity.Task;
import com.notebook.entity.TaskSubmit;
import com.notebook.exception.BusinessException;
import com.notebook.mapper.TaskMapper;
import com.notebook.mapper.TaskSubmitMapper;
import com.notebook.service.TaskService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

/**
 * 任务服务实现类
 */
@Service
public class TaskServiceImpl implements TaskService {

    private static final Logger log = LoggerFactory.getLogger(TaskServiceImpl.class);

    @Autowired
    private TaskMapper taskMapper;

    @Autowired
    private TaskSubmitMapper submitMapper;

    @Override
    public IPage<Task> getTaskPage(Integer pageNum, Integer pageSize, Long teacherId, Long courseId, Integer status) {
        Page<Task> page = new Page<>(pageNum, pageSize);
        return taskMapper.selectTaskPage(page, teacherId, courseId, status);
    }

    @Override
    public IPage<Task> getStudentTasks(Integer pageNum, Integer pageSize, Long classId, Long userId) {
        Page<Task> page = new Page<>(pageNum, pageSize);
        return taskMapper.selectStudentTasks(page, classId, userId);
    }

    @Override
    public Task getTaskById(Long id) {
        return taskMapper.selectTaskById(id);
    }

    @Override
    @Transactional
    public void createTask(TaskDTO dto, Long teacherId) {
        Task task = new Task();
        BeanUtils.copyProperties(dto, task);
        task.setTeacherId(teacherId);
        task.setStatus(1); // 进行中
        task.setCreateTime(new Date());
        taskMapper.insert(task);
        log.info("创建任务: {}, 教师: {}", task.getTaskName(), teacherId);
    }

    @Override
    @Transactional
    public void updateTask(TaskDTO dto, Long teacherId) {
        Task existing = taskMapper.selectById(dto.getId());
        if (existing == null) {
            throw new BusinessException("任务不存在");
        }
        if (!existing.getTeacherId().equals(teacherId)) {
            throw new BusinessException("无权修改此任务");
        }
        Task task = new Task();
        BeanUtils.copyProperties(dto, task);
        task.setUpdateTime(new Date());
        taskMapper.updateById(task);
        log.info("更新任务: {}", dto.getId());
    }

    @Override
    @Transactional
    public void deleteTask(Long id, Long teacherId) {
        Task task = taskMapper.selectById(id);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }
        if (!task.getTeacherId().equals(teacherId)) {
            throw new BusinessException("无权删除此任务");
        }
        taskMapper.deleteById(id);
        log.info("删除任务: {}", id);
    }

    @Override
    @Transactional
    public void closeTask(Long id, Long teacherId) {
        Task task = taskMapper.selectById(id);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }
        if (!task.getTeacherId().equals(teacherId)) {
            throw new BusinessException("无权操作此任务");
        }
        task.setStatus(2); // 已结束
        task.setUpdateTime(new Date());
        taskMapper.updateById(task);
        log.info("关闭任务: {}", id);
    }

    @Override
    @Transactional
    public void submitTask(Long taskId, Long userId, Long noteId, String content) {
        // 检查是否已提交
        LambdaQueryWrapper<TaskSubmit> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TaskSubmit::getTaskId, taskId).eq(TaskSubmit::getUserId, userId);
        if (submitMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("您已提交过此任务");
        }

        Task task = taskMapper.selectById(taskId);
        if (task == null || task.getStatus() != 1) {
            throw new BusinessException("任务不存在或已结束");
        }

        TaskSubmit submit = new TaskSubmit();
        submit.setTaskId(taskId);
        submit.setUserId(userId);
        submit.setNoteId(noteId);
        submit.setContent(content);
        submit.setStatus(1);
        submit.setSubmitTime(new Date());
        submitMapper.insert(submit);
        log.info("提交任务: {}, 用户: {}", taskId, userId);
    }

    @Override
    public IPage<TaskSubmit> getTaskSubmits(Integer pageNum, Integer pageSize, Long taskId) {
        Page<TaskSubmit> page = new Page<>(pageNum, pageSize);
        return submitMapper.selectSubmitPage(page, taskId);
    }
}
