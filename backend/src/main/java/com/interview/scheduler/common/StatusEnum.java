package com.interview.scheduler.common;

public class StatusEnum {

    public enum CandidateStatus {
        PENDING,
        IN_PROGRESS,
        PASSED,
        REJECTED,
        CANCELLED
    }

    public enum StageStatus {
        PENDING,
        SCHEDULED,
        IN_PROGRESS,
        PASSED,
        FAILED,
        CANCELLED
    }

    public enum InterviewStatus {
        SCHEDULED,
        IN_PROGRESS,
        COMPLETED,
        CANCELLED,
        RESCHEDULED
    }

    public enum ConfirmationStatus {
        PENDING,
        CONFIRMED,
        REJECTED
    }

    public enum InterviewResult {
        PASS,
        FAIL,
        PENDING
    }
}
