package com.interview.scheduler.service;

import com.interview.scheduler.dto.InterviewerDTO;
import com.interview.scheduler.entity.Interview;
import com.interview.scheduler.entity.Interviewer;
import com.interview.scheduler.repository.InterviewRepository;
import com.interview.scheduler.repository.InterviewerRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class InterviewerService {

    @Autowired
    private InterviewerRepository interviewerRepository;

    @Autowired
    private InterviewRepository interviewRepository;

    public Interviewer create(InterviewerDTO dto) {
        Interviewer interviewer = new Interviewer();
        BeanUtils.copyProperties(dto, interviewer);
        interviewer.setId(UUID.randomUUID().toString());
        interviewer.setActive(true);
        interviewer.setInterviewLoad(0);
        interviewer.setRating(5.0);
        interviewer.setCreatedAt(LocalDateTime.now());
        interviewer.setUpdatedAt(LocalDateTime.now());
        return interviewerRepository.save(interviewer);
    }

    public Interviewer update(String id, InterviewerDTO dto) {
        Interviewer interviewer = interviewerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("面试官不存在"));
        BeanUtils.copyProperties(dto, interviewer);
        interviewer.setUpdatedAt(LocalDateTime.now());
        return interviewerRepository.save(interviewer);
    }

    public void delete(String id) {
        Interviewer interviewer = interviewerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("面试官不存在"));
        interviewer.setActive(false);
        interviewer.setUpdatedAt(LocalDateTime.now());
        interviewerRepository.save(interviewer);
    }

    public Interviewer getById(String id) {
        return interviewerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("面试官不存在"));
    }

    public List<Interviewer> getAll() {
        return interviewerRepository.findAll().stream()
                .filter(Interviewer::getActive)
                .collect(Collectors.toList());
    }

    public List<Interviewer> getAvailableInterviewers(LocalDateTime startTime, LocalDateTime endTime, List<String> expertise) {
        List<Interviewer> allInterviewers = interviewerRepository.findAll().stream()
                .filter(Interviewer::getActive)
                .collect(Collectors.toList());

        List<Interviewer> result = new ArrayList<>();

        for (Interviewer interviewer : allInterviewers) {
            boolean hasConflict = hasTimeConflict(interviewer.getId(), startTime, endTime);
            boolean hasExpertise = expertise == null || expertise.isEmpty() ||
                    (interviewer.getExpertise() != null && interviewer.getExpertise().stream().anyMatch(expertise::contains));

            if (!hasConflict && hasExpertise) {
                result.add(interviewer);
            }
        }

        result.sort(Comparator.comparingInt(Interviewer::getInterviewLoad)
                .thenComparing(Comparator.comparingDouble(Interviewer::getRating).reversed()));

        return result;
    }

    public boolean hasTimeConflict(String interviewerId, LocalDateTime startTime, LocalDateTime endTime) {
        List<Interview> interviews = interviewRepository.findByInterviewerIdsContaining(interviewerId);
        for (Interview interview : interviews) {
            if (!"CANCELLED".equals(interview.getStatus()) && isTimeOverlap(interview.getStartTime(), interview.getEndTime(), startTime, endTime)) {
                return true;
            }
        }
        return false;
    }

    private boolean isTimeOverlap(LocalDateTime start1, LocalDateTime end1, LocalDateTime start2, LocalDateTime end2) {
        return start1.isBefore(end2) && end1.isAfter(start2);
    }

    public List<Interviewer> recommendAlternativeInterviewers(String excludedInterviewerId, LocalDateTime startTime, LocalDateTime endTime, List<String> expertise) {
        List<Interviewer> available = getAvailableInterviewers(startTime, endTime, expertise);
        return available.stream()
                .filter(i -> !i.getId().equals(excludedInterviewerId))
                .limit(3)
                .collect(Collectors.toList());
    }
}
