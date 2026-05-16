package com.interview.scheduler;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class InterviewSchedulerApplication {

    public static void main(String[] args) {
        SpringApplication.run(InterviewSchedulerApplication.class, args);
        System.out.println("============================================");
        System.out.println("  面试排期系统启动成功！");
        System.out.println("  端口: 8001");
        System.out.println("  Swagger: http://localhost:8001/swagger-ui.html");
        System.out.println("============================================");
    }
}
