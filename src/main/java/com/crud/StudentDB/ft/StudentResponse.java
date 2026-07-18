package com.crud.StudentDB.ft;

import java.time.LocalDate;

public record StudentResponse(Long id,String name,LocalDate dob,String email,Integer studentClass)
{
        
}