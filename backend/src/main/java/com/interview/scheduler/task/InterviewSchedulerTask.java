package com.interview.scheduler.task;

import com.interview.scheduler.service.InterviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class InterviewSchedulerTask {

    @Autowired
    private InterviewService interviewService;

    @Scheduled(cron = "0 0 * * * ?")
    public void remindUpcomingInterviews() {
        System.out.println("执行面试提醒任务 - " + java.time.LocalDateTime.now());
    }

    @Scheduled(cron = "0 0 10 * * ?")
    public void remindFeedback() {
        System.out.println("执行催评价任务 - " + java.time.LocalDateTime.now());
    }

    @Scheduled(cron = "0 0 9 * * ?")
    public void cancelExpiredConfirmations() {
        System.out.println("执行超时未确认取消任务 - " + java.time.LocalDateTime.now());
        interviewService.cancelExpiredConfirmations();
    }

    @Scheduled(cron = "0 0 8 * * ?")
    public void generateStatistics() {
        System.out.println("生成统计卡点 - " + java.time.LocalDateTime.now());
    }
}
