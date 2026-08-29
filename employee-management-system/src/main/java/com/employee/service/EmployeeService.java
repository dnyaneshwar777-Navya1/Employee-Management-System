package com.employee.service;

//import io.jsonwebtoken.io.IOException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
//import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.employee.annotation.AuditAction;
import com.employee.dto.EmployeeDTO;
import com.employee.entity.Employee;
import com.employee.entity.User;
import com.employee.exception.EmployeeNotFoundException;
import com.employee.repository.AttendanceRepository;
import com.employee.repository.EmployeeRepository;
import com.employee.repository.UserRepository;

@Service
public class EmployeeService {
	
	private static final Logger logger =
	        LoggerFactory.getLogger(EmployeeService.class);

    private final EmployeeRepository employeeRepository;
    
    private final ModelMapper modelMapper;
    private final EmailService emailService;
    private final FileStorageService fileStorageService;
    private final AttendanceRepository attendanceRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    

  
    public EmployeeService(
            EmployeeRepository employeeRepository,
            UserRepository userRepository,
            ModelMapper modelMapper,
            EmailService emailService,
            FileStorageService fileStorageService,
            AttendanceRepository attendanceRepository,
            NotificationService notificationService) {

        this.employeeRepository = employeeRepository;
        this.userRepository = userRepository;
        this.modelMapper = modelMapper;
        this.emailService = emailService;
        this.fileStorageService = fileStorageService;
        this.attendanceRepository = attendanceRepository;
        this.notificationService = notificationService;
    }
    

    @AuditAction(
            action = "CREATE",
            module = "Employee")
    public EmployeeDTO saveEmployee(EmployeeDTO employeeDTO) {

        logger.info("Saving employee: {}", employeeDTO.getEmail());

        Employee employee = modelMapper.map(employeeDTO, Employee.class);

        Employee savedEmployee = employeeRepository.save(employee);
        
     // =====================================================
     // CREATE EMPLOYEE NOTIFICATION
     // =====================================================

     try {

         notificationService.createNotification(
                 savedEmployee.getId(),
                 "Employee Profile Created",
                 "Your employee profile has been created successfully."
                         + " Welcome to the Employee Management System.",
                 "SUCCESS"
         );

     } catch (Exception e) {

         logger.error(
                 "Failed to create employee notification: {}",
                 e.getMessage()
         );
     }

        // Send Welcome Email
        try {

            emailService.sendHtmlEmail(
                    savedEmployee.getEmail(),
                    "Welcome to Employee Management System",
                    savedEmployee.getFirstName());

            logger.info("Welcome email sent to {}", savedEmployee.getEmail());

        } catch (Exception e) {

            logger.error("Failed to send welcome email: {}", e.getMessage());

        }

        return modelMapper.map(savedEmployee, EmployeeDTO.class);
    }

    
    public List<EmployeeDTO> getAllEmployees() {
    	logger.info("Fetching all employees");

        return employeeRepository.findAll()
                .stream()
                .map(employee -> modelMapper.map(employee, EmployeeDTO.class))
                .toList();
    }
    
   
    
    public List<EmployeeDTO> getEmployeesSorted(String field, String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(field).descending()
                : Sort.by(field).ascending();

        return employeeRepository.findAll(sort)
                .stream()
                .map(employee -> modelMapper.map(employee, EmployeeDTO.class))
                .toList();
    }
    
    public Page<EmployeeDTO> getEmployees(
            int page,
            int size,
            String sortBy,
            String direction,
            String search) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Employee> employees;

        if (search == null || search.trim().isEmpty()) {

            employees = employeeRepository.findAll(pageable);

        } else {

            String searchText = search.trim();

            employees =
                    employeeRepository
                            .findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrDepartmentContainingIgnoreCase(
                                    searchText,
                                    searchText,
                                    searchText,
                                    searchText,
                                    pageable
                            );
        }

