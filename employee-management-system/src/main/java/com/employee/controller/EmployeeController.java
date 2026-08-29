package com.employee.controller;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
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
import org.springframework.web.multipart.MultipartFile;

import com.employee.dto.EmployeeDTO;
import com.employee.entity.Employee;
import com.employee.repository.UserRepository;
import com.employee.service.EmployeeExcelService;
import com.employee.service.EmployeePdfService;
import com.employee.service.EmployeeService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/employees")
@Tag(name = "Employee Controller", description = "Employee Management APIs")
@SecurityRequirement(name = "Bearer Authentication")
public class EmployeeController {

    private final EmployeeService employeeService;
    private final EmployeePdfService employeePdfService;
    private final EmployeeExcelService employeeExcelService;
    private final UserRepository userRepository;

    // Constructor Injection
    public EmployeeController(EmployeeService employeeService,
            EmployeePdfService employeePdfService,
            EmployeeExcelService employeeExcelService,
            UserRepository userRepository) {

        this.employeeService = employeeService;
        this.employeePdfService = employeePdfService;
        this.employeeExcelService = employeeExcelService;
        this.userRepository = userRepository;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeDTO saveEmployee(@Valid @RequestBody EmployeeDTO employeeDTO) {

        return employeeService.saveEmployee(employeeDTO);
    }

    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping
    public List<EmployeeDTO> getAllEmployees() {

        return employeeService.getAllEmployees();
    }
    
   
    
    @GetMapping("/sort")
    public List<EmployeeDTO> getEmployeesSorted(
            @RequestParam String field,
            @RequestParam(defaultValue = "asc") String direction) {

        return employeeService.getEmployeesSorted(field, direction);
    }
    
    @GetMapping("/page")
    public Page<EmployeeDTO> getEmployees(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(defaultValue = "") String search) {

        return employeeService.getEmployees(
                page,
                size,
                sortBy,
                direction,
                search
        );
    }
    
	/*@GetMapping("/{id}")
	public EmployeeDTO getEmployeeById(@PathVariable Long id) {
	
	    return employeeService.getEmployeeById(id);
	}*/
    
    
    
    
    @Operation(
    	    summary = "Get Employee By ID",
    	    description = "Returns employee details using employee id"
    	)
    	@ApiResponses(value = {
    	    @ApiResponse(responseCode = "200", description = "Employee Found"),
    	    @ApiResponse(responseCode = "404", description = "Employee Not Found")
    	})
    
    	@GetMapping("/{id}")
    	public EmployeeDTO getEmployeeById(@PathVariable Long id) {
    	    return employeeService.getEmployeeById(id);
    	}
    
   // @PreAuthorize("hasRole('ADMIN','USER')")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public EmployeeDTO updateEmployee(@PathVariable Long id,
    		 @Valid @RequestBody Employee employee) {

        return employeeService.updateEmployee(id, employee);
    }		
    
    
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public String deleteEmployee(@PathVariable Long id) {

        employeeService.deleteEmployee(id);

        return "Employee deleted successfully.";
    }
    
    @GetMapping("/email/{email}")
    public EmployeeDTO getEmployeeByEmail(@PathVariable String email) {

        return employeeService.getEmployeeByEmail(email);
    }
    
    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public EmployeeDTO getMyProfile(Authentication authentication) {

        String username = authentication.getName();

        return employeeService.getEmployeeByUsername(username);
    }
    
    @GetMapping("/department/{department}")
    public List<EmployeeDTO> getEmployeesByDepartment(
            @PathVariable String department) {

        return employeeService.getEmployeesByDepartment(department);
    }
    
    @GetMapping("/salary")
    public List<EmployeeDTO> getEmployeesBySalaryRange(
            @RequestParam Double minSalary,
            @RequestParam Double maxSalary) {

        return employeeService.getEmployeesBySalaryRange(
                minSalary,
                maxSalary);
    }
    
	/*@PreAuthorize("hasRole('ADMIN')")
	@PostMapping("/{id}/upload-image")
	public EmployeeDTO uploadProfileImage(
	        @PathVariable Long id,
	        @RequestPart("file") MultipartFile file)
	        throws IOException {
	
	    return employeeService.uploadProfileImage(id, file);
	}*/
    
    @PostMapping(
            value = "/{id}/upload-image",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public EmployeeDTO uploadProfileImage(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file)
            throws IOException {

        return employeeService.uploadProfileImage(id, file);
    }
    
    @GetMapping("/{id}/profile-image")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<Resource> getProfileImage(
            @PathVariable Long id)
            throws IOException {

        Resource resource =
                employeeService.downloadProfileImage(id);

        Path path = Paths.get(resource.getURI());

        String contentType =
                Files.probeContentType(path);

        MediaType mediaType;

        if (contentType != null) {
            mediaType = MediaType.parseMediaType(contentType);
        } else {
            mediaType = MediaType.APPLICATION_OCTET_STREAM;
        }

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" +
                        resource.getFilename() + "\""
                )
                .contentType(mediaType)
                .body(resource);
    }
    
    @PutMapping(
            value = "/{id}/update-image",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public EmployeeDTO updateProfileImage(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file)
            throws IOException {

        return employeeService.updateProfileImage(id, file);
    }
    
    @DeleteMapping("/{id}/delete-image")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> deleteProfileImage(
            @PathVariable Long id)
            throws IOException {

        employeeService.deleteProfileImage(id);

        return ResponseEntity.ok("Profile image deleted successfully.");
    }
    
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/download-pdf")
    public ResponseEntity<InputStreamResource> downloadPdf() throws Exception {

        ByteArrayInputStream pdf = employeePdfService.generateEmployeePdf();

        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition",
                "attachment; filename=employees.pdf");

        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.APPLICATION_PDF)
                .body(new InputStreamResource(pdf));
    }
    
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/download-excel")
    public ResponseEntity<InputStreamResource> downloadExcel() throws Exception {

        ByteArrayInputStream excel =
                employeeExcelService.generateEmployeeExcel();

        HttpHeaders headers = new HttpHeaders();

        headers.add(
                HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=employees.xlsx");

        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(new InputStreamResource(excel));
    }
    
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping(
            value = "/{id}/upload-resume",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
        )
    
    public EmployeeDTO uploadResume(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file)
            throws IOException {

        return employeeService.uploadResume(id, file);
    }
    
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping("/{id}/resume")
    
    public String getResume(@PathVariable Long id) {

        return employeeService.getResume(id);
    }
    
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping(
        value = "/{id}/update-resume",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public EmployeeDTO updateResume(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file)
            throws IOException {

        return employeeService.updateResume(id, file);
    }
    
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}/delete-resume")
    public ResponseEntity<String> deleteResume(
            @PathVariable Long id)
            throws IOException {

        employeeService.deleteResume(id);

        return ResponseEntity.ok("Resume deleted successfully.");
    }
    
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping("/{id}/download-resume")
    public ResponseEntity<Resource> downloadResume(
            @PathVariable Long id)
            throws IOException {

        Resource resource =
                employeeService.downloadResume(id);

        String contentType =
                "application/octet-stream";

        try {

            contentType =
                    Files.probeContentType(
                            Paths.get(resource.getURI()));

        } catch (Exception ignored) {
        }

        return ResponseEntity.ok()
                .contentType(
                        MediaType.parseMediaType(contentType))
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" +
                        resource.getFilename() +
                        "\"")
                .body(resource);
    }
    
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping("/search")
    public Page<EmployeeDTO> searchEmployees(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        return employeeService.searchEmployees(
                search,
                page,
                size,
                sortBy,
                direction
        );
    }
    
    	
}