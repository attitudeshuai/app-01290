package com.notebook.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.notebook.entity.Chapter;
import com.notebook.entity.Course;
import com.notebook.exception.BusinessException;
import com.notebook.mapper.ChapterMapper;
import com.notebook.mapper.CourseMapper;
import com.notebook.service.CourseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 课程服务实现类
 */
@Service
public class CourseServiceImpl implements CourseService {

    private static final Logger log = LoggerFactory.getLogger(CourseServiceImpl.class);

    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private ChapterMapper chapterMapper;

    @Override
    public IPage<Course> getCoursePage(Integer pageNum, Integer pageSize, String keyword, Long teacherId) {
        Page<Course> page = new Page<>(pageNum, pageSize);
        return courseMapper.selectCoursePage(page, keyword, teacherId);
    }

    @Override
    public List<Course> getAllCourses() {
        return courseMapper.selectAllEnabled();
    }

    @Override
    public List<Course> getTeacherCourses(Long teacherId) {
        return courseMapper.selectByTeacherId(teacherId);
    }

    @Override
    public Course getCourseById(Long id) {
        return courseMapper.selectById(id);
    }

    @Override
    public void addCourse(Course course) {
        course.setStatus(1);
        course.setCreateTime(new Date());
        courseMapper.insert(course);
        log.info("新增课程: {}", course.getCourseName());
    }

    @Override
    public void updateCourse(Course course) {
        course.setUpdateTime(new Date());
        courseMapper.updateById(course);
        log.info("更新课程: {}", course.getId());
    }

    @Override
    public void deleteCourse(Long id) {
        courseMapper.deleteById(id);
        log.info("删除课程: {}", id);
    }

    @Override
    public List<Chapter> getChaptersByCourse(Long courseId) {
        return chapterMapper.selectByCourseId(courseId);
    }

    @Override
    public void addChapter(Chapter chapter) {
        chapter.setCreateTime(new Date());
        chapterMapper.insert(chapter);
        log.info("新增章节: {}", chapter.getChapterName());
    }

    @Override
    public void updateChapter(Chapter chapter) {
        chapterMapper.updateById(chapter);
        log.info("更新章节: {}", chapter.getId());
    }

    @Override
    public void deleteChapter(Long id) {
        chapterMapper.deleteById(id);
        log.info("删除章节: {}", id);
    }
}
