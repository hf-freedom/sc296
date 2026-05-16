package com.interview.scheduler.controller;

import com.interview.scheduler.dto.InterviewerDTO;
import com.interview.scheduler.entity.Interviewer;
import com.interview.scheduler.service.InterviewerService;
import com.interview.scheduler.vo.ResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/interviewers")
public class InterviewerController {

    @Autowired
    private InterviewerService interviewerService;

    @PostMapping
    public ResultVO<Interviewer> create(@Valid @RequestBody InterviewerDTO dto) {
        return ResultVO.success(interviewerService.create(dto));
    }

    @PutMapping("/{id}")
    public ResultVO<Interviewer> update(@PathVariable String id, @Valid @RequestBody InterviewerDTO dto) {
        return ResultVO.success(interviewerService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResultVO<Void> delete(@PathVariable String id) {
        interviewerService.delete(id);
        return ResultVO.success();
    }

    @GetMapping("/{id}")
    public ResultVO<Interviewer> getById(@PathVariable String id) {
        return ResultVO.success(interviewerService.getById(id));
    }

    @GetMapping
    public ResultVO<List<Interviewer>> getAll() {
        return ResultVO.success(interviewerService.getAll());
    }

    @GetMapping("/available")
    public ResultVO<List<Interviewer>> getAvailable(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime,
            @RequestParam(required = false) List<String> expertise) {
        return ResultVO.success(interviewerService.getAvailableInterviewers(startTime, endTime, expertise));
    }
}
