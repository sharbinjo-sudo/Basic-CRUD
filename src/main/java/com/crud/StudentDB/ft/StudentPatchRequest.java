package com.crud.StudentDB.ft;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record StudentPatchRequest
(
        @Pattern(regexp = "(?s).*\\S.*",message = "Name must not be blank")
        @Size(min = 2,max = 100,message = "Name must contain 2 to 100 characters")
        String name,
        @Past(message = "Date of birth must be in the past")
        LocalDate dob,
        @Pattern(regexp = "(?s).*\\S.*",message = "Email must not be blank")
        @Email(message = "Enter a valid email address")
        @Size(max = 255,message = "Email must not exceed 255 characters")
        String email,
        @Min(value = 1,message = "Class must be between 1 and 12")
        @Max(value = 12,message = "Class must be between 1 and 12")
        Integer studentClass
)
        {
                
        }