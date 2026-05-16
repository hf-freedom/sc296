package com.interview.scheduler.controller;

import com.interview.scheduler.service.StatisticsService;
import com.interview.scheduler.vo.ResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    @GetMapping("/dashboard")
    public ResultVO<Map<String, Object>> getDashboardStats() {
        return ResultVO.success(statisticsService.getDashboardStats());
    }

    @GetMapping("/trends")
    public ResultVO<Map<String, Object>> getInterviewTrends(
            @RequestParam(defaultValue = "7") int days) {
        return ResultVO.success(statisticsService.getInterviewTrends(days));
    }

    @GetMapping("/positions")
    public ResultVO<List<Map<String, Object>>> getPositionStats() {
        return ResultVO.success(statisticsService.getPositionStats());
    }

    @GetMapping("/interviewers")
    public ResultVO<List<Map<String, Object>>> getInterviewerStats() {
        return ResultVO.success(statisticsService.getInterviewerStats());
    }
}
