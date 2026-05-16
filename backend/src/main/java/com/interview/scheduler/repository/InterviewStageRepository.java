package com.interview.scheduler.repository;

import com.interview.scheduler.entity.InterviewStage;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Repository
public class InterviewStageRepository {
    private final Map<String, InterviewStage> stageMap = new ConcurrentHashMap<>();

    public InterviewStage save(InterviewStage stage) {
        stageMap.put(stage.getId(), stage);
        return stage;
    }

    public Optional<InterviewStage> findById(String id) {
        return Optional.ofNullable(stageMap.get(id));
    }

    public List<InterviewStage> findAll() {
        return new ArrayList<>(stageMap.values());
    }

    public void deleteById(String id) {
        stageMap.remove(id);
    }

    public boolean existsById(String id) {
        return stageMap.containsKey(id);
    }

    public List<InterviewStage> findByCandidateId(String candidateId) {
        return stageMap.values().stream()
                .filter(stage -> candidateId.equals(stage.getCandidateId()))
                .sorted(Comparator.comparingInt(InterviewStage::getStageOrder))
                .collect(Collectors.toList());
    }

    public Optional<InterviewStage> findFirstByCandidateIdAndStatusOrderByStageOrderAsc(String candidateId, String status) {
        return stageMap.values().stream()
                .filter(stage -> candidateId.equals(stage.getCandidateId()) && status.equals(stage.getStatus()))
                .min(Comparator.comparingInt(InterviewStage::getStageOrder));
    }

    public Optional<InterviewStage> findByCandidateIdAndStageOrder(String candidateId, Integer stageOrder) {
        return stageMap.values().stream()
                .filter(stage -> candidateId.equals(stage.getCandidateId()) && stageOrder.equals(stage.getStageOrder()))
                .findFirst();
    }
}
