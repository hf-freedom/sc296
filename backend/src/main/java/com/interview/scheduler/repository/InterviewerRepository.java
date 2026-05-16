package com.interview.scheduler.repository;

import com.interview.scheduler.entity.Interviewer;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InterviewerRepository {
    private final Map<String, Interviewer> interviewerMap = new ConcurrentHashMap<>();

    public Interviewer save(Interviewer interviewer) {
        interviewerMap.put(interviewer.getId(), interviewer);
        return interviewer;
    }

    public Optional<Interviewer> findById(String id) {
        return Optional.ofNullable(interviewerMap.get(id));
    }

    public List<Interviewer> findAll() {
        return new ArrayList<>(interviewerMap.values());
    }

    public void deleteById(String id) {
        interviewerMap.remove(id);
    }

    public boolean existsById(String id) {
        return interviewerMap.containsKey(id);
    }

    public List<Interviewer> findByDepartment(String department) {
        List<Interviewer> result = new ArrayList<>();
        for (Interviewer interviewer : interviewerMap.values()) {
            if (department.equals(interviewer.getDepartment()) && interviewer.getActive()) {
                result.add(interviewer);
            }
        }
        return result;
    }

    public List<Interviewer> findByExpertiseContaining(String expertise) {
        List<Interviewer> result = new ArrayList<>();
        for (Interviewer interviewer : interviewerMap.values()) {
            if (interviewer.getExpertise() != null && interviewer.getExpertise().contains(expertise) && interviewer.getActive()) {
                result.add(interviewer);
            }
        }
        return result;
    }
}
