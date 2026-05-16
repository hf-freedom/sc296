package com.interview.scheduler.service;

import com.interview.scheduler.dto.MeetingRoomDTO;
import com.interview.scheduler.entity.Interview;
import com.interview.scheduler.entity.MeetingRoom;
import com.interview.scheduler.repository.InterviewRepository;
import com.interview.scheduler.repository.MeetingRoomRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class MeetingRoomService {

    @Autowired
    private MeetingRoomRepository meetingRoomRepository;

    @Autowired
    private InterviewRepository interviewRepository;

    public MeetingRoom create(MeetingRoomDTO dto) {
        MeetingRoom room = new MeetingRoom();
        BeanUtils.copyProperties(dto, room);
        room.setId(UUID.randomUUID().toString());
        room.setActive(true);
        room.setCreatedAt(LocalDateTime.now());
        room.setUpdatedAt(LocalDateTime.now());
        return meetingRoomRepository.save(room);
    }

    public MeetingRoom update(String id, MeetingRoomDTO dto) {
        MeetingRoom room = meetingRoomRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("会议室不存在"));
        BeanUtils.copyProperties(dto, room);
        room.setUpdatedAt(LocalDateTime.now());
        return meetingRoomRepository.save(room);
    }

    public void delete(String id) {
        MeetingRoom room = meetingRoomRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("会议室不存在"));
        room.setActive(false);
        room.setUpdatedAt(LocalDateTime.now());
        meetingRoomRepository.save(room);
    }

    public MeetingRoom getById(String id) {
        return meetingRoomRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("会议室不存在"));
    }

    public List<MeetingRoom> getAll() {
        return meetingRoomRepository.findByActiveTrue();
    }

    public List<MeetingRoom> getAvailableRooms(LocalDateTime startTime, LocalDateTime endTime) {
        List<MeetingRoom> allRooms = meetingRoomRepository.findByActiveTrue();
        List<MeetingRoom> result = new ArrayList<>();

        for (MeetingRoom room : allRooms) {
            if (!hasTimeConflict(room.getId(), startTime, endTime)) {
                result.add(room);
            }
        }

        return result;
    }

    public boolean hasTimeConflict(String roomId, LocalDateTime startTime, LocalDateTime endTime) {
        List<Interview> interviews = interviewRepository.findByMeetingRoomId(roomId);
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
}
