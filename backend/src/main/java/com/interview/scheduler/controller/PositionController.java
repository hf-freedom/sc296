package com.interview.scheduler.controller;

import com.interview.scheduler.dto.PositionDTO;
import com.interview.scheduler.entity.Position;
import com.interview.scheduler.service.PositionService;
import com.interview.scheduler.vo.ResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/positions")
public class PositionController {

    @Autowired
    private PositionService positionService;

    @PostMapping
    public ResultVO<Position> create(@Valid @RequestBody PositionDTO dto) {
        return ResultVO.success(positionService.create(dto));
    }

    @PutMapping("/{id}")
    public ResultVO<Position> update(@PathVariable String id, @Valid @RequestBody PositionDTO dto) {
        return ResultVO.success(positionService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResultVO<Void> delete(@PathVariable String id) {
        positionService.delete(id);
        return ResultVO.success();
    }

    @GetMapping("/{id}")
    public ResultVO<Position> getById(@PathVariable String id) {
        return ResultVO.success(positionService.getById(id));
    }

    @GetMapping
    public ResultVO<List<Position>> getAll() {
        return ResultVO.success(positionService.getAll());
    }
}
