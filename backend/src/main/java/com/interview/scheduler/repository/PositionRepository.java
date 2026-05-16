package com.interview.scheduler.repository;

import com.interview.scheduler.entity.Position;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class PositionRepository {
    private final Map<String, Position> positionMap = new ConcurrentHashMap<>();

    public Position save(Position position) {
        positionMap.put(position.getId(), position);
        return position;
    }

    public Optional<Position> findById(String id) {
        return Optional.ofNullable(positionMap.get(id));
    }

    public List<Position> findAll() {
        return new ArrayList<>(positionMap.values());
    }

    public void deleteById(String id) {
        positionMap.remove(id);
    }

    public boolean existsById(String id) {
        return positionMap.containsKey(id);
    }

    public List<Position> findByActiveTrue() {
        List<Position> result = new ArrayList<>();
        for (Position position : positionMap.values()) {
            if (position.getActive()) {
                result.add(position);
            }
        }
        return result;
    }
}
