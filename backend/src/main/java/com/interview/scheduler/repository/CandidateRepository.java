package com.interview.scheduler.repository;

import com.interview.scheduler.entity.Candidate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class CandidateRepository {
    private final Map<String, Candidate> candidateMap = new ConcurrentHashMap<>();

    public Candidate save(Candidate candidate) {
        candidateMap.put(candidate.getId(), candidate);
        return candidate;
    }

    public Optional<Candidate> findById(String id) {
        return Optional.ofNullable(candidateMap.get(id));
    }

    public List<Candidate> findAll() {
        return new ArrayList<>(candidateMap.values());
    }

    public void deleteById(String id) {
        candidateMap.remove(id);
    }

    public boolean existsById(String id) {
        return candidateMap.containsKey(id);
    }

    public List<Candidate> findByPositionId(String positionId) {
        List<Candidate> result = new ArrayList<>();
        for (Candidate candidate : candidateMap.values()) {
            if (positionId.equals(candidate.getPositionId())) {
                result.add(candidate);
            }
        }
        return result;
    }
}