        return employees.map(
                employee -> modelMapper.map(
                        employee,
                        EmployeeDTO.class
                )
        );
    }
    
    @Cacheable(value = "employees", key = "#id")
    public EmployeeDTO getEmployeeById(Long id) {
    	logger.info("Fetching employee with id: {}", id);
    	logger.debug("Fetching employee with id: {}", id);
    	logger.warn("Employee not found with id: {}", id);

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() ->
                        new EmployeeNotFoundException("Employee not found with id : " + id));

        return modelMapper.map(employee, EmployeeDTO.class);
    }
    
    @AuditAction(
            action = "UPDATE",
            module = "Employee")
    @CachePut(value = "employees", key = "#id")
    public EmployeeDTO updateEmployee(Long id, Employee employeeDetails) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() ->
                        new EmployeeNotFoundException("Employee not found with id : " + id));

        employee.setFirstName(employeeDetails.getFirstName());
        employee.setLastName(employeeDetails.getLastName());
        employee.setEmail(employeeDetails.getEmail());
        employee.setDepartment(employeeDetails.getDepartment());
        employee.setSalary(employeeDetails.getSalary());
        employee.setJoiningDate(employeeDetails.getJoiningDate());

        Employee updatedEmployee = employeeRepository.save(employee);
     // =====================================================
     // CREATE EMPLOYEE UPDATE NOTIFICATION
     // =====================================================

     try {

         notificationService.createNotification(
                 updatedEmployee.getId(),
                 "Employee Profile Updated",
                 "Your employee profile has been updated successfully.",
                 "INFO"
         );

     } catch (Exception e) {

         logger.error(
                 "Failed to create employee update notification: {}",
                 e.getMessage()
         );
     }

        return modelMapper.map(updatedEmployee, EmployeeDTO.class);
    }
    
    @AuditAction(
            action = "DELETE",
            module = "Employee")
    @CacheEvict(value = "employees", key = "#id")
    @Transactional
    public void deleteEmployee(Long id) {

        logger.info("Deleting employee with id: {}", id);

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() ->
                        new EmployeeNotFoundException(
                                "Employee not found with id : " + id));

        // Delete attendance records first
        attendanceRepository.deleteByEmployeeId(id);

        // Delete employee after attendance records are removed
        employeeRepository.delete(employee);

        logger.info("Employee deleted successfully with id: {}", id);
    }
    
    public EmployeeDTO getEmployeeByEmail(String email) {
    	logger.info("Searching employee with email: {}", email);

        Employee employee = employeeRepository.findByEmail(email)
                .orElseThrow(() ->
                        new EmployeeNotFoundException("Employee not found with email : " + email));

        return modelMapper.map(employee, EmployeeDTO.class);
    }
    
    public List<EmployeeDTO> getEmployeesByDepartment(String department) {

        return employeeRepository.findByDepartment(department)
                .stream()
                .map(employee -> modelMapper.map(employee, EmployeeDTO.class))
                .toList();
    }
    
    public List<EmployeeDTO> getEmployeesBySalaryRange(
            Double minSalary,
            Double maxSalary) {

        logger.info("Fetching employees with salary between {} and {}",
                minSalary, maxSalary);

        return employeeRepository
                .findBysalaryBetween(minSalary, maxSalary)
                .stream()
                .map(employee -> modelMapper.map(employee, EmployeeDTO.class))
                .toList();
    }
    
    @AuditAction(
            action = "UPLOAD_IMAGE",
            module = "Employee")
    public EmployeeDTO uploadProfileImage(Long id,
            MultipartFile file) throws IOException {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() ->
                        new EmployeeNotFoundException(
                                "Employee not found with id : " + id));

        Files.createDirectories(Paths.get("uploads/images"));

        String fileName = System.currentTimeMillis() + "_"
                + file.getOriginalFilename();

        Path path = Paths.get("uploads/images", fileName);

        Files.copy(file.getInputStream(),
                path,
                StandardCopyOption.REPLACE_EXISTING);

        employee.setProfileImage(fileName);

        Employee updatedEmployee = employeeRepository.save(employee);
        
     // =====================================================
     // CREATE PROFILE IMAGE NOTIFICATION
     // =====================================================

     try {

         notificationService.createNotification(
                 updatedEmployee.getId(),
                 "Profile Image Uploaded",
                 "Your profile image has been uploaded successfully.",
                 "SUCCESS"
         );

     } catch (Exception e) {

         logger.error(
                 "Failed to create profile image notification: {}",
                 e.getMessage()
         );
     }

        return modelMapper.map(updatedEmployee, EmployeeDTO.class);
    }
    
    @AuditAction(
            action = "DOWNLOAD_IMAGE",
            module = "Employee")
    public Resource downloadProfileImage(Long id)
            throws IOException {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() ->
                        new EmployeeNotFoundException(
                                "Employee not found with id : " + id));

        Path path = Paths.get(
                "uploads/images",
                employee.getProfileImage());

        return new UrlResource(path.toUri());
    }
    
    @AuditAction(
            action = "UPDATE_IMAGE",
            module = "Employee")
    public EmployeeDTO updateProfileImage(Long id,
            MultipartFile file)
            throws IOException {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() ->
                        new EmployeeNotFoundException(
                                "Employee not found with id : " + id));

        if (employee.getProfileImage() != null) {

            Path oldImage = Paths.get(
                    "uploads/images",
                    employee.getProfileImage());

            Files.deleteIfExists(oldImage);
        }

        String fileName = System.currentTimeMillis()
                + "_" + file.getOriginalFilename();

        Files.createDirectories(Paths.get("uploads/images"));

        Path path = Paths.get("uploads/images", fileName);

        Files.copy(file.getInputStream(),
                path,
                StandardCopyOption.REPLACE_EXISTING);

        employee.setProfileImage(fileName);

        Employee updatedEmployee = employeeRepository.save(employee);
        
     // =====================================================
     // CREATE PROFILE IMAGE UPDATE NOTIFICATION
     // =====================================================

     try {

         notificationService.createNotification(
                 updatedEmployee.getId(),
                 "Profile Image Updated",
                 "Your profile image has been updated successfully.",
                 "INFO"
         );

     } catch (Exception e) {

         logger.error(
                 "Failed to create profile image update notification: {}",
                 e.getMessage()
         );
     }

        return modelMapper.map(updatedEmployee, EmployeeDTO.class);
    }
    
    @AuditAction(
            action = "DELETE_IMAGE",
            module = "Employee")
    public void deleteProfileImage(Long id)
            throws IOException {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() ->
                        new EmployeeNotFoundException(
                                "Employee not found with id : " + id));

        if (employee.getProfileImage() != null) {

            Path path = Paths.get(
                    "uploads/images",
                    employee.getProfileImage());

            Files.deleteIfExists(path);

            employee.setProfileImage(null);

            employeeRepository.save(employee);
            
         // =====================================================
         // CREATE PROFILE IMAGE DELETE NOTIFICATION
         // =====================================================

         try {

             notificationService.createNotification(
                     employee.getId(),
                     "Profile Image Removed",
                     "Your profile image has been removed successfully.",
                     "INFO"
             );

         } catch (Exception e) {

             logger.error(
                     "Failed to create profile image delete notification: {}",
                     e.getMessage()
             );
         }
        }
    }
    
    
    
	/* public Resource downloadProfileImage(Long id)
	        throws IOException {
	
	    Employee employee = employeeRepository.findById(id)
	            .orElseThrow(() ->
	                    new EmployeeNotFoundException(
	                            "Employee not found with id : " + id));
	
	    Path path = Paths.get(
	            "uploads/images",
	            employee.getProfileImage());
	
	    return new UrlResource(path.toUri());
	}*/
    
 // ==========================================
 // RESUME UPLOAD
 // ==========================================

 @AuditAction(
         action = "UPLOAD_RESUME",
         module = "Employee")
 public EmployeeDTO uploadResume(Long id, MultipartFile file)
         throws IOException {

     Employee employee = employeeRepository.findById(id)
             .orElseThrow(() ->
                     new EmployeeNotFoundException(
                             "Employee not found with id : " + id));

     validateResume(file);

     Path uploadDir = Paths.get("uploads/resumes");

     Files.createDirectories(uploadDir);

     String originalFileName = file.getOriginalFilename();

     String fileName = System.currentTimeMillis()
             + "_" + originalFileName;

     Path filePath = uploadDir.resolve(fileName);

     Files.copy(
             file.getInputStream(),
             filePath,
             StandardCopyOption.REPLACE_EXISTING
     );

     employee.setResumeFile(fileName);

     Employee savedEmployee =
             employeeRepository.save(employee);
     
     try {

    	    notificationService.createNotification(
    	            savedEmployee.getId(),
    	            "Resume Uploaded",
    	            "Your resume has been uploaded successfully.",
    	            "SUCCESS"
    	    );

    	} catch (Exception e) {

    	    logger.error(
    	            "Failed to create resume notification: {}",
    	            e.getMessage()
    	    );
    	}

     return modelMapper.map(
             savedEmployee,
             EmployeeDTO.class
     );
 }


 // ==========================================
 // GET RESUME NAME
 // ==========================================

 public String getResume(Long id) {

     Employee employee = employeeRepository.findById(id)
             .orElseThrow(() ->
                     new EmployeeNotFoundException(
                             "Employee not found with id : " + id));

     return employee.getResumeFile();
 }


 // ==========================================
 // UPDATE RESUME
 // ==========================================

 @AuditAction(
         action = "UPDATE_RESUME",
         module = "Employee")
 public EmployeeDTO updateResume(
         Long id,
         MultipartFile file)
         throws IOException {

     Employee employee = employeeRepository.findById(id)
             .orElseThrow(() ->
                     new EmployeeNotFoundException(
                             "Employee not found with id : " + id));

     validateResume(file);

     Path uploadDir =
             Paths.get("uploads/resumes");

     Files.createDirectories(uploadDir);

     // Delete old resume
     if (employee.getResumeFile() != null
             && !employee.getResumeFile().isBlank()) {

         Path oldFile =
                 uploadDir.resolve(employee.getResumeFile());

         Files.deleteIfExists(oldFile);
     }

     String originalFileName =
             file.getOriginalFilename();

     String newFileName =
             System.currentTimeMillis()
             + "_" + originalFileName;

     Path newFile =
             uploadDir.resolve(newFileName);

     Files.copy(
             file.getInputStream(),
             newFile,
             StandardCopyOption.REPLACE_EXISTING
     );

     employee.setResumeFile(newFileName);

     Employee updatedEmployee =
             employeeRepository.save(employee);
     
  // =====================================================
  // CREATE RESUME UPDATE NOTIFICATION
  // =====================================================

  try {

      notificationService.createNotification(
              updatedEmployee.getId(),
              "Resume Updated",
              "Your resume has been updated successfully.",
              "INFO"
      );

  } catch (Exception e) {

      logger.error(
              "Failed to create resume update notification: {}",
              e.getMessage()
      );
  }

     return modelMapper.map(
             updatedEmployee,
             EmployeeDTO.class
     );
 }


 // ==========================================
 // DELETE RESUME
 // ==========================================

 @AuditAction(
         action = "DELETE_RESUME",
         module = "Employee")
 public void deleteResume(Long id)
         throws IOException {

     Employee employee = employeeRepository.findById(id)
             .orElseThrow(() ->
                     new EmployeeNotFoundException(
                             "Employee not found with id : " + id));

     if (employee.getResumeFile() != null
             && !employee.getResumeFile().isBlank()) {

         Path filePath =
                 Paths.get(
                         "uploads/resumes",
                         employee.getResumeFile()
                 );

         Files.deleteIfExists(filePath);

         employee.setResumeFile(null);

         employeeRepository.save(employee);
         
      // =====================================================
      // CREATE RESUME DELETE NOTIFICATION
      // =====================================================

      try {

          notificationService.createNotification(
                  employee.getId(),
                  "Resume Removed",
                  "Your resume has been removed successfully.",
                  "INFO"
          );

      } catch (Exception e) {

          logger.error(
                  "Failed to create resume delete notification: {}",
                  e.getMessage()
          );
      }
     }
 }


 // ==========================================
 // DOWNLOAD RESUME
 // ==========================================

 public Resource downloadResume(Long id)
         throws IOException {

     Employee employee = employeeRepository.findById(id)
             .orElseThrow(() ->
                     new EmployeeNotFoundException(
                             "Employee not found with id : " + id));

     if (employee.getResumeFile() == null
             || employee.getResumeFile().isBlank()) {

         throw new RuntimeException(
                 "Resume not found for employee id : " + id);
     }

     Path path =
             Paths.get(
                     "uploads/resumes",
                     employee.getResumeFile()
             );

     if (!Files.exists(path)) {

         throw new RuntimeException(
                 "Resume file does not exist.");
     }

     Resource resource =
             new UrlResource(path.toUri());

     if (!resource.exists()
             || !resource.isReadable()) {

         throw new RuntimeException(
                 "Resume file cannot be read.");
     }

     return resource;
 }


 // ==========================================
 // RESUME VALIDATION
 // ==========================================

 private void validateResume(MultipartFile file) {

     if (file == null || file.isEmpty()) {

         throw new RuntimeException(
                 "Resume file is required.");
     }

     String fileName =
             file.getOriginalFilename();

     if (fileName == null
             || fileName.isBlank()) {

         throw new RuntimeException(
                 "Invalid resume file.");
     }

     String lowerCaseFileName =
             fileName.toLowerCase();

     if (!(lowerCaseFileName.endsWith(".pdf")
             || lowerCaseFileName.endsWith(".doc")
             || lowerCaseFileName.endsWith(".docx"))) {

         throw new RuntimeException(
                 "Only PDF, DOC and DOCX files are allowed.");
     }
 }
    public Page<EmployeeDTO> searchEmployees(
            String search,
            int page,
            int size,
            String sortBy,
            String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Employee> employees;

        if (search == null || search.trim().isEmpty()) {

            employees = employeeRepository.findAll(pageable);

        } else {

            String searchText = search.trim();

            employees =
                    employeeRepository
                            .findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrDepartmentContainingIgnoreCase(
                                    searchText,
                                    searchText,
                                    searchText,
                                    searchText,
                                    pageable
                            );
        }

        return employees.map(
                employee -> modelMapper.map(
                        employee,
                        EmployeeDTO.class
                )
        );
    }
    
    public EmployeeDTO getEmployeeByUsername(String username) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new RuntimeException(
                                "User not found with username : " + username));

        return getEmployeeByEmail(user.getEmail());
    }
    
    
    
    
    
    
}