package com.interview.scheduler.controller;

import com.interview.scheduler.dto.MeetingRoomDTO;
import com.interview.scheduler.entity.MeetingRoom;
import com.interview.scheduler.service.MeetingRoomService;
import com.interview.scheduler.vo.ResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/meeting-rooms")
public class MeetingRoomController {

    @Autowired
    private MeetingRoomService meetingRoomService;

    @PostMapping
    public ResultVO<MeetingRoom> create(@Valid @RequestBody MeetingRoomDTO dto) {
        return ResultVO.success(meetingRoomService.create(dto));
    }

    @PutMapping("/{id}")
    public ResultVO<MeetingRoom> update(@PathVariable String id, @Valid @RequestBody MeetingRoomDTO dto) {
        return ResultVO.success(meetingRoomService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResultVO<Void> delete(@PathVariable String id) {
        meetingRoomService.delete(id);
        return ResultVO.success();
    }

    @GetMapping("/{id}")
    public ResultVO<MeetingRoom> getById(@PathVariable String id) {
        return ResultVO.success(meetingRoomService.getById(id));
    }

    @GetMapping
    public ResultVO<List<MeetingRoom>> getAll() {
        return ResultVO.success(meetingRoomService.getAll());
    }

    @GetMapping("/available")
    public ResultVO<List<MeetingRoom>> getAvailable(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        return ResultVO.success(meetingRoomService.getAvailableRooms(startTime, endTime));
    }
}
