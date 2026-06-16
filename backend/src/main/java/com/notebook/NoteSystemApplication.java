package com.notebook;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 课堂笔记管理系统启动类
 * @author notebook
 */
@SpringBootApplication
@MapperScan("com.notebook.mapper")
public class NoteSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(NoteSystemApplication.class, args);
        System.out.println("========================================");
        System.out.println("  课堂笔记管理系统启动成功!");
        System.out.println("  访问地址: http://localhost:8080/api");
        System.out.println("========================================");
    }
}
