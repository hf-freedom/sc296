package com.interview.scheduler.repository;

import com.interview.scheduler.entity.MeetingRoom;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class MeetingRoomRepository {
    private final Map<String, MeetingRoom> meetingRoomMap = new ConcurrentHashMap<>();

    public MeetingRoom save(MeetingRoom meetingRoom) {
        meetingRoomMap.put(meetingRoom.getId(), meetingRoom);
        return meetingRoom;
    }

    public Optional<MeetingRoom> findById(String id) {
        return Optional.ofNullable(meetingRoomMap.get(id));
    }

    public List<MeetingRoom> findAll() {
        return new ArrayList<>(meetingRoomMap.values());
    }

    public void deleteById(String id) {
        meetingRoomMap.remove(id);
    }

    public boolean existsById(String id) {
        return meetingRoomMap.containsKey(id);
    }

    public List<MeetingRoom> findByActiveTrue() {
        List<MeetingRoom> result = new ArrayList<>();
        for (MeetingRoom room : meetingRoomMap.values()) {
            if (room.getActive()) {
                result.add(room);
            }
        }
        return result;
    }
}
