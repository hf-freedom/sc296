package com.interview.scheduler.repository;

import com.interview.scheduler.entity.Interview;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Repository
public class InterviewRepository {
    private final Map<String, Interview> interviewMap = new ConcurrentHashMap<>();

    public Interview save(Interview interview) {
        interviewMap.put(interview.getId(), interview);
        return interview;
    }

    public Optional<Interview> findById(String id) {
        return Optional.ofNullable(interviewMap.get(id));
    }

    public List<Interview> findAll() {
        return new ArrayList<>(interviewMap.values());
    }

    public void deleteById(String id) {
        interviewMap.remove(id);
    }

    public boolean existsById(String id) {
        return interviewMap.containsKey(id);
    }

    public List<Interview> findByCandidateId(String candidateId) {
        return interviewMap.values().stream()
                .filter(interview -> candidateId.equals(interview.getCandidateId()))
                .collect(Collectors.toList());
    }

    public List<Interview> findByInterviewerIdsContaining(String interviewerId) {
        return interviewMap.values().stream()
                .filter(interview -> interview.getInterviewerIds() != null && interview.getInterviewerIds().contains(interviewerId))
                .collect(Collectors.toList());
    }

    public List<Interview> findByMeetingRoomId(String meetingRoomId) {
        return interviewMap.values().stream()
                .filter(interview -> meetingRoomId.equals(interview.getMeetingRoomId()))
                .collect(Collectors.toList());
    }

    public List<Interview> findByStartTimeBetween(LocalDateTime start, LocalDateTime end) {
        return interviewMap.values().stream()
                .filter(interview -> !interview.getStartTime().isBefore(start) && !interview.getStartTime().isAfter(end))
                .collect(Collectors.toList());
    }

    public List<Interview> findByStatus(String status) {
        return interviewMap.values().stream()
                .filter(interview -> status.equals(interview.getStatus()))
                .collect(Collectors.toList());
    }

    public List<Interview> findByCandidateConfirmationStatusAndStartTimeAfter(String confirmationStatus, LocalDateTime startTime) {
        return interviewMap.values().stream()
                .filter(interview -> confirmationStatus.equals(interview.getCandidateConfirmationStatus()) && interview.getStartTime().isAfter(startTime))
                .collect(Collectors.toList());
    }
}
