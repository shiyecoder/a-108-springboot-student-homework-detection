package com.homework;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * 学生作业管理和抄袭检测系统 - 主启动类
 *
 * @author homework
 */
@SpringBootApplication
@MapperScan("com.homework.mapper")
@EnableAsync
public class HomeworkSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(HomeworkSystemApplication.class, args);
        System.out.println("============================================");
        System.out.println("  学生作业管理和抄袭检测系统启动成功！");
        System.out.println("  访问地址: http://localhost:8888");
        System.out.println("============================================");
    }
}
