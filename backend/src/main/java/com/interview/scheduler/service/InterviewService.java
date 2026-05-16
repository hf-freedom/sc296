package com.interview.scheduler.service;

import com.interview.scheduler.common.StatusEnum;
import com.interview.scheduler.dto.InterviewFeedbackDTO;
import com.interview.scheduler.dto.RescheduleInterviewDTO;
import com.interview.scheduler.dto.ScheduleInterviewDTO;
import com.interview.scheduler.entity.*;
import com.interview.scheduler.repository.*;
import com.interview.scheduler.vo.InterviewDetailVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class InterviewService {

    @Autowired
    private InterviewRepository interviewRepository;

    @Autowired
    private CandidateRepository candidateRepository;

    @Autowired
    private PositionRepository positionRepository;

    @Autowired
    private InterviewerRepository interviewerRepository;

    @Autowired
    private MeetingRoomRepository meetingRoomRepository;

    @Autowired
    private InterviewStageRepository interviewStageRepository;

    @Autowired
    private InterviewerService interviewerService;

    @Autowired
    private MeetingRoomService meetingRoomService;

    public Interview schedule(ScheduleInterviewDTO dto) {
        Candidate candidate = candidateRepository.findById(dto.getCandidateId())
                .orElseThrow(() -> new RuntimeException("候选人不存在"));

        Position position = positionRepository.findById(dto.getPositionId())
                .orElseThrow(() -> new RuntimeException("岗位不存在"));

        List<InterviewStage> stages = interviewStageRepository.findByCandidateId(candidate.getId());
        InterviewStage currentStage = stages.stream()
                .filter(s -> StatusEnum.StageStatus.PENDING.name().equals(s.getStatus()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("没有待安排的面试阶段"));

        if (currentStage.getStageOrder() > 1) {
            InterviewStage previousStage = stages.stream()
                    .filter(s -> s.getStageOrder().equals(currentStage.getStageOrder() - 1))
                    .findFirst()
                    .orElse(null);
            if (previousStage != null && !StatusEnum.StageStatus.PASSED.name().equals(previousStage.getStatus())) {
                throw new RuntimeException("上一面试阶段未通过，不能安排当前阶段");
            }
        }

        for (String interviewerId : dto.getInterviewerIds()) {
            if (!interviewerRepository.existsById(interviewerId)) {
                throw new RuntimeException("面试官不存在: " + interviewerId);
            }
            if (interviewerService.hasTimeConflict(interviewerId, dto.getStartTime(), dto.getEndTime())) {
                throw new RuntimeException("面试官时间冲突: " + interviewerId);
            }
        }

        if (dto.getMeetingRoomId() != null && !dto.getMeetingRoomId().isEmpty()) {
            if (!meetingRoomRepository.existsById(dto.getMeetingRoomId())) {
                throw new RuntimeException("会议室不存在");
            }
            if (meetingRoomService.hasTimeConflict(dto.getMeetingRoomId(), dto.getStartTime(), dto.getEndTime())) {
                throw new RuntimeException("会议室时间冲突");
            }
        }

        if (hasCandidateTimeConflict(candidate.getId(), dto.getStartTime(), dto.getEndTime())) {
            throw new RuntimeException("候选人时间冲突");
        }

        Interview interview = new Interview();
        BeanUtils.copyProperties(dto, interview);
        interview.setId(UUID.randomUUID().toString());
        interview.setStageId(currentStage.getId());
        interview.setStatus(StatusEnum.InterviewStatus.SCHEDULED.name());
        interview.setCandidateConfirmationStatus(StatusEnum.ConfirmationStatus.PENDING.name());
        interview.setCreatedAt(LocalDateTime.now());
        interview.setUpdatedAt(LocalDateTime.now());
        interview = interviewRepository.save(interview);

        currentStage.setInterviewId(interview.getId());
        currentStage.setStatus(StatusEnum.StageStatus.SCHEDULED.name());
        currentStage.setUpdatedAt(LocalDateTime.now());
        interviewStageRepository.save(currentStage);

        for (String interviewerId : dto.getInterviewerIds()) {
            Interviewer interviewer = interviewerRepository.findById(interviewerId).orElse(null);
            if (interviewer != null) {
                interviewer.setInterviewLoad(interviewer.getInterviewLoad() + 1);
                interviewerRepository.save(interviewer);
            }
        }

        return interview;
    }

    public Interview reschedule(String interviewId, RescheduleInterviewDTO dto) {
        Interview interview = interviewRepository.findById(interviewId)
                .orElseThrow(() -> new RuntimeException("面试不存在"));

        if (StatusEnum.InterviewStatus.CANCELLED.name().equals(interview.getStatus())) {
            throw new RuntimeException("已取消的面试不能改期");
        }

        releaseResources(interview);

        List<String> newInterviewerIds = dto.getInterviewerIds() != null ? dto.getInterviewerIds() : interview.getInterviewerIds();
        String newMeetingRoomId = dto.getMeetingRoomId() != null ? dto.getMeetingRoomId() : interview.getMeetingRoomId();

        for (String interviewerId : newInterviewerIds) {
            if (interviewerService.hasTimeConflict(interviewerId, dto.getStartTime(), dto.getEndTime())) {
                throw new RuntimeException("面试官时间冲突: " + interviewerId);
            }
        }

        if (newMeetingRoomId != null && !newMeetingRoomId.isEmpty()) {
            if (meetingRoomService.hasTimeConflict(newMeetingRoomId, dto.getStartTime(), dto.getEndTime())) {
                throw new RuntimeException("会议室时间冲突");
            }
        }

        if (hasCandidateTimeConflict(interview.getCandidateId(), dto.getStartTime(), dto.getEndTime())) {
            throw new RuntimeException("候选人时间冲突");
        }

        interview.setInterviewerIds(newInterviewerIds);
        interview.setMeetingRoomId(newMeetingRoomId);
        interview.setStartTime(dto.getStartTime());
        interview.setEndTime(dto.getEndTime());
        interview.setStatus(StatusEnum.InterviewStatus.RESCHEDULED.name());
        interview.setCandidateConfirmationStatus(StatusEnum.ConfirmationStatus.PENDING.name());
        interview.setUpdatedAt(LocalDateTime.now());

        lockResources(interview);

        return interviewRepository.save(interview);
    }

    public void cancelByInterviewer(String interviewId, String interviewerId, String reason) {
        Interview interview = interviewRepository.findById(interviewId)
                .orElseThrow(() -> new RuntimeException("面试不存在"));

        if (!interview.getInterviewerIds().contains(interviewerId)) {
            throw new RuntimeException("无权取消该面试");
        }

        releaseResources(interview);

        interview.setStatus(StatusEnum.InterviewStatus.CANCELLED.name());
        interview.setCancelReason(reason);
        interview.setCancelledBy(interviewerId);
        interview.setCancelledAt(LocalDateTime.now());
        interview.setUpdatedAt(LocalDateTime.now());
        interviewRepository.save(interview);

        InterviewStage stage = interviewStageRepository.findById(interview.getStageId()).orElse(null);
        if (stage != null) {
            stage.setStatus(StatusEnum.StageStatus.PENDING.name());
            stage.setInterviewId(null);
            stage.setUpdatedAt(LocalDateTime.now());
            interviewStageRepository.save(stage);
        }
    }

    public List<Interviewer> getAlternativeInterviewers(String interviewId, String excludedInterviewerId) {
        Interview interview = interviewRepository.findById(interviewId)
                .orElseThrow(() -> new RuntimeException("面试不存在"));

        Position position = positionRepository.findById(interview.getPositionId()).orElse(null);
        List<String> expertise = position != null ? position.getRequiredSkills() : new ArrayList<>();

        return interviewerService.recommendAlternativeInterviewers(
                excludedInterviewerId,
                interview.getStartTime(),
                interview.getEndTime(),
                expertise
        );
    }

    public void confirmByCandidate(String interviewId) {
        Interview interview = interviewRepository.findById(interviewId)
                .orElseThrow(() -> new RuntimeException("面试不存在"));

        interview.setCandidateConfirmationStatus(StatusEnum.ConfirmationStatus.CONFIRMED.name());
        interview.setCandidateConfirmationTime(LocalDateTime.now());
        interview.setUpdatedAt(LocalDateTime.now());
        interviewRepository.save(interview);
    }

    public void rejectByCandidate(String interviewId, String reason) {
        Interview interview = interviewRepository.findById(interviewId)
                .orElseThrow(() -> new RuntimeException("面试不存在"));

        releaseResources(interview);

        interview.setCandidateConfirmationStatus(StatusEnum.ConfirmationStatus.REJECTED.name());
        interview.setStatus(StatusEnum.InterviewStatus.CANCELLED.name());
        interview.setCancelReason(reason);
        interview.setCancelledBy(interview.getCandidateId());
        interview.setCancelledAt(LocalDateTime.now());
        interview.setUpdatedAt(LocalDateTime.now());
        interviewRepository.save(interview);

        InterviewStage stage = interviewStageRepository.findById(interview.getStageId()).orElse(null);
        if (stage != null) {
            stage.setStatus(StatusEnum.StageStatus.PENDING.name());
            stage.setInterviewId(null);
            stage.setUpdatedAt(LocalDateTime.now());
            interviewStageRepository.save(stage);
        }
    }

    public void submitFeedback(String interviewId, InterviewFeedbackDTO dto) {
        Interview interview = interviewRepository.findById(interviewId)
                .orElseThrow(() -> new RuntimeException("面试不存在"));

        interview.setResult(dto.getResult());
        interview.setFeedback(dto.getFeedback());
        interview.setRating(dto.getRating());
        interview.setStatus(StatusEnum.InterviewStatus.COMPLETED.name());
        interview.setUpdatedAt(LocalDateTime.now());
        interviewRepository.save(interview);

        InterviewStage stage = interviewStageRepository.findById(interview.getStageId()).orElse(null);
        if (stage != null) {
            if (StatusEnum.InterviewResult.PASS.name().equals(dto.getResult())) {
                stage.setStatus(StatusEnum.StageStatus.PASSED.name());
            } else {
                stage.setStatus(StatusEnum.StageStatus.FAILED.name());
            }
            stage.setFeedback(dto.getFeedback());
            stage.setRating(dto.getRating());
            stage.setCompletedAt(LocalDateTime.now());
            stage.setUpdatedAt(LocalDateTime.now());
            interviewStageRepository.save(stage);

            if (StatusEnum.InterviewResult.FAIL.name().equals(dto.getResult())) {
                Candidate candidate = candidateRepository.findById(interview.getCandidateId()).orElse(null);
                if (candidate != null) {
                    candidate.setStatus(StatusEnum.CandidateStatus.REJECTED.name());
                    candidate.setUpdatedAt(LocalDateTime.now());
                    candidateRepository.save(candidate);
                }
            }
        }

        releaseResources(interview);
    }

    public void cancelExpiredConfirmations() {
        LocalDateTime threshold = LocalDateTime.now().minusHours(24);
        List<Interview> interviews = interviewRepository.findByCandidateConfirmationStatusAndStartTimeAfter(
                StatusEnum.ConfirmationStatus.PENDING.name(),
                LocalDateTime.now()
        );

        for (Interview interview : interviews) {
            if (interview.getCreatedAt().isBefore(threshold)) {
                releaseResources(interview);

                interview.setStatus(StatusEnum.InterviewStatus.CANCELLED.name());
                interview.setCancelReason("候选人超时未确认");
                interview.setCancelledAt(LocalDateTime.now());
                interview.setUpdatedAt(LocalDateTime.now());
                interviewRepository.save(interview);

                InterviewStage stage = interviewStageRepository.findById(interview.getStageId()).orElse(null);
                if (stage != null) {
                    stage.setStatus(StatusEnum.StageStatus.PENDING.name());
                    stage.setInterviewId(null);
                    stage.setUpdatedAt(LocalDateTime.now());
                    interviewStageRepository.save(stage);
                }
            }
        }
    }

    private void releaseResources(Interview interview) {
        for (String interviewerId : interview.getInterviewerIds()) {
            Interviewer interviewer = interviewerRepository.findById(interviewerId).orElse(null);
            if (interviewer != null && interviewer.getInterviewLoad() > 0) {
                interviewer.setInterviewLoad(interviewer.getInterviewLoad() - 1);
                interviewerRepository.save(interviewer);
            }
        }
    }

    private void lockResources(Interview interview) {
        for (String interviewerId : interview.getInterviewerIds()) {
            Interviewer interviewer = interviewerRepository.findById(interviewerId).orElse(null);
            if (interviewer != null) {
                interviewer.setInterviewLoad(interviewer.getInterviewLoad() + 1);
                interviewerRepository.save(interviewer);
            }
        }
    }

    private boolean hasCandidateTimeConflict(String candidateId, LocalDateTime startTime, LocalDateTime endTime) {
        List<Interview> interviews = interviewRepository.findByCandidateId(candidateId);
        for (Interview interview : interviews) {
            if (!StatusEnum.InterviewStatus.CANCELLED.name().equals(interview.getStatus())
                    && isTimeOverlap(interview.getStartTime(), interview.getEndTime(), startTime, endTime)) {
                return true;
            }
        }
        return false;
    }

    private boolean isTimeOverlap(LocalDateTime start1, LocalDateTime end1, LocalDateTime start2, LocalDateTime end2) {
        return start1.isBefore(end2) && end1.isAfter(start2);
    }

    public Interview getById(String id) {
        return interviewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("面试不存在"));
    }

    public InterviewDetailVO getDetailById(String id) {
        Interview interview = getById(id);
        return convertToDetailVO(interview);
    }

    public List<InterviewDetailVO> getAllDetails() {
        return interviewRepository.findAll().stream()
                .map(this::convertToDetailVO)
                .collect(Collectors.toList());
    }

    public List<Interview> getByCandidateId(String candidateId) {
        return interviewRepository.findByCandidateId(candidateId);
    }

    public List<Interview> getByInterviewerId(String interviewerId) {
        return interviewRepository.findByInterviewerIdsContaining(interviewerId);
    }

    private InterviewDetailVO convertToDetailVO(Interview interview) {
        InterviewDetailVO vo = new InterviewDetailVO();
        BeanUtils.copyProperties(interview, vo);

        Candidate candidate = candidateRepository.findById(interview.getCandidateId()).orElse(null);
        if (candidate != null) {
            vo.setCandidateName(candidate.getName());
        }

        Position position = positionRepository.findById(interview.getPositionId()).orElse(null);
        if (position != null) {
            vo.setPositionName(position.getName());
        }

        InterviewStage stage = interviewStageRepository.findById(interview.getStageId()).orElse(null);
        if (stage != null) {
            vo.setStageId(stage.getId());
            vo.setStageName(stage.getStageName());
        }

        if (interview.getCandidateId() != null) {
            List<InterviewStage> stages = interviewStageRepository.findByCandidateId(interview.getCandidateId());
            vo.setStages(stages);
        }

        List<String> interviewerNames = new ArrayList<>();
        for (String interviewerId : interview.getInterviewerIds()) {
            Interviewer interviewer = interviewerRepository.findById(interviewerId).orElse(null);
            if (interviewer != null) {
                interviewerNames.add(interviewer.getName());
            }
        }
        vo.setInterviewerNames(interviewerNames);

        if (interview.getMeetingRoomId() != null) {
            MeetingRoom room = meetingRoomRepository.findById(interview.getMeetingRoomId()).orElse(null);
            if (room != null) {
                vo.setMeetingRoomName(room.getName());
            }
        }

        return vo;
    }
}
