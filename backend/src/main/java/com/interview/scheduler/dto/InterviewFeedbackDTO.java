package com.interview.scheduler.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

public class InterviewFeedbackDTO {
    @NotBlank(message = "面试结果不能为空")
    private String result;

    private String feedback;

    private Integer rating;

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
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
}
