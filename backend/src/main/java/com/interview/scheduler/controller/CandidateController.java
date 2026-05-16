package com.interview.scheduler.controller;

import com.interview.scheduler.dto.CandidateDTO;
import com.interview.scheduler.entity.Candidate;
import com.interview.scheduler.entity.InterviewStage;
import com.interview.scheduler.service.CandidateService;
import com.interview.scheduler.vo.ResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/candidates")
public class CandidateController {

    @Autowired
    private CandidateService candidateService;

    @PostMapping
    public ResultVO<Candidate> create(@Valid @RequestBody CandidateDTO dto) {
        return ResultVO.success(candidateService.create(dto));
    }

    @PutMapping("/{id}")
    public ResultVO<Candidate> update(@PathVariable String id, @Valid @RequestBody CandidateDTO dto) {
        return ResultVO.success(candidateService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResultVO<Void> delete(@PathVariable String id) {
        candidateService.delete(id);
        return ResultVO.success();
    }

    @GetMapping("/{id}")
    public ResultVO<Candidate> getById(@PathVariable String id) {
        return ResultVO.success(candidateService.getById(id));
    }

    @GetMapping
    public ResultVO<List<Candidate>> getAll() {
        return ResultVO.success(candidateService.getAll());
    }

    @GetMapping("/{id}/stages")
    public ResultVO<List<InterviewStage>> getStages(@PathVariable String id) {
        return ResultVO.success(candidateService.getCandidateStages(id));
    }
}
