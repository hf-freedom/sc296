package com.interview.scheduler.controller;

import com.interview.scheduler.dto.InterviewFeedbackDTO;
import com.interview.scheduler.dto.RescheduleInterviewDTO;
import com.interview.scheduler.dto.ScheduleInterviewDTO;
import com.interview.scheduler.entity.Interview;
import com.interview.scheduler.entity.Interviewer;
import com.interview.scheduler.service.InterviewService;
import com.interview.scheduler.vo.InterviewDetailVO;
import com.interview.scheduler.vo.ResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/interviews")
public class InterviewController {

    @Autowired
    private InterviewService interviewService;

    @PostMapping("/schedule")
    public ResultVO<Interview> schedule(@Valid @RequestBody ScheduleInterviewDTO dto) {
        return ResultVO.success(interviewService.schedule(dto));
    }

    @PutMapping("/{id}/reschedule")
    public ResultVO<InterviewDetailVO> reschedule(@PathVariable String id, @Valid @RequestBody RescheduleInterviewDTO dto) {
        Interview interview = interviewService.reschedule(id, dto);
        return ResultVO.success(interviewService.getDetailById(id));
    }

    @PutMapping("/{id}/cancel-by-interviewer")
    public ResultVO<Void> cancelByInterviewer(
            @PathVariable String id,
            @RequestParam String interviewerId,
            @RequestParam(required = false) String reason) {
        interviewService.cancelByInterviewer(id, interviewerId, reason);
        return ResultVO.success();
    }

    @GetMapping("/{id}/alternative-interviewers")
    public ResultVO<List<Interviewer>> getAlternativeInterviewers(
            @PathVariable String id,
            @RequestParam String excludedInterviewerId) {
        return ResultVO.success(interviewService.getAlternativeInterviewers(id, excludedInterviewerId));
    }

    @PutMapping("/{id}/confirm")
    public ResultVO<Void> confirmByCandidate(@PathVariable String id) {
        interviewService.confirmByCandidate(id);
        return ResultVO.success();
    }

    @PutMapping("/{id}/reject")
    public ResultVO<Void> rejectByCandidate(
            @PathVariable String id,
            @RequestParam(required = false) String reason) {
        interviewService.rejectByCandidate(id, reason);
        return ResultVO.success();
    }

    @PutMapping("/{id}/feedback")
    public ResultVO<Void> submitFeedback(
            @PathVariable String id,
            @Valid @RequestBody InterviewFeedbackDTO dto) {
        interviewService.submitFeedback(id, dto);
        return ResultVO.success();
    }

    @GetMapping("/{id}")
    public ResultVO<Interview> getById(@PathVariable String id) {
        return ResultVO.success(interviewService.getById(id));
    }

    @GetMapping("/{id}/detail")
    public ResultVO<InterviewDetailVO> getDetailById(@PathVariable String id) {
        return ResultVO.success(interviewService.getDetailById(id));
    }

    @GetMapping
    public ResultVO<List<InterviewDetailVO>> getAll() {
        return ResultVO.success(interviewService.getAllDetails());
    }

    @GetMapping("/candidate/{candidateId}")
    public ResultVO<List<Interview>> getByCandidateId(@PathVariable String candidateId) {
        return ResultVO.success(interviewService.getByCandidateId(candidateId));
    }

    @GetMapping("/interviewer/{interviewerId}")
    public ResultVO<List<Interview>> getByInterviewerId(@PathVariable String interviewerId) {
        return ResultVO.success(interviewService.getByInterviewerId(interviewerId));
    }
}
