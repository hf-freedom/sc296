package com.interview.scheduler.service;

import com.interview.scheduler.entity.Interview;
import com.interview.scheduler.entity.Interviewer;
import com.interview.scheduler.entity.Position;
import com.interview.scheduler.entity.Candidate;
import com.interview.scheduler.repository.InterviewRepository;
import com.interview.scheduler.repository.InterviewerRepository;
import com.interview.scheduler.repository.PositionRepository;
import com.interview.scheduler.repository.CandidateRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StatisticsService {

    @Autowired
    private InterviewRepository interviewRepository;

    @Autowired
    private InterviewerRepository interviewerRepository;

    @Autowired
    private PositionRepository positionRepository;

    @Autowired
    private CandidateRepository candidateRepository;

    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        
        List<Interview> interviews = interviewRepository.findAll();
        List<Candidate> candidates = candidateRepository.findAll();
        List<Interviewer> interviewers = interviewerRepository.findAll();
        List<Position> positions = positionRepository.findAll();

        stats.put("totalInterviews", interviews.size());
        stats.put("totalCandidates", candidates.size());
        stats.put("totalInterviewers", interviewers.size());
        stats.put("totalPositions", positions.size());

        long todayCount = interviews.stream()
                .filter(i -> i.getStartTime() != null && i.getStartTime().toLocalDate().equals(LocalDate.now()))
                .count();
        stats.put("todayInterviews", todayCount);

        long completedCount = interviews.stream()
                .filter(i -> "COMPLETED".equals(i.getStatus()))
                .count();
        stats.put("completedInterviews", completedCount);

        long pendingCount = interviews.stream()
                .filter(i -> "SCHEDULED".equals(i.getStatus()))
                .count();
        stats.put("pendingInterviews", pendingCount);

        return stats;
    }

    public Map<String, Object> getInterviewTrends(int days) {
        Map<String, Object> result = new HashMap<>();
        List<String> dates = new ArrayList<>();
        List<Long> counts = new ArrayList<>();

        LocalDateTime now = LocalDateTime.now();
        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = now.minusDays(i).toLocalDate();
            dates.add(date.toString());
            
            long count = interviewRepository.findAll().stream()
                    .filter(interview -> interview.getStartTime() != null 
                            && interview.getStartTime().toLocalDate().equals(date))
                    .count();
            counts.add(count);
        }

        result.put("dates", dates);
        result.put("counts", counts);
        return result;
    }

    public List<Map<String, Object>> getPositionStats() {
        List<Map<String, Object>> result = new ArrayList<>();
        List<Position> positions = positionRepository.findAll();
        List<Interview> interviews = interviewRepository.findAll();

        for (Position position : positions) {
            Map<String, Object> stat = new HashMap<>();
            stat.put("id", position.getId());
            stat.put("name", position.getName());
            
            long count = interviews.stream()
                    .filter(i -> position.getId().equals(i.getPositionId()))
                    .count();
            
            stat.put("value", count);
            result.add(stat);
        }

        result.sort((a, b) -> Long.compare((Long) b.get("value"), (Long) a.get("value")));
        return result;
    }

    public List<Map<String, Object>> getInterviewerStats() {
        List<Map<String, Object>> result = new ArrayList<>();
        List<Interviewer> interviewers = interviewerRepository.findAll();
        List<Interview> interviews = interviewRepository.findAll();

        for (Interviewer interviewer : interviewers) {
            Map<String, Object> stat = new HashMap<>();
            stat.put("id", interviewer.getId());
            stat.put("name", interviewer.getName());
            
            long count = interviews.stream()
                    .filter(i -> i.getInterviewerIds() != null && i.getInterviewerIds().contains(interviewer.getId()))
                    .count();
            
            stat.put("value", count);
            stat.put("rating", interviewer.getRating());
            result.add(stat);
        }

        result.sort((a, b) -> Long.compare((Long) b.get("value"), (Long) a.get("value")));
        return result;
    }
}
