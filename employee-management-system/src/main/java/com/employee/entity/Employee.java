package com.employee.entity;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Entity
@Table(name = "employees")
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "First Name is Required")
    @Column(nullable = false)
    private String firstName;
 
    @NotBlank(message = "Last Name is Required")
    @Column(nullable = false)
    private String lastName;

    @Email(message = "Enter a Valid email")
    @NotBlank(message = "Email is Required")
    @Column(unique = true, nullable = false)
    private String email;

    @NotBlank(message = "Department is Required")
    @Column(nullable = false)
    private String department;

    //@NotBlank(message = "Salary must be greater than zero")
    @NotNull(message = "Salary is required")
    @Positive(message = "Salary must be greater than 0")
    @Column(nullable = false)
    private Double salary;
    
    @Column(name = "joining_date")
    private LocalDate joiningDate;
    
    @Column(name = "profile_image")
    private String profileImage;

    @Column(name = "resume_file")
    private String resumeFile;

   
	public Employee() {

    }

    public Employee(Long id, String firstName, String lastName,
                    String email, String department, Double salary) {

        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.department = department;
        this.salary = salary;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public Double getSalary() {
        return salary;
    }

    public void setSalary(Double salary) {
        this.salary = salary;
    }
    
    public String getProfileImage() {
		return profileImage;
	}

	public void setProfileImage(String profileImage) {
		this.profileImage = profileImage;
	}

	public String getResumeFile() {
		return resumeFile;
	}

	public void setResumeFile(String resumeFile) {
		this.resumeFile = resumeFile;
	}
	
	public LocalDate getJoiningDate() {
	    return joiningDate;
	}

	public void setJoiningDate(LocalDate joiningDate) {
	    this.joiningDate = joiningDate;
	}

}