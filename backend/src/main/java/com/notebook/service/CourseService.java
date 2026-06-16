package com.notebook.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.notebook.entity.Chapter;
import com.notebook.entity.Course;

import java.util.List;

/**
 * 课程服务接口
 */
public interface CourseService {

    /**
     * 分页查询课程列表
     */
    IPage<Course> getCoursePage(Integer pageNum, Integer pageSize, String keyword, Long teacherId);

    /**
     * 获取所有启用的课程
     */
    List<Course> getAllCourses();

    /**
     * 获取教师的课程列表
     */
    List<Course> getTeacherCourses(Long teacherId);

    /**
     * 获取课程详情
     */
    Course getCourseById(Long id);

    /**
     * 新增课程
     */
    void addCourse(Course course);

    /**
     * 修改课程
     */
    void updateCourse(Course course);

    /**
     * 删除课程
     */
    void deleteCourse(Long id);

    /**
     * 获取课程的章节列表
     */
    List<Chapter> getChaptersByCourse(Long courseId);

    /**
     * 新增章节
     */
    void addChapter(Chapter chapter);

    /**
     * 修改章节
     */
    void updateChapter(Chapter chapter);

    /**
     * 删除章节
     */
    void deleteChapter(Long id);
}
