package org.example.lab6.Model;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Employee {

    @NotEmpty(message = "ID cannot be null")
    @Size(min = 3, message = "ID length must be more than 2 characters")
    private String id;

    @NotEmpty(message = "Name cannot be null")
    @Size(min = 5, message = "Name length must be more than 4 characters")
    @Pattern(regexp = "^[a-zA-Z ]+$", message = "Name must contain only characters")
    private String name;

    @Email(message = "Email must be a valid email format")
    private String email;

    @Pattern(regexp = "^05\\d{8}$", message = "Phone number must start with 05 and be exactly 10 digits")
    private String phoneNumber;

    @NotNull(message = "Age cannot be null")
    @Min(value = 26, message = "Age must be more than 25")
    private Integer age;

    @NotEmpty(message = "Position cannot be null")
    @Pattern(regexp = "^(supervisor|coordinator)$", message = "Position must be supervisor or coordinator only")
    private String position;

    @AssertFalse(message = "onLeave must be false initially")
    private boolean onLeave;

    @NotNull(message = "Hire date cannot be null")
    @PastOrPresent(message = "Hire date must be in the present or the past")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate hireDate;

    @NotNull(message = "Annual leave cannot be null")
    @Positive(message = "Annual leave must be a positive number")
    private Integer annualLeave;
}