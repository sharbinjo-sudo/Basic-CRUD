package com.crud.StudentDB.ft;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
public record StudentCreateRequest(
        @NotBlank(message = "Student name is required")
        @Size(min = 2,max = 100,message = "Name must contain 2 to 100 characters")
        String name,
        @NotNull(message = "Date of birth is required")
        @Past(message = "Date of birth must be in the past")
        LocalDate dob,
        @NotBlank(message = "Email is required")
        @Email(message = "Enter a valid email address")
        @Size(max = 255,message = "Email must not exceed 255 characters")
        String email,
        @NotNull(message = "Class is required")
        @Min(value = 1,message = "Class must be between 1 and 12")
        @Max(value = 12,message = "Class must be between 1 and 12")
        Integer studentClass
) 
{

}