package com.employee.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.employee.dto.DepartmentDTO;
import com.employee.service.DepartmentService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/departments")
@Tag(name = "Employee Controller", description = "Employee Management APIs")
@SecurityRequirement(name = "Bearer Authentication")
public class DepartmentController {

    private final DepartmentService departmentService;

    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    // Create Department
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DepartmentDTO saveDepartment(
            @Valid @RequestBody DepartmentDTO departmentDTO) {

        return departmentService.saveDepartment(departmentDTO);
    }

    // Get All Departments
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping
    public List<DepartmentDTO> getAllDepartments() {

        return departmentService.getAllDepartments();
    }

    // Get Department By Id
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping("/{id}")
    public DepartmentDTO getDepartmentById(@PathVariable Long id) {

        return departmentService.getDepartmentById(id);
    }

    // Update Department
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public DepartmentDTO updateDepartment(
            @PathVariable Long id,
            @Valid @RequestBody DepartmentDTO departmentDTO) {

        return departmentService.updateDepartment(id, departmentDTO);
    }

    // Delete Department
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public String deleteDepartment(@PathVariable Long id) {

        departmentService.deleteDepartment(id);

        return "Department deleted successfully.";
    }
    
    @GetMapping("/name/{name}")
    public DepartmentDTO getDepartmentByName(
            @PathVariable String name) {

        return departmentService.getDepartmentByName(name);
    }

    @GetMapping("/code/{code}")
    public DepartmentDTO getDepartmentByCode(
            @PathVariable String code) {

        return departmentService.getDepartmentByCode(code);
    }
    
    @GetMapping("/sort")
    public List<DepartmentDTO> getDepartmentsSorted(
            @RequestParam String field,
            @RequestParam(defaultValue = "asc") String direction) {

        return departmentService.getDepartmentsSorted(
                field,
                direction);
    }
    
    @GetMapping("/page")
    public Page<DepartmentDTO> getDepartments(

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "5") int size,

            @RequestParam(defaultValue = "id") String sortBy,

            @RequestParam(defaultValue = "asc") String direction,

            @RequestParam(defaultValue = "") String search) {

    	return departmentService.getDepartments(
    	        search,
    	        page,
    	        size,
    	        sortBy,
    	        direction
    	);
    }
    
    @GetMapping("/search")
    public List<DepartmentDTO> searchDepartments(
            @RequestParam String keyword) {

        return departmentService.searchDepartments(keyword);
    }
    
    
}