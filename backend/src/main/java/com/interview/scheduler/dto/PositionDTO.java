package com.interview.scheduler.dto;

import javax.validation.constraints.NotBlank;
import java.util.List;

public class PositionDTO {
    @NotBlank(message = "岗位名称不能为空")
    private String name;

    private String department;

    private String description;

    private List<String> requiredSkills;

    private List<String> interviewStageNames;

    private Integer priority;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getRequiredSkills() {
        return requiredSkills;
    }

    public void setRequiredSkills(List<String> requiredSkills) {
        this.requiredSkills = requiredSkills;
    }

    public List<String> getInterviewStageNames() {
        return interviewStageNames;
    }

    public void setInterviewStageNames(List<String> interviewStageNames) {
        this.interviewStageNames = interviewStageNames;
    }

    public Integer getPriority() {
        return priority;
    }

    public void setPriority(Integer priority) {
        this.priority = priority;
    }
}
