package com.odyssey.hospitalmanagementsystem.controller;


import com.odyssey.hospitalmanagementsystem.dto.DepartmentRequestDTO;
import com.odyssey.hospitalmanagementsystem.dto.DepartmentResponseDTO;
import com.odyssey.hospitalmanagementsystem.service.DepartmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
@RequiredArgsConstructor
public class DepartmentController {

    private final DepartmentService departmentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DepartmentResponseDTO create(@Valid @RequestBody DepartmentRequestDTO dto) {
        return departmentService.create(dto);
    }

    @GetMapping("/{id}")
    public DepartmentResponseDTO getById(@PathVariable Long id) {
        return departmentService.getById(id);
    }

    @GetMapping
    public List<DepartmentResponseDTO> getAll() {
        return departmentService.getAll();
    }

    @PutMapping("/{id}")
    public DepartmentResponseDTO update(@PathVariable Long id, @Valid @RequestBody DepartmentRequestDTO dto) {
        return departmentService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        departmentService.delete(id);
    }
}
