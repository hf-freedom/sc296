package com.interview.scheduler.vo;

import com.interview.scheduler.entity.InterviewStage;

import java.time.LocalDateTime;
import java.util.List;

public class InterviewDetailVO {
    private String id;
    private String candidateId;
    private String candidateName;
    private String positionId;
    private String positionName;
    private String stageId;
    private String stageName;
    private List<String> interviewerIds;
    private List<String> interviewerNames;
    private String meetingRoomId;
    private String meetingRoomName;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String status;
    private String candidateConfirmationStatus;
    private String feedback;
    private Integer rating;
    private String result;
    private List<InterviewStage> stages;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCandidateId() {
        return candidateId;
    }

    public void setCandidateId(String candidateId) {
        this.candidateId = candidateId;
    }

    public String getCandidateName() {
        return candidateName;
    }

    public void setCandidateName(String candidateName) {
        this.candidateName = candidateName;
    }

    public String getPositionId() {
        return positionId;
    }

    public void setPositionId(String positionId) {
        this.positionId = positionId;
    }

    public String getPositionName() {
        return positionName;
    }

    public void setPositionName(String positionName) {
        this.positionName = positionName;
    }

    public String getStageName() {
        return stageName;
    }

    public void setStageName(String stageName) {
        this.stageName = stageName;
    }

    public List<String> getInterviewerIds() {
        return interviewerIds;
    }

    public void setInterviewerIds(List<String> interviewerIds) {
        this.interviewerIds = interviewerIds;
    }

    public List<String> getInterviewerNames() {
        return interviewerNames;
    }

    public void setInterviewerNames(List<String> interviewerNames) {
        this.interviewerNames = interviewerNames;
    }

    public String getMeetingRoomId() {
        return meetingRoomId;
    }

    public void setMeetingRoomId(String meetingRoomId) {
        this.meetingRoomId = meetingRoomId;
    }

    public String getMeetingRoomName() {
        return meetingRoomName;
    }

    public void setMeetingRoomName(String meetingRoomName) {
        this.meetingRoomName = meetingRoomName;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCandidateConfirmationStatus() {
        return candidateConfirmationStatus;
    }

    public void setCandidateConfirmationStatus(String candidateConfirmationStatus) {
        this.candidateConfirmationStatus = candidateConfirmationStatus;
    }

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public String getStageId() {
        return stageId;
    }

    public void setStageId(String stageId) {
        this.stageId = stageId;
    }

    public List<InterviewStage> getStages() {
        return stages;
    }

    public void setStages(List<InterviewStage> stages) {
        this.stages = stages;
    }
}
