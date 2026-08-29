package com.employee.service;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;

import com.employee.dto.DepartmentCountDTO;
import com.employee.dto.DepartmentDTO;
import com.employee.entity.Department;
import com.employee.exception.DepartmentNotFoundException;
import com.employee.repository.DepartmentRepository;

@Service
public class DepartmentService {

    private static final Logger logger =
            LoggerFactory.getLogger(DepartmentService.class);

    private final DepartmentRepository departmentRepository;
    private final ModelMapper modelMapper;

    public DepartmentService(DepartmentRepository departmentRepository,
                             ModelMapper modelMapper) {
        this.departmentRepository = departmentRepository;
        this.modelMapper = modelMapper;
    }

    // Create
    public DepartmentDTO saveDepartment(DepartmentDTO dto) {

        logger.info("Saving department {}", dto.getDepartmentName());

        if (departmentRepository.existsByDepartmentCode(dto.getDepartmentCode())) {
            throw new RuntimeException("Department code already exists.");
        }

        Department department =
                modelMapper.map(dto, Department.class);

        Department saved =
                departmentRepository.save(department);

        return modelMapper.map(saved, DepartmentDTO.class);
    }

    // Get All
    public List<DepartmentDTO> getAllDepartments() {

        logger.info("Fetching all departments");

        return departmentRepository.findAll()
                .stream()
                .map(department ->
                        modelMapper.map(department, DepartmentDTO.class))
                .toList();
    }

    // Get By Id
    public DepartmentDTO getDepartmentById(Long id) {

        logger.info("Fetching department {}", id);

        Department department =
                departmentRepository.findById(id)
                .orElseThrow(() ->
                        new DepartmentNotFoundException(
                                "Department not found with id : " + id));

        return modelMapper.map(department, DepartmentDTO.class);
    }

    // Update
    public DepartmentDTO updateDepartment(Long id,
                                          DepartmentDTO dto) {

        logger.info("Updating department {}", id);

        Department department =
                departmentRepository.findById(id)
                .orElseThrow(() ->
                        new DepartmentNotFoundException(
                                "Department not found with id : " + id));

        department.setDepartmentName(dto.getDepartmentName());
        department.setDepartmentCode(dto.getDepartmentCode());
        department.setLocation(dto.getLocation());
        department.setDescription(dto.getDescription());

        Department updated =
                departmentRepository.save(department);

        return modelMapper.map(updated, DepartmentDTO.class);
    }

    // Delete
    public void deleteDepartment(Long id) {

        logger.info("Deleting department {}", id);

        Department department =
                departmentRepository.findById(id)
                .orElseThrow(() ->
                        new DepartmentNotFoundException(
                                "Department not found with id : " + id));

        departmentRepository.delete(department);
    }

    // Search by Name
    public DepartmentDTO getDepartmentByName(String name) {

        logger.info("Searching department {}", name);

        Department department =
                departmentRepository.findByDepartmentName(name)
                .orElseThrow(() ->
                        new DepartmentNotFoundException(
                                "Department not found : " + name));

        return modelMapper.map(department, DepartmentDTO.class);
    }

    // Search by Code
    public DepartmentDTO getDepartmentByCode(String code) {

        logger.info("Searching department code {}", code);

        Department department =
                departmentRepository.findByDepartmentCode(code)
                .orElseThrow(() ->
                        new DepartmentNotFoundException(
                                "Department not found : " + code));

        return modelMapper.map(department, DepartmentDTO.class);
    }
    
	 public List<DepartmentDTO> getDepartmentsSorted(
	        String field,
	        String direction) {
	
	    Sort sort = direction.equalsIgnoreCase("desc")
	            ? Sort.by(field).descending()
	            : Sort.by(field).ascending();
	
	    return departmentRepository.findAll(sort)
	            .stream()
	            .map(department ->
	                    modelMapper.map(department, DepartmentDTO.class))
	            .toList();
	}
    
    
    
    public List<DepartmentDTO> searchDepartments(String keyword) {

        return departmentRepository
                .findByDepartmentNameContainingIgnoreCaseOrDepartmentCodeContainingIgnoreCase(
                        keyword,
                        keyword
                )
                .stream()
                .map(department -> modelMapper.map(
                        department,
                        DepartmentDTO.class
                ))
                .toList();
    }
    
    public Page<DepartmentDTO> getDepartments(
            String keyword,
            int page,
            int size,
            String sortBy,
            String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable =
                PageRequest.of(page, size, sort);

        Page<Department> departments;

        if (keyword == null || keyword.trim().isEmpty()) {

            departments =
                    departmentRepository.findAll(pageable);

        } else {

            departments =
                    departmentRepository
                            .findByDepartmentNameContainingIgnoreCaseOrDepartmentCodeContainingIgnoreCase(
                                    keyword,
                                    keyword,
                                    pageable
                            );
        }

        return departments.map(
                department -> modelMapper.map(
                        department,
                        DepartmentDTO.class
                )
        );
    }
    
    
}