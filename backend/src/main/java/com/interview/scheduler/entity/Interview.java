package com.interview.scheduler.entity;

import java.time.LocalDateTime;
import java.util.List;

public class Interview {
    private String id;
    private String candidateId;
    private String positionId;
    private String stageId;
    private List<String> interviewerIds;
    private String meetingRoomId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String status;
    private String candidateConfirmationStatus;
    private LocalDateTime candidateConfirmationTime;
    private String cancelReason;
    private String cancelledBy;
    private LocalDateTime cancelledAt;
    private String feedback;
    private Integer rating;
    private String result;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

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

    public String getPositionId() {
        return positionId;
    }

    public void setPositionId(String positionId) {
        this.positionId = positionId;
    }

    public String getStageId() {
        return stageId;
    }

    public void setStageId(String stageId) {
        this.stageId = stageId;
    }

    public List<String> getInterviewerIds() {
        return interviewerIds;
    }

    public void setInterviewerIds(List<String> interviewerIds) {
        this.interviewerIds = interviewerIds;
    }

    public String getMeetingRoomId() {
        return meetingRoomId;
    }

    public void setMeetingRoomId(String meetingRoomId) {
        this.meetingRoomId = meetingRoomId;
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

    public LocalDateTime getCandidateConfirmationTime() {
        return candidateConfirmationTime;
    }

    public void setCandidateConfirmationTime(LocalDateTime candidateConfirmationTime) {
        this.candidateConfirmationTime = candidateConfirmationTime;
    }

    public String getCancelReason() {
        return cancelReason;
    }

    public void setCancelReason(String cancelReason) {
        this.cancelReason = cancelReason;
    }

    public String getCancelledBy() {
        return cancelledBy;
    }

    public void setCancelledBy(String cancelledBy) {
        this.cancelledBy = cancelledBy;
    }

    public LocalDateTime getCancelledAt() {
        return cancelledAt;
    }

    public void setCancelledAt(LocalDateTime cancelledAt) {
        this.cancelledAt = cancelledAt;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
