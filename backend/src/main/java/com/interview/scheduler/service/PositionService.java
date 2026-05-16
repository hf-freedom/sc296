package com.interview.scheduler.service;

import com.interview.scheduler.dto.PositionDTO;
import com.interview.scheduler.entity.Position;
import com.interview.scheduler.repository.PositionRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class PositionService {

    @Autowired
    private PositionRepository positionRepository;

    public Position create(PositionDTO dto) {
        Position position = new Position();
        BeanUtils.copyProperties(dto, position);
        position.setId(UUID.randomUUID().toString());
        position.setActive(true);
        position.setCreatedAt(LocalDateTime.now());
        position.setUpdatedAt(LocalDateTime.now());
        if (position.getPriority() == null) {
            position.setPriority(5);
        }
        return positionRepository.save(position);
    }

    public Position update(String id, PositionDTO dto) {
        Position position = positionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("岗位不存在"));
        BeanUtils.copyProperties(dto, position);
        position.setUpdatedAt(LocalDateTime.now());
        return positionRepository.save(position);
    }

    public void delete(String id) {
        Position position = positionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("岗位不存在"));
        position.setActive(false);
        position.setUpdatedAt(LocalDateTime.now());
        positionRepository.save(position);
    }

    public Position getById(String id) {
        return positionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("岗位不存在"));
    }

    public List<Position> getAll() {
        return positionRepository.findByActiveTrue();
    }
}
