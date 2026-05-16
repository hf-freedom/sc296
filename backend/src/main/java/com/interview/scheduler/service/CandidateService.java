package com.interview.scheduler.service;

import com.interview.scheduler.common.StatusEnum;
import com.interview.scheduler.dto.CandidateDTO;
import com.interview.scheduler.entity.Candidate;
import com.interview.scheduler.entity.InterviewStage;
import com.interview.scheduler.entity.Position;
import com.interview.scheduler.repository.CandidateRepository;
import com.interview.scheduler.repository.InterviewStageRepository;
import com.interview.scheduler.repository.PositionRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class CandidateService {

    @Autowired
    private CandidateRepository candidateRepository;

    @Autowired
    private PositionRepository positionRepository;

    @Autowired
    private InterviewStageRepository interviewStageRepository;

    public Candidate create(CandidateDTO dto) {
        Position position = positionRepository.findById(dto.getPositionId())
                .orElseThrow(() -> new RuntimeException("岗位不存在"));

        Candidate candidate = new Candidate();
        BeanUtils.copyProperties(dto, candidate);
        candidate.setId(UUID.randomUUID().toString());
        candidate.setStatus(StatusEnum.CandidateStatus.PENDING.name());
        candidate.setCreatedAt(LocalDateTime.now());
        candidate.setUpdatedAt(LocalDateTime.now());
        candidate = candidateRepository.save(candidate);

        generateInterviewStages(candidate, position);

        candidate.setStatus(StatusEnum.CandidateStatus.IN_PROGRESS.name());
        candidate.setUpdatedAt(LocalDateTime.now());
        return candidateRepository.save(candidate);
    }

    private void generateInterviewStages(Candidate candidate, Position position) {
        List<String> stageNames = position.getInterviewStageNames();
        if (stageNames == null || stageNames.isEmpty()) {
            stageNames = List.of("初面", "复面", "终面");
        }

        for (int i = 0; i < stageNames.size(); i++) {
            InterviewStage stage = new InterviewStage();
            stage.setId(UUID.randomUUID().toString());
            stage.setCandidateId(candidate.getId());
            stage.setPositionId(position.getId());
            stage.setStageName(stageNames.get(i));
            stage.setStageOrder(i + 1);
            stage.setStatus(StatusEnum.StageStatus.PENDING.name());
            stage.setCreatedAt(LocalDateTime.now());
            stage.setUpdatedAt(LocalDateTime.now());
            interviewStageRepository.save(stage);
        }
    }

    public Candidate update(String id, CandidateDTO dto) {
        Candidate candidate = candidateRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("候选人不存在"));
        BeanUtils.copyProperties(dto, candidate);
        candidate.setUpdatedAt(LocalDateTime.now());
        return candidateRepository.save(candidate);
    }

    public void delete(String id) {
        Candidate candidate = candidateRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("候选人不存在"));
        candidate.setStatus(StatusEnum.CandidateStatus.CANCELLED.name());
        candidate.setUpdatedAt(LocalDateTime.now());
        candidateRepository.save(candidate);
    }

    public Candidate getById(String id) {
        return candidateRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("候选人不存在"));
    }

    public List<Candidate> getAll() {
        return candidateRepository.findAll();
    }

    public List<InterviewStage> getCandidateStages(String candidateId) {
        return interviewStageRepository.findByCandidateId(candidateId);
    }

    public boolean hasTimeConflict(String candidateId, LocalDateTime startTime, LocalDateTime endTime) {
        List<InterviewStage> stages = interviewStageRepository.findByCandidateId(candidateId);
        for (InterviewStage stage : stages) {
            if (stage.getInterviewId() != null) {

            }
        }
        return false;
    }
}
