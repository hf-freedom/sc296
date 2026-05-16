package com.interview.scheduler.dto;

import javax.validation.constraints.NotBlank;
import java.util.List;

public class MeetingRoomDTO {
    @NotBlank(message = "会议室名称不能为空")
    private String name;

    private String location;

    private Integer capacity;

    private List<String> equipment;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public List<String> getEquipment() {
        return equipment;
    }

    public void setEquipment(List<String> equipment) {
        this.equipment = equipment;
    }
}
