package com.odyssey.hospitalmanagementsystem.service;

import com.odyssey.hospitalmanagementsystem.dto.DepartmentRequestDTO;
import com.odyssey.hospitalmanagementsystem.dto.DepartmentResponseDTO;
import com.odyssey.hospitalmanagementsystem.exception.DuplicateResourceException;
import com.odyssey.hospitalmanagementsystem.model.Department;
import com.odyssey.hospitalmanagementsystem.repository.DepartmentRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class DepartmentService {

    private final DepartmentRepository departmentRepository;

    // Feature 2: Persist Data
    public DepartmentResponseDTO create(DepartmentRequestDTO dto) {
        if (departmentRepository.existsByName(dto.getName())) {
            throw new DuplicateResourceException("Department name already in use: " + dto.getName());
        }
        Department department = new Department();
        department.setName(dto.getName());
        department.setLocation(dto.getLocation());
        return DepartmentResponseDTO.from(departmentRepository.save(department));
    }

    // Feature 3: Find by ID
    @Transactional(readOnly = true)
    public DepartmentResponseDTO getById(Long id) {
        return DepartmentResponseDTO.from(findEntityById(id));
    }

    @Transactional(readOnly = true)
    public List<DepartmentResponseDTO> getAll() {
        return departmentRepository.findAll().stream()
                .map(DepartmentResponseDTO::from)
                .collect(Collectors.toList());
    }

    // Feature 4: Update Entity using dirty checking
    // Note: there is NO explicit save() call here. Because `department` is a managed
    // entity (loaded inside this @Transactional method), Hibernate's persistence context
    // automatically detects the field changes below and issues an UPDATE at commit/flush time.
    public DepartmentResponseDTO update(Long id, DepartmentRequestDTO dto) {
        Department department = findEntityById(id);
        if (departmentRepository.existsByNameAndIdNot(dto.getName(), id)) {
            throw new DuplicateResourceException("Department name already in use: " + dto.getName());
        }
        department.setName(dto.getName());
        department.setLocation(dto.getLocation());
        return DepartmentResponseDTO.from(department); // no save() needed - dirty checking handles the UPDATE
    }

    // Feature 5: Delete Entity correctly (soft delete via @SQLDelete on the entity)
    public void delete(Long id) {
        Department department = findEntityById(id);
        departmentRepository.delete(department);
    }

    private Department findEntityById(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Department not found: " + id));
    }
}
