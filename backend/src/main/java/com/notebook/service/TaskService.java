package com.notebook.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.notebook.dto.TaskDTO;
import com.notebook.entity.Task;
import com.notebook.entity.TaskSubmit;

/**
 * 任务服务接口
 */
public interface TaskService {

    /**
     * 分页查询任务列表(教师)
     */
    IPage<Task> getTaskPage(Integer pageNum, Integer pageSize, Long teacherId, Long courseId, Integer status);

    /**
     * 查询学生的任务列表
     */
    IPage<Task> getStudentTasks(Integer pageNum, Integer pageSize, Long classId, Long userId);

    /**
     * 获取任务详情
     */
    Task getTaskById(Long id);

    /**
     * 创建任务
     */
    void createTask(TaskDTO dto, Long teacherId);

    /**
     * 更新任务
     */
    void updateTask(TaskDTO dto, Long teacherId);

    /**
     * 删除任务
     */
    void deleteTask(Long id, Long teacherId);

    /**
     * 关闭任务
     */
    void closeTask(Long id, Long teacherId);

    /**
     * 提交任务
     */
    void submitTask(Long taskId, Long userId, Long noteId, String content);

    /**
     * 查询任务提交列表
     */
    IPage<TaskSubmit> getTaskSubmits(Integer pageNum, Integer pageSize, Long taskId);
}
